package com.ina.keys.service;

import com.ina.CommonRequestHandler;
import com.ina.common.crypto.model.keys.TransportKeyInfo;
import com.ina.common.crypto.model.keys.TransportKeyResponse;
import com.ina.common.crypto.service.TransportKeyGenerationService;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.DeviceMetadata;
import com.ina.common.response.message.InaPayMessages;
import com.ina.keys.model.GetTransportKeysRequest;
import com.ina.keys.model.GetTransportKeysResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetTransportKeysServiceTest {

    @Mock
    private TransportKeyGenerationService transportKeyGenerationService;

    @Mock
    private InaPayMessages messages;

    @InjectMocks
    private GetTransportKeysService getTransportKeysService;

    private GetTransportKeysRequest request;

    @BeforeEach
    void setUp() {
        request = new GetTransportKeysRequest();
        request.setEphemeralKey("1234");
        request.setApiInContext(CommonRequestHandler.getApiInContext());
        request.setDeviceMetadata(DeviceMetadata.builder().deviceId("123").build());
    }

    @Test
    void testGetTransportKeysSuccess() throws Exception {

        TransportKeyResponse transportKeyResponse = new TransportKeyResponse();
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setStatus("SUCCESS");

        TransportKeyInfo transportKeyInfo = mock(TransportKeyInfo.class);
        when(transportKeyInfo.getRecp_eph_pk()).thenReturn("mockPublicKey");
        when(transportKeyInfo.getKcv()).thenReturn("mockKcv");

        transportKeyResponse.setApiOutContext(apiOutContext);
        transportKeyResponse.setTransportKeyInfo(transportKeyInfo);

        when(transportKeyGenerationService.getTransportKey(anyString(), anyString(), anyString()))
                .thenReturn(transportKeyResponse);

        String message = "SUCCESS";
        when(messages.get(any())).thenReturn(message);

        GetTransportKeysResponse response = getTransportKeysService.getTransportKeys(request);

        assertNotNull(response);
        assertNotNull(response.getApiOutContext());
        assertEquals("SUCCESS", response.getApiOutContext().getStatus());
        assertNotNull(response.getHostEphemeralPublicKey());
        assertNotNull(response.getTransportKCV());
    }

    @Test
    void testGetTransportKeysFailure() throws Exception {

        TransportKeyResponse transportKeyResponse = new TransportKeyResponse();
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setStatus("FAILURE");

        transportKeyResponse.setApiOutContext(apiOutContext);
        String message = "SUCCESS";
        when(messages.get(any())).thenReturn(message);

        when(transportKeyGenerationService.getTransportKey(anyString(), anyString(), anyString()))
                .thenReturn(transportKeyResponse);

        GetTransportKeysResponse response = getTransportKeysService.getTransportKeys(request);

        assertNotNull(response);
        assertNotNull(response.getApiOutContext());

    }

    @Test
    void testGetTransportKeysExceptionHandling() throws Exception {

        when(transportKeyGenerationService.getTransportKey(anyString(), anyString(), anyString()))
                .thenThrow(new CommonValidationException("ERROR_CODE", "Validation failed"));

        GetTransportKeysResponse response = getTransportKeysService.getTransportKeys(request);

        assertNotNull(response);
        assertNotNull(response.getApiOutContext());
        assertEquals("Validation failed", response.getApiOutContext().getCode());
    }
}
