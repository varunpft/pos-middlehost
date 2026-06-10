package com.ina.transaction.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;
import com.ina.constants.AppConstants;
import com.ina.iso.ISO8583Packager;
import com.ina.iso.ISORequestValidator;
import com.ina.iso.mapper.ISOJSONToTransactionAccountDataMapper;
import com.ina.transaction.dto.PaymentResponseDto;
import com.ina.transaction.entity.TransactionData;
import com.ina.transaction.entity.TransactionPaymentProcessor;
import com.ina.transaction.entity.TransactionPaymentProcessorWithMidAndTid;
import com.ina.transaction.enums.MessageTypeIndicator;
import com.ina.transaction.enums.RequestType;
import com.ina.transaction.enums.ReversalStatus;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.ExecuteTransactionResponse;
import com.ina.transaction.repository.TransactionRepository;
import com.ina.transaction.utils.CommonUtils;
import com.ina.json.validator.JSONValidator;
import lombok.extern.slf4j.Slf4j;
import org.jpos.iso.ISOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Objects;

@Service
@Slf4j
public class SaleTransactionService extends CommonValidator<ExecuteTransactionRequest> {

    JSONValidator jsonValidator;

    ObjectMapper objectMapper;

    TransactionRepository transactionRepository;

    HttpConnectionManager connectionManager;

    CommonRepositoryService commonRepositoryService;

    ISORequestValidator isoRequestValidator;

    ISO8583Packager iso8583Packager;

    @Autowired
    protected SaleTransactionService(InaPayMessages messages,
                                     JSONValidator jsonValidator,
                                     ObjectMapper objectMapper,
                                     TransactionRepository transactionRepository,
                                     HttpConnectionManager connectionManager,
                                     CommonRepositoryService commonRepositoryService,
                                     ISORequestValidator isoRequestValidator,
                                     ISO8583Packager iso8583Packager) {
        super(messages);
        this.jsonValidator = jsonValidator;
        this.objectMapper = objectMapper;
        this.transactionRepository = transactionRepository;
        this.connectionManager = connectionManager;
        this.commonRepositoryService = commonRepositoryService;
        this.isoRequestValidator = isoRequestValidator;
        this.iso8583Packager = iso8583Packager;
    }

    /**
     * It will execute sale transaction and save details
     *
     * @param request executeTransactionRequest
     * @return executeTransactionResponse
     */
    public ExecuteTransactionResponse executeTransaction(ExecuteTransactionRequest request) throws ISOException, IOException {

        PaymentResponseDto paymentResponseDto;
        log.info("started executing sale transaction");
        evaluate(request);

        log.info("fetch payment processor details {}", request.getAcquirerId());
        TransactionPaymentProcessor transactionPaymentProcessor = commonRepositoryService.fetchTransactionPaymentProcessor(
                request.getAcquirerId(), request.getApiInContext().getInputRefId());

        log.info("fetch payment processor mid tid {}", request.getAcquirerId());
        TransactionPaymentProcessorWithMidAndTid transactionPaymentProcessorWithMidAndTid = commonRepositoryService
                .fetchTransactionPaymentProcessorWithMidAndTid(transactionPaymentProcessor.getId());

        log.info("sale extract request data into transaction entity");
        TransactionData transactionData = CommonUtils.extractTransactionDataToEntity(
                request, transactionPaymentProcessorWithMidAndTid, ReversalStatus.N.name(), RequestType.SALE.name(),
                transactionPaymentProcessor);
        log.info("save sale transaction details before transaction {}", transactionData);

        commonRepositoryService.saveTransaction(transactionData, request.getApiInContext().getInputRefId());

        if (Objects.nonNull(request.getPaymentRequestDto().getF036()) || Objects.nonNull(request.getPaymentRequestDto().getF053())) {
            commonRepositoryService.dataAndPinTranslation(request);
        }

        log.info("Update payment request data after the Data and pin translation : {}", request.getPaymentRequestDto());

        log.info("call processor api");
        if (transactionPaymentProcessor.getPpName().contains(AppConstants.HDFC)) {
            com.ina.iso.model.TransactionData transactionData1 = ISOJSONToTransactionAccountDataMapper
                    .INSTANCE.isoJsonToMerchantTransactionData(request.getPaymentRequestDto());

            transactionData1.setMti(MessageTypeIndicator.SALE);

            iso8583Packager.loadISO8583Packager();

            String isoMsg = iso8583Packager.pack(transactionData1, request.getApiInContext().getInputRefId());

            log.info("Packed iso message for HDFC bank: {}", isoMsg);


            //todo below details are dummy data for demo purpose
            com.ina.iso.model.TransactionData transactionData2 =  iso8583Packager.unPack("02003234070828C18A0100000000000000200001301911180000112501201203322512A1010150414C1040032000000000013712345678901234567D99999999999999999990120000000115100001251000005100002418751000012000011777700210User-Agent233APAY/0.0.3 EMV/v650_01_2017.01.0113PSI11C13UTI23665D8D897191D-430D-9D71-BCB0037C689819MerchName221Pravesh Test Merchant15UsrId14777717UsrName18Engineer710003999EFB7600016260FF207F9F02060000000020009F03004F07A0000000041010820230009F36009F26009F27008E1200000000000000004201410342031E031F009F34033F00008407A00000000410109F10009F55009F3303E0F8C89F1A0207109F350122950508000000005F2A0207109A032501209F4104000000009C01009F3704581E6E039F6E00D02739DF",
                    request.getApiInContext().getInputRefId());

            paymentResponseDto = new PaymentResponseDto();
            paymentResponseDto.setF004(transactionData2.getTotalAmount());
            paymentResponseDto.setF011(transactionData2.getSystemTraceNumber());
            paymentResponseDto.setF012(transactionData2.getDeviceTime());
            paymentResponseDto.setF013(transactionData2.getDeviceDate());
            paymentResponseDto.setF024(transactionData2.getNetworkIntId());
            paymentResponseDto.setF037("504616040622");
            paymentResponseDto.setF039(AppConstants.APPROVED_CODE);
            paymentResponseDto.setF041(transactionData2.getTerminalId());
            paymentResponseDto.setF058(transactionData2.getPrintData());
            paymentResponseDto.setF104(AppConstants.HDFC_BANK_PVT_LTD);
            paymentResponseDto.setMsgType(MessageTypeIndicator.SALE.getCode());
        } else {
            paymentResponseDto = CommonUtils.callApiToSendPaymentRequest(request.getPaymentRequestDto(),
                    transactionPaymentProcessor.getPpBaseUrl(), connectionManager, objectMapper, request.getApiInContext().getInputRefId());
        }

        log.info("save sale transaction details after transaction {}", transactionData);
        if (paymentResponseDto != null) {
            TransactionData txnData = CommonUtils.updateResponseDetailsInTxnTable(paymentResponseDto, transactionData);
            transactionRepository.updateSaleTransactionDetails(txnData.getPpResponseCode(), txnData.getTransactionStatus(), txnData.getPpTxnRrn(), txnData.getPpAuthCode(),
                    txnData.getStanNo(), txnData.getTid(), txnData.getMid(), txnData.getAccLast4());
        }

        log.info("sale transaction completed successfully {}", transactionData);
        return CommonUtils.buildTransactionResponse(request, paymentResponseDto, messages);

    }

    @Override
    public void evaluate(ExecuteTransactionRequest executeTransactionRequest) throws CommonValidationException {
        if(executeTransactionRequest.getAcquirerId() == 28) {
            jsonValidator.validate(executeTransactionRequest);
        } else {
            isoRequestValidator.validate(executeTransactionRequest);
        }
    }

}
