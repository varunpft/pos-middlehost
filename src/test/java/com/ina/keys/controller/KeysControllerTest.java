package com.ina.keys.controller;

import com.ina.keys.model.GetTranslationKeysRequest;
import com.ina.keys.model.GetTranslationKeysResponse;
import com.ina.keys.model.GetTransportKeysRequest;
import com.ina.keys.model.GetTransportKeysResponse;
import com.ina.keys.service.GetTranslationKeysService;
import com.ina.keys.service.GetTransportKeysService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static com.ina.CommonRequestHandler.*;


@ExtendWith(MockitoExtension.class)
class KeysControllerTest {

    @InjectMocks
    private KeysController keysController;

    @Mock
    private GetTransportKeysService getTransportKeysService;

    @Mock
    private GetTranslationKeysService getTranslationKeysService;

    private GetTransportKeysRequest getTransportKeysRequest;
    private GetTranslationKeysRequest getTranslationKeysRequest;

    @BeforeEach
    void setUp() {
        getTransportKeysRequest = new GetTransportKeysRequest();
        getTransportKeysRequest.setApiInContext(getApiInContext());

        getTranslationKeysRequest = new GetTranslationKeysRequest();
        getTranslationKeysRequest.setApiInContext(getApiInContext());
    }

    @Test
    void testGetTransportKeys() throws Exception {
        GetTransportKeysResponse mockResponse = new GetTransportKeysResponse();
        mockResponse.setApiOutContext(getApiOutContextData());

        when(getTransportKeysService.getTransportKeys(getTransportKeysRequest)).thenReturn(mockResponse);

        GetTransportKeysResponse response = keysController.getTransportKeys(getTransportKeysRequest);

        assertNotNull(response);
        assertNotNull(response.getApiOutContext());
        assertEquals(getTransportKeysRequest.getApiInContext().getInputRefId(), response.getApiOutContext().getOutputRefId());
    }

    @Test
    void testGetTranslationKeys() throws Exception {
        GetTranslationKeysResponse mockResponse = new GetTranslationKeysResponse();
        mockResponse.setApiOutContext(getApiOutContextData());

        when(getTranslationKeysService.getTranslationKeys(getTranslationKeysRequest)).thenReturn(mockResponse);

        GetTranslationKeysResponse response = keysController.getTranslationKeys(getTranslationKeysRequest);

        assertNotNull(response);
        assertNotNull(response.getApiOutContext());
        assertEquals(getTranslationKeysRequest.getApiInContext().getInputRefId(), response.getApiOutContext().getOutputRefId());
    }

}