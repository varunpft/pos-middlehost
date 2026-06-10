package com.ina.transaction.service;

import com.ina.CommonRequestHandler;
import com.ina.common.exception.IPISOException;
import com.ina.common.model.ApiInContext;
import com.ina.common.model.CommonResponse;
import com.ina.common.response.message.InaPayMessages;
import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.dto.TransactionPaymentProcessorDto;
import com.ina.transaction.dto.TxnPaymentProcessorDto;
import com.ina.transaction.entity.AuditDetails;
import com.ina.transaction.entity.TransactionPaymentProcessor;
import com.ina.transaction.mapper.TransactionPaymentProcessorMapper;
import com.ina.transaction.model.TransactionPaymentProcessorResponse;
import com.ina.transaction.repository.AuditDetailsRepository;
import com.ina.transaction.repository.TransactionPaymentProcessorRepository;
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
import java.util.Optional;
import java.util.UUID;

import static com.ina.CommonRequestHandler.getApiInContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class TransactionPaymentProcessorServiceTest {

    @InjectMocks
    TransactionPaymentProcessorService transactionPaymentProcessorService;

    @Mock
    TransactionPaymentProcessorRepository transactionPaymentProcessorRepository;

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
    void testSaveAcquirerDetails() {
        mockSecurity();
        TransactionPaymentProcessorDto transactionPaymentProcessorDto = createTransactionPaymentProcessorDto();


        String successMessage = "Success";
        lenient().when(messages.get(AppErrorConstants.SUCCESS_CODE)).thenReturn(successMessage);

        TransactionPaymentProcessor transactionPaymentProcessor = TransactionPaymentProcessorMapper.INSTANCE.toEntity(transactionPaymentProcessorDto);

        when(transactionPaymentProcessorRepository.save(any())).thenReturn(transactionPaymentProcessor);
        when(auditDetailsRepository.save(any())).thenReturn(new AuditDetails());
        TransactionPaymentProcessorResponse transactionPaymentProcessorResponse = transactionPaymentProcessorService.saveAcquirerDetails(transactionPaymentProcessorDto);
        assertNotNull(transactionPaymentProcessorResponse);
        assertEquals(transactionPaymentProcessorResponse.getApiOutContext().getOutputRefId(),
                transactionPaymentProcessorDto.getApiInContext().getInputRefId());
    }

    private static TransactionPaymentProcessorDto createTransactionPaymentProcessorDto() {
        TransactionPaymentProcessorDto transactionPaymentProcessorDto = new TransactionPaymentProcessorDto();
        transactionPaymentProcessorDto.setPpId(28);
        transactionPaymentProcessorDto.setPpName("RBL");
        transactionPaymentProcessorDto.setPpBaseUrl("https://rbl.com");
        transactionPaymentProcessorDto.setApiInContext(getApiInContext());
        return transactionPaymentProcessorDto;
    }

    @Test
    void testSaveAcquirerDetailsException() {

        TransactionPaymentProcessorDto transactionPaymentProcessorDto = createTransactionPaymentProcessorDto();

        TransactionPaymentProcessor transactionPaymentProcessor = new TransactionPaymentProcessor();
        transactionPaymentProcessor.setId(UUID.randomUUID());


        when(transactionPaymentProcessorRepository
                .findByPpName(any())).thenReturn(Optional.of(transactionPaymentProcessor));

        IPISOException thrown = assertThrows(IPISOException.class, () -> {
            transactionPaymentProcessorService.saveAcquirerDetails(transactionPaymentProcessorDto);
        });

        assertEquals(AppErrorConstants.INVALID_PP_NAME, thrown.getCode());

    }

    @Test
    void testUpdateAcquirerDetails() {
        mockSecurity();
        TransactionPaymentProcessorDto transactionPaymentProcessorDto = createTransactionPaymentProcessorDto();

        String successMessage = "Success";
        lenient().when(messages.get(AppErrorConstants.SUCCESS_CODE)).thenReturn(successMessage);

        TransactionPaymentProcessor transactionPaymentProcessor = TransactionPaymentProcessorMapper.INSTANCE.toEntity(transactionPaymentProcessorDto);

        when(transactionPaymentProcessorRepository.findByPpName(any()))
                .thenReturn(Optional.ofNullable(transactionPaymentProcessor));

        when(transactionPaymentProcessorRepository.save(any())).thenReturn(transactionPaymentProcessor);
        TransactionPaymentProcessorResponse transactionPaymentProcessorResponse = transactionPaymentProcessorService.updateAcquirerDetails(transactionPaymentProcessorDto);
        assertNotNull(transactionPaymentProcessorResponse);
        assertEquals(transactionPaymentProcessorResponse.getApiOutContext().getOutputRefId(),
                transactionPaymentProcessorDto.getApiInContext().getInputRefId());
    }

    @Test
    void testUpdateAcquirerDetailsException() {

        TransactionPaymentProcessorDto transactionPaymentProcessorDto = createTransactionPaymentProcessorDto();

        TransactionPaymentProcessor transactionPaymentProcessor = new TransactionPaymentProcessor();
        transactionPaymentProcessor.setId(UUID.randomUUID());

        when(transactionPaymentProcessorRepository
                .findByPpName(any())).thenReturn(Optional.empty());

        IPISOException thrown = assertThrows(IPISOException.class, () -> {
            transactionPaymentProcessorService.updateAcquirerDetails(transactionPaymentProcessorDto);
        });

        assertEquals(AppErrorConstants.INVALID_PP_NAME, thrown.getCode());

    }

    @Test
    void testDeleteAcquirerDetailsException() {

        TxnPaymentProcessorDto transactionPaymentProcessorDto = new TxnPaymentProcessorDto();
        transactionPaymentProcessorDto.setPpName("abc");
        transactionPaymentProcessorDto.setApiInContext(ApiInContext.builder().inputRefId("123").build());

        CommonResponse commonResponse = new CommonResponse();
        commonResponse.setApiOutContext(CommonRequestHandler.getApiOutContextData());

        TransactionPaymentProcessor transactionPaymentProcessor = new TransactionPaymentProcessor();
        transactionPaymentProcessor.setId(UUID.randomUUID());

        String message = AppConstants.ACQUIRER_DELETED_SUCCESSFULLY;
        when(messages.get(any())).thenReturn(message);

        when(transactionPaymentProcessorRepository
                .findByPpName(any())).thenReturn(Optional.of(transactionPaymentProcessor));

        CommonResponse commonResponse1 = transactionPaymentProcessorService.deleteAcquirerDetails(transactionPaymentProcessorDto);

        assertNotNull(commonResponse1);
        assertEquals(commonResponse1.getApiOutContext().getOutputRefId(), transactionPaymentProcessorDto.getApiInContext().getInputRefId());
        assertEquals(AppConstants.ACQUIRER_DELETED_SUCCESSFULLY, commonResponse1.getApiOutContext().getMessage());
    }

    @Test
    void testDeleteAcquirerDetails() {

        TxnPaymentProcessorDto transactionPaymentProcessorDto = new TxnPaymentProcessorDto();
        transactionPaymentProcessorDto.setPpName("abc");
        transactionPaymentProcessorDto.setApiInContext(ApiInContext.builder().inputRefId("123").build());

        CommonResponse commonResponse = new CommonResponse();
        commonResponse.setApiOutContext(CommonRequestHandler.getApiOutContextData());

        when(transactionPaymentProcessorRepository
                .findByPpName(any())).thenReturn(Optional.empty());

        IPISOException thrown = assertThrows(IPISOException.class, () -> {
            transactionPaymentProcessorService.deleteAcquirerDetails(transactionPaymentProcessorDto);
        });

        assertEquals(AppErrorConstants.INVALID_PP_NAME, thrown.getCode());

    }

    void mockSecurity() {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(jwt);
        when(jwt.getClaims()).thenReturn(Map.of("sid", "12345678"));
    }

}
