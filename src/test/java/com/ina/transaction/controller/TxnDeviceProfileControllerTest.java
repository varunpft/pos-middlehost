package com.ina.transaction.controller;

import com.ina.CommonRequestHandler;
import com.ina.transaction.dto.TxnDeviceProfileDto;
import com.ina.transaction.model.TxnDeviceProfileResponse;
import com.ina.transaction.service.TxnDeviceProfileService;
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
class TxnDeviceProfileControllerTest {

    @InjectMocks
    TxnDeviceProfileController txnDeviceProfileController;

    @Mock
    TxnDeviceProfileService txnDeviceProfileService;

    @Test
    void testSaveTxnDeviceProfile() {
        TxnDeviceProfileDto txnDeviceProfileDto = new TxnDeviceProfileDto();
        txnDeviceProfileDto.setApiInContext(CommonRequestHandler.getApiInContext());
        TxnDeviceProfileResponse txnDeviceProfileResponse = new TxnDeviceProfileResponse();
        when(txnDeviceProfileService.saveOrUpdateTxnDeviceProfileResponse(any()))
                .thenReturn(txnDeviceProfileResponse);

        TxnDeviceProfileResponse txnDeviceProfileResponse1 = txnDeviceProfileController.saveOrUpdateTxnDeviceProfile(txnDeviceProfileDto);
        Assertions.assertNotNull(txnDeviceProfileResponse1);

    }

}
