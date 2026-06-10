package com.ina.transaction.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.exception.IPISOException;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;
import com.ina.constants.AppErrorConstants;
import com.ina.json.validator.JSONValidator;
import com.ina.transaction.dto.PaymentResponseDto;
import com.ina.transaction.entity.TransactionData;
import com.ina.transaction.entity.TransactionPaymentProcessor;
import com.ina.transaction.entity.TransactionPaymentProcessorWithMidAndTid;
import com.ina.transaction.enums.RequestType;
import com.ina.transaction.enums.ReversalStatus;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.ExecuteTransactionResponse;
import com.ina.transaction.repository.TransactionRepository;
import com.ina.transaction.utils.CommonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.ina.constants.AppConstants.*;

@Service
@Slf4j
public class VoidTransactionService extends CommonValidator<ExecuteTransactionRequest> {

    JSONValidator jsonValidator;

    ObjectMapper objectMapper;

    TransactionRepository transactionRepository;

    HttpConnectionManager connectionManager;

    CommonRepositoryService commonRepositoryService;

    @Autowired
    protected VoidTransactionService(InaPayMessages messages,
                                     JSONValidator jsonValidator,
                                     ObjectMapper objectMapper,
                                     TransactionRepository transactionRepository,
                                     HttpConnectionManager httpConnectionManager,
                                     CommonRepositoryService commonRepositoryService) {
        super(messages);
        this.jsonValidator = jsonValidator;
        this.objectMapper = objectMapper;
        this.transactionRepository = transactionRepository;
        this.connectionManager = httpConnectionManager;
        this.commonRepositoryService = commonRepositoryService;
    }

    /**
     * It will execute void transaction and save details
     *
     * @param request executeTransactionRequest
     * @return executeTransactionRequest
     */
    public ExecuteTransactionResponse executeTransaction(ExecuteTransactionRequest request) {

        log.info("started executing void transaction");
        evaluate(request);
        Optional<TransactionData> saleTransactionData;
        String requestType = null;
        String reversalStatus = null;

        saleTransactionData = Optional.ofNullable(transactionRepository
                .fetchSaleTransaction(request.getPaymentRequestDto().getF041(),
                        request.getPaymentRequestDto().getF042(), request.getPaymentRequestDto().getF062(),
                        request.getDeviceMetadata().getDeviceId(), request.getPaymentRequestDto().getF057())
                .orElseThrow(() -> new IPISOException(request.getApiInContext().getInputRefId(),
                        AppErrorConstants.INVALID_TRANSACTION_REQUEST)));

        if (saleTransactionData.isPresent()) {
            if (request.getPaymentRequestDto().getF011().equals(saleTransactionData.get().getStanNo())
                    && TIMEOUT_RESPONSE_CODE.equals(request.getPaymentRequestDto().getF039())) {
                requestType = RequestType.REVERSAL.name();
                reversalStatus = ReversalStatus.R.name();
            } else {
                requestType = RequestType.VOID.name();
                reversalStatus = ReversalStatus.V.name();
            }
        }

        log.info("fetch payment processor details {}", request.getAcquirerId());
        TransactionPaymentProcessor transactionPaymentProcessor = commonRepositoryService.fetchTransactionPaymentProcessor(
                request.getAcquirerId(), request.getApiInContext().getInputRefId());

        log.info("fetch payment processor mid tid {}", request.getAcquirerId());
        TransactionPaymentProcessorWithMidAndTid transactionPaymentProcessorWithMidAndTid = commonRepositoryService
                .fetchTransactionPaymentProcessorWithMidAndTid(transactionPaymentProcessor.getId());

        log.info("{} extract request data into transaction entity", requestType);
        TransactionData transactionData = CommonUtils.extractTransactionDataToEntity(
                request, transactionPaymentProcessorWithMidAndTid, reversalStatus, requestType, transactionPaymentProcessor);
        log.info("save {} transaction details before transactions {}", requestType, transactionData);
        commonRepositoryService.saveTransaction(transactionData, request.getApiInContext().getInputRefId());

        log.info("call processor api");
        PaymentResponseDto paymentResponseDto = CommonUtils.callApiToSendPaymentRequest(request.getPaymentRequestDto(),
                transactionPaymentProcessor.getPpBaseUrl(), connectionManager, objectMapper, request.getApiInContext().getInputRefId());

        log.info("save {} transaction details after transaction {}", requestType, transactionData);
        TransactionData txnData = CommonUtils.updateResponseDetailsInTxnTable(paymentResponseDto, transactionData);
        transactionRepository.updateSaleTransactionDetails(txnData.getPpResponseCode(), txnData.getTransactionStatus(), txnData.getPpTxnRrn(), txnData.getPpAuthCode(),
                txnData.getStanNo(), txnData.getTid(), txnData.getMid(), txnData.getAccLast4());


        saleTransactionData.ifPresent(saleTxnData -> {
            if (APPROVED_CODE.equals(paymentResponseDto.getF039())) {
                if (request.getPaymentRequestDto().getF011().equals(saleTxnData.getStanNo())
                        && TIMEOUT_RESPONSE_CODE.equals(request.getPaymentRequestDto().getF039())) {
                    transactionRepository.updateTimeOutTransactions(ReversalStatus.A.name(), saleTxnData.getTid(),
                            saleTxnData.getMid(), saleTxnData.getInvoiceNumber(), saleTxnData.getDeviceId(), saleTxnData.getTransactionStatus());
                } else {
                    transactionRepository.updateVoidTxnToSaleTxn(paymentResponseDto.getF037(), CommonUtils.convertToTimestamp(paymentResponseDto.getF013(),
                                    paymentResponseDto.getF012()),
                            saleTxnData.getStanNo(), saleTxnData.getTid(), saleTxnData.getMid());
                }
            }
        });

        log.info("{} transaction completed successfully {}", requestType, transactionData);
        return CommonUtils.buildTransactionResponse(request, paymentResponseDto, messages);
    }

    @Override
    public void evaluate(ExecuteTransactionRequest executeTransactionRequest) throws CommonValidationException {
        jsonValidator.validate(executeTransactionRequest);
    }

}
