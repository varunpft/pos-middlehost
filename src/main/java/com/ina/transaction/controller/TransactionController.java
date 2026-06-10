package com.ina.transaction.controller;

import com.ina.common.exception.IPISOException;
import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.entity.TransactionDeviceActivity;
import com.ina.transaction.enums.MessageTypeIndicator;
import com.ina.transaction.enums.RequestType;
import com.ina.transaction.model.*;
import com.ina.transaction.service.*;
import lombok.extern.slf4j.Slf4j;
import org.jpos.iso.ISOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Objects;

import static com.ina.constants.ApiEndpoints.*;

@RestController
@RequestMapping(value = SERVER_CONTEXT_FOR_TRANSACTION + API + VERSION,
		consumes = MediaType.APPLICATION_JSON_VALUE,
		produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class TransactionController {

    CommonRepositoryService commonRepositoryService;

    TransactionService transactionService;

    TxnSettlementService txnSettlementService;

    TxnBatchSyncService txnBatchSyncService;

    TransactionServiceFacade transactionServiceFacade;

    @Autowired
    public TransactionController(TransactionServiceFacade transactionServiceFacade,
                                 CommonRepositoryService commonRepositoryService,
                                 TransactionService transactionService,
                                 TxnSettlementService txnSettlementService,
                                 TxnBatchSyncService txnBatchSyncService) {
        this.transactionServiceFacade = transactionServiceFacade;
        this.commonRepositoryService = commonRepositoryService;
        this.transactionService = transactionService;
        this.txnSettlementService =  txnSettlementService;
        this.txnBatchSyncService = txnBatchSyncService;
    }

    @PostMapping(EXECUTE_TRANSACTIONS)
    public ExecuteTransactionResponse executeTransaction(@RequestBody @Validated ExecuteTransactionRequest request) throws ISOException, IOException {
        ExecuteTransactionResponse executeTransactionResponse = null;
        log.info("Processing ExecuteTransactionRequest: {}", request);
        TransactionDeviceActivity transactionDeviceActivity = commonRepositoryService
                .saveTransactionDeviceActivityDetails(request, RequestType.SALE.name());
        if (!Objects.equals(MessageTypeIndicator.value(request.getPaymentRequestDto().getMsgType()),
                MessageTypeIndicator.BATCH_SYNC)) {
            commonRepositoryService.checkTerminalIsActiveOrInActive(request.getDeviceMetadata().getDeviceId(),
                    request.getPaymentRequestDto().getF041(),
                    request.getPaymentRequestDto().getF042(),
                    request.getApiInContext().getInputRefId(),
                    request.getPaymentRequestDto().getF057());
        }
        if (Objects.equals(MessageTypeIndicator.value(request.getPaymentRequestDto().getMsgType()),
                MessageTypeIndicator.SALE) && AppConstants.SALE_PROCESSING_CODE.equals(request.getPaymentRequestDto().getF003())) {
            executeTransactionResponse = transactionServiceFacade.getSaleTransactionService().executeTransaction(request);
        } else if (Objects.equals(MessageTypeIndicator.value(request.getPaymentRequestDto().getMsgType()),
                MessageTypeIndicator.VOID_SALE)) {
            executeTransactionResponse = transactionServiceFacade.getVoidTransactionService().executeTransaction(request);
        } else if (Objects.equals(MessageTypeIndicator.value(request.getPaymentRequestDto().getMsgType()),
                MessageTypeIndicator.SALE) && AppConstants.REFUND_PROCESSING_CODE.equals(request.getPaymentRequestDto().getF003())) {
            executeTransactionResponse = transactionServiceFacade.getRefundTransactionService().executeTransaction(request);
        } else if (Objects.equals(MessageTypeIndicator.value(request.getPaymentRequestDto().getMsgType()),
                MessageTypeIndicator.PREAUTH)) {
            executeTransactionResponse = transactionServiceFacade.getPreAuthTransactionService().executeTransaction(request);
        } else if (Objects.equals(MessageTypeIndicator.value(request.getPaymentRequestDto().getMsgType()),
                MessageTypeIndicator.PRE_AUTH_COMPLETION)) {
            executeTransactionResponse = transactionServiceFacade.getPreAuthCompletionTransactionService().executeTransaction(request);
        } else if(Objects.equals(MessageTypeIndicator.value(request.getPaymentRequestDto().getMsgType()),
                MessageTypeIndicator.SETTLEMENT)) {
            executeTransactionResponse = txnSettlementService.executeTransaction(request);
        } else if(Objects.equals(MessageTypeIndicator.value(request.getPaymentRequestDto().getMsgType()),
                MessageTypeIndicator.BATCH_SYNC)) {
            executeTransactionResponse = txnBatchSyncService.fetchBatchSyncNo(request);
        }
        else {
            throw new IPISOException(request.getApiInContext().getInputRefId(), AppErrorConstants.INVALID_MSG_TYPE);
        }

        commonRepositoryService.updateTransactionDeviceActivityDetails(transactionDeviceActivity.getDeviceId(),
                executeTransactionResponse.getPaymentResponseDto().getF039(), LocalDateTime.now());
        log.info("Processing ExecuteTransactionResponse: {}", executeTransactionResponse);
        return executeTransactionResponse;
    }


    @PostMapping(SEARCH_TRANSACTION)
    public TransactionSearchResponse searchTransactions(@RequestBody TransactionSearch transactionSearch) {
        return transactionService.searchTransactions(transactionSearch);
    }

    @PostMapping(GET_STATUS)
    public GetTxnStatusResponse getTransactionStatus(@RequestBody GetTxnStatusRequest request){

        System.out.println("Entering get status:");
        return transactionService.getTxnStatus(request.getCloudTransactionId());
        //return new GetTxnStatusResponse("0","Approved", "123456",
                //new GetTxnStatusNestedResponse("tid", "mid", "SALE", 1234,"1", "RRN", "ApprovalCode", "InvoiceNo", "CardNumber", "XX-XXXX", "CardType", "28", Timestamp.valueOf("2025-06-18 11:29:43.0")));
    }

}
