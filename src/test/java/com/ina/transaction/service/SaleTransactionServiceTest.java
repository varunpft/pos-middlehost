package com.ina.transaction.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.connector.ClientService;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.response.message.InaPayMessages;
import com.ina.constants.AppErrorConstants;
import com.ina.iso.ISO8583Packager;
import com.ina.iso.ISORequestValidator;
import com.ina.iso.model.TransactionData;
import com.ina.json.validator.JSONValidator;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.ExecuteTransactionResponse;
import com.ina.transaction.model.PaymentRequest;
import com.ina.transaction.model.PaymentResponse;
import com.ina.transaction.repository.TransactionRepository;
import org.jpos.iso.ISOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.ina.CommonRequestHandler.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class SaleTransactionServiceTest {

    @InjectMocks
    private SaleTransactionService saleTransactionService;

    @Mock
    private CommonRepositoryService commonRepositoryService;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private HttpConnectionManager mockHttpConnectionManager;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private JSONValidator jsonValidator;

    @Mock
    private ISO8583Packager iso8583Packager;

    @Mock
    private ClientService<PaymentRequest, Map> mockClientService;

    @Mock
    private RestTemplate mockRestTemplate;

    @Mock
    private InaPayMessages messages;

    @Mock
    private ISORequestValidator isoRequestValidator;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSaleExecuteTransactionRBL() throws ISOException, IOException {
        when(commonRepositoryService.fetchTransactionPaymentProcessor(any(Integer.class), any(String.class)))
                .thenReturn(createTransactionPaymentProcessor("RBL Bank Ltd"));
        when(commonRepositoryService.fetchTransactionPaymentProcessorWithMidAndTid(any()))
                .thenReturn(createTransactionPaymentProcessorWithMidTid());
        doNothing().when(jsonValidator).validate(any());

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
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);
        ExecuteTransactionResponse executeTransactionResponse = saleTransactionService.executeTransaction(executeTransactionRequest);
        assertNotNull(executeTransactionResponse);
        assertEquals(executeTransactionResponse.getApiOutContext().getOutputRefId(),
                executeTransactionRequest.getApiInContext().getInputRefId());
    }

    @Test
    void testExecuteTransactionHDFC() throws ISOException, IOException {
        when(commonRepositoryService.fetchTransactionPaymentProcessor(any(Integer.class), any(String.class)))
                .thenReturn(createTransactionPaymentProcessor("Hdfc Bank Ltd"));
        when(commonRepositoryService.fetchTransactionPaymentProcessorWithMidAndTid(any()))
                .thenReturn(createTransactionPaymentProcessorWithMidTid());
        doNothing().when(isoRequestValidator).validate(any());
        TransactionData transactionData = getTransactionData();

        when(iso8583Packager.pack(any(), any())).thenReturn("1234567");
        doNothing().when(iso8583Packager).loadISO8583Packager();

        when(iso8583Packager.unPack(anyString(), anyString())).thenReturn(transactionData);

        ResponseEntity<Object> responseEntity = new ResponseEntity<>(createMap(), HttpStatus.OK);

        String fullURL = "https://rbl.com";
        lenient().when(mockRestTemplate.exchange(
                eq(fullURL),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(Object.class),
                any(Object[].class)
        )).thenReturn(responseEntity);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("F001", "123");

        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(29);
        ExecuteTransactionResponse executeTransactionResponse = saleTransactionService.executeTransaction(executeTransactionRequest);
        assertNotNull(executeTransactionResponse);
        assertEquals(executeTransactionResponse.getApiOutContext().getOutputRefId(),
                executeTransactionRequest.getApiInContext().getInputRefId());
    }

    private TransactionData getTransactionData() {
        TransactionData transactionData = new TransactionData();
        transactionData.setTotalAmount("23");
        transactionData.setSystemTraceNumber("12");
        transactionData.setDeviceTime("123");
        transactionData.setDeviceDate("2345");
        transactionData.setNetworkIntId("456");
        transactionData.setTerminalId("123");
        transactionData.setPrintData("          RBL Bank Ltd\\n              ZYRO\\n         GAUTAM BUDDHA\\n Date/Time: 18/09/2025 13:00:17\\n\\nMID:107125300089356 TID:10424346\\nBATCH NO:250918    INV NR:69\\n              SALE\\nxxxxxxxxxxxx0011            CHIP\\nCARD TYPE : VISA\\nAID: A0000000031010\\nAPPNAME: NA\\nRRN:526113000053  AUTH ID:006296\\nTRAN AMOUNT : Rs. 8.52\\n\\n");
        return transactionData;
    }

}