package com.ina.transaction.controller;

import com.ina.CommonRequestHandler;
import com.ina.common.model.CommonResponse;
import com.ina.transaction.dto.TransactionPaymentProcessorDto;
import com.ina.transaction.dto.TxnPaymentProcessorDto;
import com.ina.transaction.model.TransactionPaymentProcessorResponse;
import com.ina.transaction.service.TransactionPaymentProcessorService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class TransactionPaymentProcessorControllerTest {

    @InjectMocks
    TransactionPaymentProcessorController transactionPaymentProcessorController;

    @Mock
    TransactionPaymentProcessorService transactionPaymentProcessorService;

    @Test
    void testSaveAcquirerDetails() {
        TransactionPaymentProcessorDto transactionPaymentProcessorDto = new TransactionPaymentProcessorDto();
        transactionPaymentProcessorDto.setApiInContext(CommonRequestHandler.getApiInContext());
        TransactionPaymentProcessorResponse transactionPaymentProcessorResponse = new TransactionPaymentProcessorResponse();
        when(transactionPaymentProcessorService.saveAcquirerDetails(any())).thenReturn(transactionPaymentProcessorResponse);
        TransactionPaymentProcessorResponse transactionPaymentProcessorResponse1 = transactionPaymentProcessorController.saveAcquirerDetails(transactionPaymentProcessorDto);
        Assertions.assertNotNull(transactionPaymentProcessorResponse1);
    }

    @Test
    void testUpdateAcquirerDetails() {
        TransactionPaymentProcessorDto transactionPaymentProcessorDto = new TransactionPaymentProcessorDto();
        TransactionPaymentProcessorResponse transactionPaymentProcessorResponse = new TransactionPaymentProcessorResponse();
        when(transactionPaymentProcessorService.updateAcquirerDetails(any())).thenReturn(transactionPaymentProcessorResponse);
        TransactionPaymentProcessorResponse transactionPaymentProcessorResponse1 = transactionPaymentProcessorController.updateAcquirerDetails(transactionPaymentProcessorDto);
        Assertions.assertNotNull(transactionPaymentProcessorResponse1);
    }

    @Test
    void testDeleteAcquirerDetails() {
        TxnPaymentProcessorDto transactionPaymentProcessorDto = new TxnPaymentProcessorDto();
        CommonResponse commonResponse = new CommonResponse();
        when(transactionPaymentProcessorService.deleteAcquirerDetails(any())).thenReturn(commonResponse);
        CommonResponse commonResponse1 = transactionPaymentProcessorController.deleteAcquirerDetails(transactionPaymentProcessorDto);
        Assertions.assertNotNull(commonResponse1);
    }


}
