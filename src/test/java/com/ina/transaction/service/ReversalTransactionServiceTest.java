package com.ina.transaction.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.connector.ClientService;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.response.message.InaPayMessages;
import com.ina.constants.AppErrorConstants;
import com.ina.json.validator.JSONValidator;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.entity.TransactionData;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.ExecuteTransactionResponse;
import com.ina.transaction.model.PaymentRequest;
import com.ina.transaction.model.PaymentResponse;
import com.ina.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static com.ina.CommonRequestHandler.*;
import static com.ina.CommonRequestHandler.getPaymentResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class ReversalTransactionServiceTest {

    @InjectMocks
    VoidTransactionService voidTransactionService;

    @Mock
    private JSONValidator jsonValidator;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CommonRepositoryService commonRepositoryService;

    @Mock
    private ClientService<PaymentRequest, Map> mockClientService;

    @Mock
    private HttpConnectionManager mockHttpConnectionManager;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private RestTemplate mockRestTemplate;

    @Mock
    private InaPayMessages messages;

    @Test
    void testReversalTransactionService() {

        when(commonRepositoryService.fetchTransactionPaymentProcessor(any(Integer.class), any(String.class)))
                .thenReturn(createTransactionPaymentProcessor("RBL Bank Ltd"));
        when(commonRepositoryService.fetchTransactionPaymentProcessorWithMidAndTid(any()))
                .thenReturn(createTransactionPaymentProcessorWithMidTid());

        doNothing().when(jsonValidator).validate(any());
        TransactionData transactionData = new TransactionData();
        transactionData.setTid("123");
        transactionData.setStanNo("040631");

        when(transactionRepository
                .fetchSaleTransaction(any(), any(), any(), any(), any())).thenReturn(Optional.of(transactionData));

        ResponseEntity<Object> responseEntity = new ResponseEntity<>(createMap(), HttpStatus.OK);

        String fullURL = "https://rbl.com";
        lenient().when(mockRestTemplate.exchange(
                eq(fullURL),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(Object.class),
                any(Object[].class)
        )).thenReturn(responseEntity);
        PaymentResponse paymentResponse = getPaymentResponse();

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("F001", "123");
        when(objectMapper.convertValue(any(Object.class), eq(PaymentResponse.class)))
                .thenReturn(paymentResponse);

        when(mockHttpConnectionManager.createRestTemplate(anyString(), anyString())).thenReturn(mockRestTemplate);

        String successMessage = "Success";
        lenient().when(messages.get(AppErrorConstants.SUCCESS_CODE)).thenReturn(successMessage);


        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF039("91");
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);
        ExecuteTransactionResponse executeTransactionResponse = voidTransactionService.executeTransaction(executeTransactionRequest);
        assertNotNull(executeTransactionResponse);
        assertEquals(executeTransactionResponse.getApiOutContext().getOutputRefId(),
                executeTransactionRequest.getApiInContext().getInputRefId());
    }
}
