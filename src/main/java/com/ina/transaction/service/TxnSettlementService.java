package com.ina.transaction.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.exception.IPISOException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;
import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.json.model.P63RblSettlementTxnData;
import com.ina.json.validator.JSONValidator;
import com.ina.transaction.dto.PaymentResponseDto;
import com.ina.transaction.entity.TxnSettlement;
import com.ina.transaction.entity.TxnDeviceProfile;
import com.ina.transaction.entity.TransactionData;
import com.ina.transaction.enums.Settlement;
import com.ina.transaction.enums.MessageTypeIndicator;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.ExecuteTransactionResponse;
import com.ina.transaction.model.TransactionSearch;
import com.ina.transaction.repository.TxnSettlementRepository;
import com.ina.transaction.repository.TxnDeviceRepository;
import com.ina.transaction.repository.TransactionRepository;
import com.ina.transaction.utils.CommonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Service
@Slf4j
public class TxnSettlementService extends CommonValidator<ExecuteTransactionRequest> {

    JSONValidator jsonValidator;

    ObjectMapper objectMapper;

    TransactionRepository transactionRepository;

    TxnDeviceRepository txnDeviceRepository;

    TxnSettlementRepository txnSettlementRepository;

    @Autowired
    protected TxnSettlementService(InaPayMessages messages,
                                   JSONValidator jsonValidator,
                                   ObjectMapper objectMapper,
                                   TransactionRepository transactionRepository,
                                   TxnDeviceRepository txnDeviceRepository,
                                   TxnSettlementRepository txnSettlementRepository) {
        super(messages);
        this.jsonValidator = jsonValidator;
        this.objectMapper = objectMapper;
        this.transactionRepository = transactionRepository;
        this.txnDeviceRepository = txnDeviceRepository;
        this.txnSettlementRepository = txnSettlementRepository;
    }

    /**
     * This is Txn settlement
     *
     * @param request batch settlement request
     * @return execute transaction response
     * @throws JsonProcessingException
     */
    public ExecuteTransactionResponse executeTransaction(ExecuteTransactionRequest request) throws JsonProcessingException {
        evaluate(request);

        log.info("fetch txn device profile details");
        Optional<TxnDeviceProfile> deviceProfile = txnDeviceRepository.findByIdMidTidSerialId(request.getPaymentRequestDto().getF041(),
                request.getPaymentRequestDto().getF042(), request.getDeviceMetadata().getDeviceId());

        AtomicReference<TransactionSearch> search = new AtomicReference<>(new TransactionSearch());
        AtomicReference<String> startTransactionDate = new AtomicReference<>();
        String lastCurrentTimestamp = CommonUtils.getTimesAndZone();

        AtomicInteger batchNo = new AtomicInteger(0);

        deviceProfile.ifPresent(profile -> {
            log.info("check pos batchNo and txn batchNo same or not");
            if (!String.format("%06d", profile.getBatchNo() + 1).equals(request.getPaymentRequestDto().getF057())) {
                throw new IPISOException(request.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_BATCH_NUMBER);
            }

            startTransactionDate.set(getStartDateTimestamp(deviceProfile.get().getBatchEndTransactionDate()));

            search.set(TransactionSearch.builder()
                            .tid(request.getPaymentRequestDto().getF041())
                            .mid(request.getPaymentRequestDto().getF042())
                            .deviceId(request.getDeviceMetadata().getDeviceId())
                            .batchNo(request.getPaymentRequestDto().getF057())
                    .build());

            batchNo.set(deviceProfile.get().getBatchNo() == 0 ? 1 : deviceProfile.get().getBatchNo() + 1);
        });

        P63RblSettlementTxnData p63RblSettlementTxnData = objectMapper.readValue(request.getPaymentRequestDto().getF063(),
                P63RblSettlementTxnData.class);
        log.info("search transaction api call to fetch txn for settlement");
        List<TransactionData> transactionData = transactionRepository.findAll(TransactionService.searchCriteriaBuilder(search.get()),
                search.get().getSortBy() != null ? Sort.by(search.get().getSortBy()) : Sort.unsorted());

        if (transactionData.isEmpty()) {
            throw new IPISOException(request.getApiInContext().getInputRefId()
                    , AppErrorConstants.INVALID_NO_TRANSACTION_RECORD_FOUND);
        }

        validateRblSettlementTotalCount(request, p63RblSettlementTxnData, transactionData);

        log.info("save txn settlement details");
        txnSettlementRepository.save(buildSettlementEntity(request, batchNo.get(), CommonUtils.convertStringToTimeStamp(startTransactionDate.get()),
                CommonUtils.convertStringToTimeStamp(lastCurrentTimestamp), p63RblSettlementTxnData));

        log.info("update batchNo in device profile table for next settlement");
        txnDeviceRepository.updateBatchNoStartEndDateInDeviceProfile(request.getPaymentRequestDto().getF041(),
                request.getPaymentRequestDto().getF042(), request.getDeviceMetadata().getDeviceId(), batchNo.get(), CommonUtils.convertStringToTimeStamp(startTransactionDate.get()),
                CommonUtils.convertStringToTimeStamp(lastCurrentTimestamp), Settlement.S.name());

        log.info("update batch status to txn table");
        transactionRepository.updateBatchStatusInTxn(Settlement.S.name(), transactionData.getFirst().getBatchNo());

        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setCode(AppErrorConstants.SUCCESS_CODE);
        apiOutContext.setMessage(messages.get(AppConstants.BATCH_SETTLEMENT_SUCCESSFULLY));
        apiOutContext.setTimeStamp(CommonUtils.getTimesAndZone());
        apiOutContext.setOutputRefId(request.getApiInContext().getInputRefId());
        return getExecuteTransactionResponse(apiOutContext);
    }

    private static ExecuteTransactionResponse getExecuteTransactionResponse(ApiOutContext apiOutContext) {
        PaymentResponseDto paymentResponseDto = new PaymentResponseDto();
        paymentResponseDto.setF039(AppConstants.APPROVED_CODE);
        paymentResponseDto.setF104(AppConstants.RBL_BANK_PVT_LTD);
        paymentResponseDto.setMsgType(MessageTypeIndicator.SETTLEMENT_RESP.getCode());
        ExecuteTransactionResponse executeTransactionResponse = new ExecuteTransactionResponse();
        executeTransactionResponse.setApiOutContext(apiOutContext);
        executeTransactionResponse.setPaymentResponseDto(paymentResponseDto);
        return executeTransactionResponse;
    }

    /**
     * @param request                    request
     * @param batchNo                    batchNo
     * @param firstTransactionDate       firstTransactionDate
     * @param lastCurrentTimestamp       lastCurrentTimestamp
     * @param p63RblBatchTransactionData p63RblBatchTransactionData
     * @return it returns txnSettlement
     */
    private static TxnSettlement buildSettlementEntity(ExecuteTransactionRequest request, int batchNo, Timestamp firstTransactionDate, Timestamp lastCurrentTimestamp, P63RblSettlementTxnData p63RblBatchTransactionData) {
        return TxnSettlement.builder()
                .mid(request.getPaymentRequestDto().getF042())
                .tid(request.getPaymentRequestDto().getF041())
                .batchNo(batchNo)
                .posBatchNo(batchNo)
                .batchStart(firstTransactionDate)
                .batchEnd(lastCurrentTimestamp)
                .batchExtracted(CommonUtils.getCurrentTimeStamp())
                .status(Settlement.S.name())
                .saleCount(p63RblBatchTransactionData.getSaleCount())
                .saleTotal(p63RblBatchTransactionData.getSaleTotal())
                .voidCount(p63RblBatchTransactionData.getVoidCount())
                .voidTotal(p63RblBatchTransactionData.getVoidTotal())
                .refundCount(p63RblBatchTransactionData.getRefundCount())
                .refundTotal(p63RblBatchTransactionData.getRefundTotal())
                .build();
    }

    /**
     * It validates the total, count of sale void refund txn
     *
     * @param request executeTransactionRequest
     * @param p63RblBatchTransactionData p63RblBatchTransactionData
     * @param transactionData transactionData
     */
    private static void validateRblSettlementTotalCount(ExecuteTransactionRequest request, P63RblSettlementTxnData p63RblBatchTransactionData, List<TransactionData> transactionData) {
        log.info("validate sale void refund total count");

            List<TransactionData> saleTransactionData = getTransactionTypeData(transactionData, MessageTypeIndicator.SALE);
            if (!Objects.equals(p63RblBatchTransactionData.getSaleCount(), saleTransactionData.size())) {
                throw new IPISOException(request.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_SALE_COUNT);
            }

            Long totalSaleAmount = saleTransactionData.stream().mapToLong(CommonUtils :: convertTxnAmountDoubleToLong).sum();
            if (!Objects.equals(p63RblBatchTransactionData.getSaleTotal(), totalSaleAmount)) {
                throw new IPISOException(request.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_SALE_TOTAL);
            }

            List<TransactionData> voidTransactionData = getTransactionTypeData(transactionData, MessageTypeIndicator.VOID);

            if (!Objects.equals(p63RblBatchTransactionData.getVoidCount(), voidTransactionData.size())) {
                throw new IPISOException(request.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_VOID_COUNT);
            }

            Long totalVoidAmount = voidTransactionData.stream().mapToLong(CommonUtils :: convertTxnAmountDoubleToLong).sum();
            if (!Objects.equals(p63RblBatchTransactionData.getVoidTotal(), totalVoidAmount)) {
                throw new IPISOException(request.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_VOID_TOTAL);
            }

            List<TransactionData> refundTransactionData = getTransactionTypeData(transactionData, MessageTypeIndicator.REFUND);

            if (!Objects.equals(p63RblBatchTransactionData.getRefundCount(), refundTransactionData.size())) {
                throw new IPISOException(request.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_REFUND_COUNT);
            }

            Long totalRefundAmount = refundTransactionData.stream().mapToLong(CommonUtils :: convertTxnAmountDoubleToLong ).sum();
            if (!Objects.equals(p63RblBatchTransactionData.getRefundTotal(), totalRefundAmount)) {
                throw new IPISOException(request.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_REFUND_TOTAL);
            }


    }

    private static List<TransactionData> getTransactionTypeData(List<TransactionData> transactionData, MessageTypeIndicator sale) {
        return transactionData.stream()
                .filter(txn -> txn.getTransType().equals(sale.name())).toList();
    }

    /**
     * convert timestamp to string
     *
     * @param timestamp timestamp
     * @return timestamp string
     */
    private String getStartDateTimestamp(Timestamp timestamp) {
        Instant instant = timestamp.toInstant();
        Instant newInstant = instant.plus(Duration.ofSeconds(1));
        Timestamp newTimestamp = Timestamp.from(newInstant);

        return newTimestamp.toInstant()
                .atZone(java.time.ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern(AppConstants.DATE_FORMAT));
    }

    @Override
    public void evaluate(ExecuteTransactionRequest executeTransactionRequest) throws CommonValidationException {
        log.info("validate settlement request");
        jsonValidator.validate(executeTransactionRequest);
    }
}
