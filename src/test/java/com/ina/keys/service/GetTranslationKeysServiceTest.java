package com.ina.keys.service;

import com.ina.common.crypto.model.keys.KeysMetadataResponse;
import com.ina.common.crypto.model.keys.TranslationKeysResponse;
import com.ina.common.crypto.service.TranslationKeyGenerationService;
import com.ina.common.model.ApiInContext;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.DeviceMetadata;
import com.ina.common.response.message.InaPayMessages;
import com.ina.keys.model.GetTranslationKeysRequest;
import com.ina.keys.model.GetTranslationKeysResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class GetTranslationKeysServiceTest {

    @Mock
    private InaPayMessages inaPayMessages;

    @Mock
    private TranslationKeyGenerationService translationKeyGenerationService;

    @InjectMocks
    private GetTranslationKeysService getTranslationKeysService;

    @Test
    void testGetTranslationKeysSuccess() throws Exception {
        GetTranslationKeysRequest request = new GetTranslationKeysRequest();

        request.setApiInContext(ApiInContext.builder().build());
        request.setDeviceMetadata(DeviceMetadata.builder().build());

        TranslationKeysResponse translationKeysResponse = getTranslationKeysResponse();

        when(translationKeyGenerationService.getIPEKData(any(), any(), any())).thenReturn(translationKeysResponse);
        when(inaPayMessages.get(any())).thenReturn("SUCCESS");

        GetTranslationKeysResponse response = getTranslationKeysService.getTranslationKeys(request);

        assertNotNull(response);
        assertNotNull(response.getApiOutContext());
        assertEquals("SUCCESS", response.getApiOutContext().getStatus());
    }

    @Test
    void testGetTranslationKeysFailure() throws Exception {
        GetTranslationKeysRequest request = new GetTranslationKeysRequest();

        request.setApiInContext(ApiInContext.builder().build());
        request.setDeviceMetadata(DeviceMetadata.builder().build());

        TranslationKeysResponse translationKeysResponse = getTranslationKeysResponse();

        when(translationKeyGenerationService.getIPEKData(any(), any(), any())).thenReturn(translationKeysResponse);
        when(inaPayMessages.get(any())).thenReturn("FAILURE");

        GetTranslationKeysResponse response = getTranslationKeysService.getTranslationKeys(request);

        assertNotNull(response);
        assertNotNull(response.getApiOutContext());
        assertEquals("FAILURE", response.getApiOutContext().getStatus());
    }

    private static TranslationKeysResponse getTranslationKeysResponse() {
        TranslationKeysResponse translationKeysResponse = new TranslationKeysResponse();
        Map<String, KeysMetadataResponse> keysMetadataResponseMap = new HashMap<>();
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setStatus("SUCCESS");
        translationKeysResponse.setApiOutContext(apiOutContext);

        KeysMetadataResponse pinKey = new KeysMetadataResponse();
        pinKey.setData("pinKey-value");
        keysMetadataResponseMap.put("pinKey", pinKey);
        KeysMetadataResponse macKey = new KeysMetadataResponse();
        macKey.setData("macKey-value");
        keysMetadataResponseMap.put("macKey", macKey);
        KeysMetadataResponse dataEncKey = new KeysMetadataResponse();
        dataEncKey.setData("dataEncKey-value");
        keysMetadataResponseMap.put("dataEncKey", dataEncKey);
        translationKeysResponse.setTranslationKeys(keysMetadataResponseMap);
        return translationKeysResponse;
    }
}