package com.ina.transaction.service;

import com.ina.common.exception.CommonValidationException;
import com.ina.common.exception.IPISOException;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.entity.*;
import com.ina.transaction.enums.RequestType;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.repository.*;
import com.ina.transaction.utils.CommonUtils;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static com.ina.CommonRequestHandler.createExecuteTransactionRequest;
import static com.ina.CommonRequestHandler.createPaymentRequest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.util.AssertionErrors.assertEquals;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class CommonRepositoryServiceTest {

    @InjectMocks
    CommonRepositoryService commonRepositoryService;

    @Mock
    TransactionDeviceActivityRepository transactionDeviceActivityRepository;

    @Mock
    TransactionPaymentProcessorRepository transactionPaymentProcessorRepository;

    @Mock
    TransactionPaymentProcessorWithMidAndTidRepository transactionPaymentProcessorWithMidAndTidRepository;

    @Mock
    TxnDeviceRepository txnDeviceRepository;

    @Mock
    TransactionRepository transactionRepository;

    @Test
    void testSaveTransactionDeviceActivityDetails() {
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);
        when(transactionDeviceActivityRepository.save(any())).thenReturn(any());
        commonRepositoryService.saveTransactionDeviceActivityDetails(executeTransactionRequest, RequestType.SALE.name());
        Assertions.assertNotNull(executeTransactionRequest);
    }

    @Test
    void testUpdateTransactionDeviceActivityDetails() {
        doNothing().when(transactionDeviceActivityRepository).updateResponseCodeInTransactionDevice(any(), any(), any());
        commonRepositoryService.updateTransactionDeviceActivityDetails("1", "1", LocalDateTime.now());
        Mockito.verify(transactionDeviceActivityRepository, Mockito.times(1)).updateResponseCodeInTransactionDevice(any(), any(), any());
    }

    @Test
    void testFetchTransactionPaymentProcessor() {
        when(transactionPaymentProcessorRepository.findByPpId(anyInt())).thenReturn(java.util.Optional.empty());

        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            commonRepositoryService.fetchTransactionPaymentProcessor(12, "123");
        });

        assertEquals(AppErrorConstants.INVALID_ACQUIRER_ID, thrown.getCode(), "1001");
    }

    @Test
    void testFetchTransactionPaymentProcessorWithMidAndTid() {
        TransactionPaymentProcessorWithMidAndTid transactionPaymentProcessorWithMidAndTid = new TransactionPaymentProcessorWithMidAndTid();
        TxnPpMidTidPK txnPpMidTidPK = new TxnPpMidTidPK();
        txnPpMidTidPK.setId(UUID.randomUUID());
        transactionPaymentProcessorWithMidAndTid.setId(txnPpMidTidPK);
        when(transactionPaymentProcessorWithMidAndTidRepository.findByIdId(any())).thenReturn(Optional.of(transactionPaymentProcessorWithMidAndTid));
        TransactionPaymentProcessorWithMidAndTid transactionPaymentProcessorWithMidAndTid1 = commonRepositoryService.fetchTransactionPaymentProcessorWithMidAndTid(UUID.randomUUID());
        Assertions.assertNotNull(transactionPaymentProcessorWithMidAndTid1);
    }

    @Test
    void testCheckTerminalIsActiveOrInActive() {
        when(txnDeviceRepository.findByIdMidTidSerialId(any(), any(), any()))
                .thenReturn(Optional.of(TxnDeviceProfile.builder().batchNo(000001).batchStartTransactionDate(CommonUtils.getCurrentTimeStamp())
                        .batchEndTransactionDate(CommonUtils.getCurrentTimeStamp()).status("I").build()));
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            commonRepositoryService.checkTerminalIsActiveOrInActive("1", "12", "123", "3", "45");
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_TERMINAL_ACTIVITY, thrown.getCode());
    }

    @Test
    void testCheckTerminalDetailsNotFound() {
        when(txnDeviceRepository.findByIdMidTidSerialId(any(), any(), any()))
                .thenReturn(Optional.empty());
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            commonRepositoryService.checkTerminalIsActiveOrInActive("1", "12", "123", "3", "45");
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_TERMINAL_DETAILS_NOT_FOUND, thrown.getCode());
    }

    //@Test
    void testCheckBatchNo() {
        when(txnDeviceRepository.findByIdMidTidSerialId(any(), any(), any()))
                .thenReturn(Optional.of(TxnDeviceProfile.builder().batchNo(000001).batchStartTransactionDate(CommonUtils.getCurrentTimeStamp())
                        .batchEndTransactionDate(CommonUtils.getCurrentTimeStamp()).status("A").build()));
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            commonRepositoryService.checkTerminalIsActiveOrInActive("1", "12", "123", "3", "45");
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_BATCH_NO_SHOULD_BE_SYNC, thrown.getCode());
    }

    @Test
    void testCheckTerminalDetailsDeleted() {
        when(txnDeviceRepository.findByIdMidTidSerialId(any(), any(), any()))
                .thenReturn(Optional.of(TxnDeviceProfile.builder().batchNo(000001).batchStartTransactionDate(CommonUtils.getCurrentTimeStamp())
                        .batchEndTransactionDate(CommonUtils.getCurrentTimeStamp()).status("D").build()));
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            commonRepositoryService.checkTerminalIsActiveOrInActive("1", "12", "123", "3", "45");
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_TERMINAL_DETAILS_DELETED, thrown.getCode());
    }

    @Test
    void testFetchDeviceProfileDetails() {

        when(txnDeviceRepository.findByIdSerialId(any()))
                .thenReturn(Optional.of(TxnDeviceProfile.builder().batchNo(000001).build()));

        TxnDeviceProfile txnDeviceProfile = commonRepositoryService.fetchDeviceProfileDetails("1");
        Assertions.assertNotNull(txnDeviceProfile);
    }

    @Test
    void testSaveTransaction() {
        TransactionData transactionData = new TransactionData();
        transactionData.setTid("12");
        when(transactionRepository.save(any())).thenReturn(transactionData);

        commonRepositoryService.saveTransaction(transactionData, "12");
        Assertions.assertNotNull(transactionData);
    }

    @Test
    void testSaveTransactionDataIntegrityViolationException() {
        TransactionData transactionData = new TransactionData();
        transactionData.setTid("12");
        doThrow(new DataIntegrityViolationException("Integrity violation")).when(transactionRepository).save(transactionData);

        CommonValidationException exception = Assertions.assertThrows(CommonValidationException.class, () -> {
            commonRepositoryService.saveTransaction(transactionData, "12");
        });

        Assertions.assertEquals(AppErrorConstants.ERROR_INVALID_REQUEST + " Integrity violation", exception.getCode());
    }

    @Test
    void testSaveTransactionDataConstraintViolationException() {
        TransactionData transactionData = new TransactionData();
        transactionData.setTid("12");
        doThrow(new ConstraintViolationException("Constraint violation", null)).when(transactionRepository).save(transactionData);

        CommonValidationException exception = Assertions.assertThrows(CommonValidationException.class, () -> {
            commonRepositoryService.saveTransaction(transactionData, "12");
        });

        Assertions.assertEquals(AppErrorConstants.ERROR_INVALID_REQUEST + " Constraint violation", exception.getCode());
    }

    @Test
    void testSaveTransactionDataGenericException() {
        TransactionData transactionData = new TransactionData();
        transactionData.setTid("12");
        doThrow(new RuntimeException("Constraint violation")).when(transactionRepository).save(transactionData);

        CommonValidationException exception = Assertions.assertThrows(CommonValidationException.class, () -> {
            commonRepositoryService.saveTransaction(transactionData, "12");
        });

        Assertions.assertEquals(AppErrorConstants.ERROR_INVALID_REQUEST + " Constraint violation", exception.getCode());
    }


}
