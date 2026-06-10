package com.ina.transaction.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.exception.IPISOException;
import com.ina.common.response.message.InaPayMessages;
import com.ina.constants.AppErrorConstants;
import com.ina.json.model.P63RblSettlementTxnData;
import com.ina.json.validator.JSONValidator;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.entity.TransactionData;
import com.ina.transaction.entity.TxnDeviceProfile;
import com.ina.transaction.entity.TxnSettlement;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.ExecuteTransactionResponse;
import com.ina.transaction.repository.TransactionRepository;
import com.ina.transaction.repository.TxnDeviceRepository;
import com.ina.transaction.repository.TxnSettlementRepository;
import com.ina.transaction.utils.CommonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.ina.CommonRequestHandler.createExecuteTransactionRequest;
import static com.ina.CommonRequestHandler.createPaymentRequest;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class TxnSettlementServiceTest {

    @InjectMocks
    private TxnSettlementService txnSettlementService;

    @Mock
    TxnDeviceRepository txnDeviceRepository;

    @Mock
    ObjectMapper objectMapper;

    @Mock
    private JSONValidator jsonValidator;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TxnSettlementRepository txnSettlementRepository;

    @Mock
    private InaPayMessages messages;

    P63RblSettlementTxnData p63RblSettlementTxnData = null;

    @BeforeEach
    void setUp() {
        p63RblSettlementTxnData = new P63RblSettlementTxnData();
        p63RblSettlementTxnData.setSaleCount(1);
        p63RblSettlementTxnData.setSaleTotal(1000l);
        p63RblSettlementTxnData.setVoidCount(1);
        p63RblSettlementTxnData.setVoidTotal(1000l);
        p63RblSettlementTxnData.setRefundCount(1);
        p63RblSettlementTxnData.setRefundTotal(1000l);
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void testTxnServiceBatchNoException() {
        doNothing().when(jsonValidator).validate(any());

        when(txnDeviceRepository.findByIdMidTidSerialId(any(), any(), any()))
                .thenReturn(Optional.of( TxnDeviceProfile.builder().batchNo(000001).build()));

        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);

        IPISOException thrown = assertThrows(IPISOException.class, () -> {
            txnSettlementService.executeTransaction(executeTransactionRequest);
        });

        assertEquals(AppErrorConstants.INVALID_BATCH_NUMBER, thrown.getCode());
    }

    @Test
    void testTxnSettlementService() throws JsonProcessingException {


        ExecuteTransactionRequest executeTransactionRequest = mockTxnSettlementService();


        String successMessage = "Success";
        lenient().when(messages.get(AppErrorConstants.SUCCESS_CODE)).thenReturn(successMessage);

        TxnSettlement txnSettlement = new TxnSettlement();
        when(transactionRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(createTxnList(List.of("VOID", "SALE", "REFUND")));
        when(txnSettlementRepository.save(any())).thenReturn(txnSettlement);
        doNothing().when(txnDeviceRepository).updateBatchNoStartEndDateInDeviceProfile(any(), any(), any(), any(), any(), any(), any());
        ExecuteTransactionResponse executeTransactionResponse = txnSettlementService.executeTransaction(executeTransactionRequest);
        assertNotNull(executeTransactionResponse);
        assertEquals(executeTransactionResponse.getApiOutContext().getOutputRefId(),
                executeTransactionRequest.getApiInContext().getInputRefId());

    }

    @Test
    void testTxnSettlementServiceEmptyTxnData() throws JsonProcessingException {


        ExecuteTransactionRequest executeTransactionRequest = mockTxnSettlementService();


        String successMessage = "Success";
        lenient().when(messages.get(AppErrorConstants.SUCCESS_CODE)).thenReturn(successMessage);

        when(transactionRepository.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of());

        IPISOException thrown = assertThrows(IPISOException.class, () -> {
            txnSettlementService.executeTransaction(executeTransactionRequest);
        });

        assertEquals(AppErrorConstants.INVALID_NO_TRANSACTION_RECORD_FOUND, thrown.getCode());

    }

    @Test
    void testInvalidSaleCount() throws JsonProcessingException {

        p63RblSettlementTxnData.setSaleCount(2);
        IPISOException thrown = getIpisoException();

        assertEquals(AppErrorConstants.INVALID_SALE_COUNT, thrown.getCode());
    }

    @Test
    void testInvalidSaleTotal() throws JsonProcessingException {

        p63RblSettlementTxnData.setSaleTotal(2000l);
        IPISOException thrown = getIpisoException();

        assertEquals(AppErrorConstants.INVALID_SALE_TOTAL, thrown.getCode());
    }

    @Test
    void testInvalidVoidTotal() throws JsonProcessingException {

        p63RblSettlementTxnData.setVoidTotal(2000l);
        IPISOException thrown = getIpisoException();

        assertEquals(AppErrorConstants.INVALID_VOID_TOTAL, thrown.getCode());
    }

    @Test
    void testInvalidRefundTotal() throws JsonProcessingException {

        p63RblSettlementTxnData.setRefundTotal(2000l);
        IPISOException thrown = getIpisoException();

        assertEquals(AppErrorConstants.INVALID_REFUND_TOTAL, thrown.getCode());
    }

    @Test
    void testInvalidVoidCount() throws JsonProcessingException {
        p63RblSettlementTxnData.setVoidCount(2);
        IPISOException thrown = getIpisoException();

        assertEquals(AppErrorConstants.INVALID_VOID_COUNT, thrown.getCode());
    }

    @Test
    void testInvalidRefundCount() throws JsonProcessingException {
        p63RblSettlementTxnData.setRefundCount(2);
        IPISOException thrown = getIpisoException();

        assertEquals(AppErrorConstants.INVALID_REFUND_COUNT, thrown.getCode());
    }

    private IPISOException getIpisoException() throws JsonProcessingException {
        ExecuteTransactionRequest executeTransactionRequest = mockTxnSettlementService();

        String successMessage = "Success";
        lenient().when(messages.get(AppErrorConstants.SUCCESS_CODE)).thenReturn(successMessage);

        when(transactionRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(createTxnList(List.of("VOID", "SALE", "REFUND")));

        return assertThrows(IPISOException.class, () -> {
            txnSettlementService.executeTransaction(executeTransactionRequest);
        });
    }

    private List<TransactionData> createTxnList(List<String> transType) {
        List<TransactionData> transactionDataList = new ArrayList<>();
        transType.forEach(tranType -> {
            TransactionData transactionData = new TransactionData();
            transactionData.setTransType(tranType);
            transactionData.setTxnAmount(10.00d);
            transactionDataList.add(transactionData);
        });

        return transactionDataList;

    }

    private ExecuteTransactionRequest mockTxnSettlementService() throws JsonProcessingException {


        String jsonString = "{\"saleCount\":1,\"saleTotal\":5000,\"voidCount\":10,\"voidTotal\":200,\"refundCount\":5,\"refundTotal\":100}";
        lenient().when(objectMapper.readValue(jsonString, P63RblSettlementTxnData.class)).thenReturn(p63RblSettlementTxnData);

        when(objectMapper.readValue(any(String.class), eq(P63RblSettlementTxnData.class)))
                .thenReturn(p63RblSettlementTxnData);

        doNothing().when(jsonValidator).validate(any());

        when(txnDeviceRepository.findByIdMidTidSerialId(any(), any(), any()))
                .thenReturn(Optional.of( TxnDeviceProfile.builder().batchNo(000001).batchStartTransactionDate(CommonUtils.getCurrentTimeStamp())
                        .batchEndTransactionDate(CommonUtils.getCurrentTimeStamp()).build()));

        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF057("000002");
        paymentRequestDto.setF063("jsonString");
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);
        return executeTransactionRequest;
    }


}
