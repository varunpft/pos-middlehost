package com.ina.transaction.service;

import com.ina.CommonRequestHandler;
import com.ina.common.response.message.InaPayMessages;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.dto.TxnDeviceProfileDto;
import com.ina.transaction.entity.TxnDeviceProfile;
import com.ina.transaction.enums.DeviceStatus;
import com.ina.transaction.model.TxnDeviceProfileResponse;
import com.ina.transaction.repository.AuditDetailsRepository;
import com.ina.transaction.repository.TxnDeviceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class TxnDeviceProfileServiceTest {

    @InjectMocks
    TxnDeviceProfileService txnDeviceProfileService;

    @Mock
    CommonRepositoryService commonRepositoryService;

    @Mock
    TxnDeviceRepository txnDeviceRepository;

    @Mock
    private InaPayMessages messages;

    @Mock
    SecurityContext securityContext;

    @Mock
    Authentication authentication;

    @Mock
    AuditDetailsRepository auditDetailsRepository;

    @Mock
    Jwt jwt;

    @Test
    void testSaveTxnDeviceProfileResponse() {
        mockSecurity();
        TxnDeviceProfileDto txnDeviceProfileDto = new TxnDeviceProfileDto();
        txnDeviceProfileDto.setTid("12");
        txnDeviceProfileDto.setMid("14");
        txnDeviceProfileDto.setSerialId("1234");
        txnDeviceProfileDto.setStatus(DeviceStatus.A.name());
        txnDeviceProfileDto.setEnteredBy("user");
        txnDeviceProfileDto.setEntryDate("2025-02-13T10:00:00.000Z");

        txnDeviceProfileDto.setApiInContext(CommonRequestHandler.getApiInContext());

        when(commonRepositoryService.fetchDeviceProfileDetails(any())).thenReturn(null);

        String successMessage = "Success";
        lenient().when(messages.get(AppErrorConstants.SUCCESS_CODE)).thenReturn(successMessage);

        TxnDeviceProfile txnDeviceProfile = new TxnDeviceProfile();
        when(txnDeviceRepository.save(any())).thenReturn(txnDeviceProfile);

        TxnDeviceProfileResponse txnDeviceProfileResponse = txnDeviceProfileService.saveOrUpdateTxnDeviceProfileResponse(txnDeviceProfileDto);
        assertNotNull(txnDeviceProfileResponse);
        assertEquals(txnDeviceProfileResponse.getApiOutContext().getOutputRefId(),
                txnDeviceProfileDto.getApiInContext().getInputRefId());
    }

    @Test
    void testUpdateTxnDeviceProfileResponseException() {
        mockSecurity();
        TxnDeviceProfileDto txnDeviceProfileDto = new TxnDeviceProfileDto();
        txnDeviceProfileDto.setTid("12");
        txnDeviceProfileDto.setMid("14");
        txnDeviceProfileDto.setSerialId("1234");
        txnDeviceProfileDto.setStatus(DeviceStatus.A.name());
        txnDeviceProfileDto.setEnteredBy("user");
        txnDeviceProfileDto.setEntryDate("2025-02-13T10:00:00.000Z");

        txnDeviceProfileDto.setApiInContext(CommonRequestHandler.getApiInContext());

        String successMessage = "Success";
        lenient().when(messages.get(AppErrorConstants.SUCCESS_CODE)).thenReturn(successMessage);

        TxnDeviceProfile txnDeviceProfile = new TxnDeviceProfile();
        when(txnDeviceRepository.save(any())).thenReturn(txnDeviceProfile);
        TxnDeviceProfileResponse txnDeviceProfileResponse = txnDeviceProfileService.updateTxnDeviceProfileResponse(txnDeviceProfileDto, txnDeviceProfile);
        assertNotNull(txnDeviceProfileResponse);
        assertEquals(txnDeviceProfileResponse.getApiOutContext().getOutputRefId(),
                txnDeviceProfileDto.getApiInContext().getInputRefId());
    }

    void mockSecurity() {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(jwt);
        when(jwt.getClaims()).thenReturn(Map.of("sid", "12345678"));
    }

}
