package com.ina.transaction.service;

import com.ina.common.exception.IPISOException;
import com.ina.common.response.message.InaPayMessages;
import com.ina.constants.AppErrorConstants;
import com.ina.json.validator.JSONValidator;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.entity.TxnDeviceProfile;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.ExecuteTransactionResponse;
import com.ina.transaction.repository.TxnDeviceRepository;
import com.ina.transaction.utils.CommonUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.util.Optional;

import static com.ina.CommonRequestHandler.createExecuteTransactionRequest;
import static com.ina.CommonRequestHandler.createPaymentRequest;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class TxnBatchSyncServiceTest {

    @InjectMocks
    TxnBatchSyncService txnBatchSyncService;

    @Mock
    TxnDeviceRepository txnDeviceRepository;

    @Mock
    private JSONValidator jsonValidator;

    @Mock
    private InaPayMessages messages;

    @Test
    void testTxnBatchSync() {

        doNothing().when(jsonValidator).validate(any());

        when(txnDeviceRepository.findByIdMidTidSerialId(any(), any(), any()))
                .thenReturn(Optional.of( TxnDeviceProfile.builder().batchNo(000001).batchStartTransactionDate(CommonUtils.getCurrentTimeStamp())
                        .batchEndTransactionDate(CommonUtils.getCurrentTimeStamp()).build()));

        String successMessage = "Success";
        lenient().when(messages.get(AppErrorConstants.SUCCESS_CODE)).thenReturn(successMessage);

        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);

        ExecuteTransactionResponse executeTransactionResponse = txnBatchSyncService.fetchBatchSyncNo(executeTransactionRequest);
        assertNotNull(executeTransactionResponse);
        assertEquals(executeTransactionResponse.getApiOutContext().getOutputRefId(),
                executeTransactionRequest.getApiInContext().getInputRefId());
    }

    @Test
    void testBatchSyncException() {
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);

        doNothing().when(jsonValidator).validate(any());

        when(txnDeviceRepository.findByIdMidTidSerialId(any(), any(), any()))
                .thenReturn(Optional.empty());

        IPISOException thrown = assertThrows(IPISOException.class, () -> {
            txnBatchSyncService.fetchBatchSyncNo(executeTransactionRequest);
        });

        assertEquals(AppErrorConstants.ERROR_INVALID_REQUEST, thrown.getCode());
    }

}
