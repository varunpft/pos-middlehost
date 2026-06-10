package com.ina.transaction.controller;

import com.ina.common.exception.IPISOException;
import com.ina.common.model.ApiInContext;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.DeviceMetadata;
import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.dto.PaymentResponseDto;
import com.ina.transaction.entity.TransactionDeviceActivity;
import com.ina.transaction.enums.MessageTypeIndicator;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.ExecuteTransactionResponse;
import com.ina.transaction.model.TransactionSearch;
import com.ina.transaction.model.TransactionSearchResponse;
import com.ina.transaction.service.*;
import org.jpos.iso.ISOException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.io.IOException;

import static com.ina.CommonRequestHandler.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    @InjectMocks
    private TransactionController transactionController;

    @Mock
    private SaleTransactionService saleTransactionService;

    @Mock
    private VoidTransactionService voidTransactionService;

    @Mock
    private RefundTransactionService refundTransactionService;

    @Mock
    private PreAuthTransactionService preAuthTransactionService;

    @Mock
    private PreAuthCompletionTransactionService preAuthCompletionTransactionService;

    @Mock
    private TxnSettlementService txnSettlementService;

    @Mock
    private TxnBatchSyncService txnBatchSyncService;

    private ExecuteTransactionRequest executeTransactionRequest;

    @Mock
    private CommonRepositoryService commonRepositoryService;

    @Mock
    private TransactionServiceFacade transactionServiceFacade;

    @Mock
    private TransactionService transactionService;

    @BeforeEach
    void before() {
        when(commonRepositoryService.saveTransactionDeviceActivityDetails(any(), any())).thenReturn(TransactionDeviceActivity
                .builder().id(1).build());
    }

    @Test
    void testSaleExecuteTransaction() throws ISOException, IOException {
        doNothing().when(commonRepositoryService).updateTransactionDeviceActivityDetails(any(), any(), any());
        createExecuteTransactionRequest();
        PaymentRequestDto paymentRequest = getPaymentRequest(MessageTypeIndicator.SALE.getCode());
        when(saleTransactionService.executeTransaction(executeTransactionRequest)).thenReturn(
                getTransactionResponse(MessageTypeIndicator.SALE.getCode())
        );
        when(transactionServiceFacade.getSaleTransactionService()).thenReturn(saleTransactionService);
        paymentRequest.setF003(AppConstants.SALE_PROCESSING_CODE);
        executeTransactionRequest.setPaymentRequestDto(paymentRequest);
        ExecuteTransactionResponse executeTransactionResponse = transactionController.executeTransaction(executeTransactionRequest);
        assertValidation(executeTransactionResponse, MessageTypeIndicator.SALE.getCode());
    }

    @Test
    void testVoidExecuteTransaction() throws ISOException, IOException {
        doNothing().when(commonRepositoryService).updateTransactionDeviceActivityDetails(any(), any(), any());

        createExecuteTransactionRequest();
        PaymentRequestDto paymentRequest = getPaymentRequest(MessageTypeIndicator.VOID_SALE.getCode());
        when(voidTransactionService.executeTransaction(executeTransactionRequest)).thenReturn(
                getTransactionResponse(MessageTypeIndicator.VOID_SALE.getCode())
        );
        when(transactionServiceFacade.getVoidTransactionService()).thenReturn(voidTransactionService);
        executeTransactionRequest.setPaymentRequestDto(paymentRequest);
        ExecuteTransactionResponse executeTransactionResponse = transactionController.executeTransaction(executeTransactionRequest);
        assertValidation(executeTransactionResponse, MessageTypeIndicator.VOID_SALE.getCode());
    }

    @Test
    void testRefundExecuteTransaction() throws ISOException, IOException {
        doNothing().when(commonRepositoryService).updateTransactionDeviceActivityDetails(any(), any(), any());

        createExecuteTransactionRequest();
        PaymentRequestDto paymentRequest = getPaymentRequest(MessageTypeIndicator.REFUND.getCode());
        paymentRequest.setF003(AppConstants.REFUND_PROCESSING_CODE);
        executeTransactionRequest.setPaymentRequestDto(paymentRequest);
        when(refundTransactionService.executeTransaction(executeTransactionRequest)).thenReturn(
                getTransactionResponse(MessageTypeIndicator.REFUND.getCode())
        );
        when(transactionServiceFacade.getRefundTransactionService()).thenReturn(refundTransactionService);
        executeTransactionRequest.setPaymentRequestDto(paymentRequest);
        ExecuteTransactionResponse executeTransactionResponse = transactionController.executeTransaction(executeTransactionRequest);
        assertValidation(executeTransactionResponse, MessageTypeIndicator.REFUND.getCode());
    }

    @Test
    void testPreAuthExecuteTransaction() throws ISOException, IOException {
        doNothing().when(commonRepositoryService).updateTransactionDeviceActivityDetails(any(), any(), any());

        createExecuteTransactionRequest();
        PaymentRequestDto paymentRequest = getPaymentRequest((MessageTypeIndicator.PREAUTH.getCode()));
        executeTransactionRequest.setPaymentRequestDto(paymentRequest);
        when(preAuthTransactionService.executeTransaction(executeTransactionRequest)).thenReturn(
                getTransactionResponse(MessageTypeIndicator.PREAUTH.getCode())
        );
        when(transactionServiceFacade.getPreAuthTransactionService()).thenReturn(preAuthTransactionService);
        ExecuteTransactionResponse executeTransactionResponse = transactionController.executeTransaction(executeTransactionRequest);
        assertValidation(executeTransactionResponse, MessageTypeIndicator.PREAUTH.getCode());
    }

    @Test
    void testPreAuthCompletionExecuteTransaction() throws ISOException, IOException {
        doNothing().when(commonRepositoryService).updateTransactionDeviceActivityDetails(any(), any(), any());

        createExecuteTransactionRequest();
        PaymentRequestDto paymentRequest = getPaymentRequest(MessageTypeIndicator.PRE_AUTH_COMPLETION.getCode());
        executeTransactionRequest.setPaymentRequestDto(paymentRequest);
        when(preAuthCompletionTransactionService.executeTransaction(executeTransactionRequest)).thenReturn(
                getTransactionResponse(MessageTypeIndicator.PRE_AUTH_COMPLETION.getCode())
        );
        when(transactionServiceFacade.getPreAuthCompletionTransactionService()).thenReturn(preAuthCompletionTransactionService);
        ExecuteTransactionResponse executeTransactionResponse = transactionController.executeTransaction(executeTransactionRequest);
        assertValidation(executeTransactionResponse, MessageTypeIndicator.PRE_AUTH_COMPLETION.getCode());
    }

    @Test
    void testSettlementExecuteTransaction() throws ISOException, IOException {
        doNothing().when(commonRepositoryService).updateTransactionDeviceActivityDetails(any(), any(), any());

        createExecuteTransactionRequest();
        PaymentRequestDto paymentRequest = getPaymentRequest(MessageTypeIndicator.SETTLEMENT.getCode());
        executeTransactionRequest.setPaymentRequestDto(paymentRequest);
        when(txnSettlementService.executeTransaction(executeTransactionRequest)).thenReturn(
                getTransactionResponse(MessageTypeIndicator.SETTLEMENT.getCode())
        );
        ExecuteTransactionResponse executeTransactionResponse = transactionController.executeTransaction(executeTransactionRequest);
        assertValidation(executeTransactionResponse, MessageTypeIndicator.PRE_AUTH_COMPLETION.getCode());
    }

    @Test
    void testBatchSyncExecuteTransaction() throws ISOException, IOException {
        doNothing().when(commonRepositoryService).updateTransactionDeviceActivityDetails(any(), any(), any());

        createExecuteTransactionRequest();
        PaymentRequestDto paymentRequest = getPaymentRequest(MessageTypeIndicator.BATCH_SYNC.getCode());
        executeTransactionRequest.setPaymentRequestDto(paymentRequest);
        when(txnBatchSyncService.fetchBatchSyncNo(executeTransactionRequest)).thenReturn(
                getTransactionResponse(MessageTypeIndicator.BATCH_SYNC.getCode())
        );
        ExecuteTransactionResponse executeTransactionResponse = transactionController.executeTransaction(executeTransactionRequest);
        assertValidation(executeTransactionResponse, MessageTypeIndicator.BATCH_SYNC.getCode());
    }

    @Test
    void testNoneExecuteTransaction() {
        createExecuteTransactionRequest();
        PaymentRequestDto paymentRequest = getPaymentRequest("1000");
        executeTransactionRequest.setPaymentRequestDto(paymentRequest);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            transactionController.executeTransaction(executeTransactionRequest);
        });
        assertEquals(AppErrorConstants.INVALID_MSG_TYPE, thrown.getCode());
    }

    private void createExecuteTransactionRequest() {
        executeTransactionRequest = new ExecuteTransactionRequest();
        ApiInContext apiInContext = getApiInContext();
        DeviceMetadata deviceMetadata = getDeviceMetadata();
        executeTransactionRequest.setApiInContext(apiInContext);
        executeTransactionRequest.setDeviceMetadata(deviceMetadata);
    }

    private ExecuteTransactionResponse getTransactionResponse(String msgType) {
        ExecuteTransactionResponse executeTransactionResponse = new ExecuteTransactionResponse();
        executeTransactionResponse.setApiOutContext(getApiOutContextData());
        PaymentResponseDto paymentResponseDto = new PaymentResponseDto();
        paymentResponseDto.setF039("00");
        paymentResponseDto.setMsgType(msgType);
        executeTransactionResponse.setPaymentResponseDto(paymentResponseDto);
        return executeTransactionResponse;
    }

    private void assertValidation(ExecuteTransactionResponse executeTransactionResponse, String msgType) {
        assertNotNull(executeTransactionResponse);
        assertNotNull(executeTransactionResponse.getPaymentResponseDto().getMsgType(), msgType);
        assertEquals(executeTransactionRequest.getApiInContext().getInputRefId(), executeTransactionResponse.getApiOutContext().getOutputRefId());
    }

    @Test
    void testSearchTransaction() {
        reset(commonRepositoryService);
        TransactionSearchResponse transactionSearchResponse = new TransactionSearchResponse();
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setMessage("success");
        transactionSearchResponse.setApiOutContext(apiOutContext);
        when(transactionService.searchTransactions(any())).thenReturn(transactionSearchResponse);
        TransactionSearchResponse transactionSearchResponse1 = transactionController
                .searchTransactions(TransactionSearch.builder().transactionNR("123").build());
        assertNotNull(transactionSearchResponse1);
    }
}