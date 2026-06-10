package com.ina.iso;

import com.ina.common.exception.IPISOException;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.model.ExecuteTransactionRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static com.ina.CommonRequestHandler.createExecuteTransactionRequest;
import static com.ina.CommonRequestHandler.createPaymentRequest;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
@TestPropertySource(properties = {
        "ina.hdfc.sale.mandatory.fields=3, 4, 11, 12, 13, 22, 24, 41, 42"
})
class ISORequestValidatorTest {

    @InjectMocks
    ISORequestValidator isoRequestValidator;

    @Value("#{'${ina.hdfc.sale.mandatory.fields}'.split(',')}")
    private List<String> isoSaleFields;

    @Test
    void testValidateFieldsMandatory() throws NoSuchFieldException, IllegalAccessException {

        rblSaleFields("isoSaleFields", Arrays.asList("3", "4", "11", "12", "13", "22", "24", "41", "42"));

        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF024("029");
        paymentRequestDto.setF002("098765432341");
        paymentRequestDto.setF014("2312");
        paymentRequestDto.setF022("011");
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);

        isoRequestValidator.validate(executeTransactionRequest);
        assertNotNull(executeTransactionRequest.getPaymentRequestDto());
    }

    @Test
    void testValidateFieldsPINEntry() throws NoSuchFieldException, IllegalAccessException {

        rblSaleFields("isoSaleFields", Arrays.asList("3", "4", "11", "12", "13", "22", "24", "41", "42"));

        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF024("029");
        paymentRequestDto.setF002("098765432341");
        paymentRequestDto.setF014("2312");
        paymentRequestDto.setF022("012");
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);

        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            isoRequestValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_NO_PIN_ENTRY_CAPABILITY, thrown.getCode());
    }

    @Test
    void testInvalidPrimaryAccountNumber() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("isoSaleFields", Arrays.asList("3", "4", "11", "12", "13", "22", "24", "41", "42"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF024(null);
        paymentRequestDto.setF022("011");
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            isoRequestValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_PRIMARY_ACCOUNT_NUMBER, thrown.getCode());
    }

    @Test
    void testInvalidTrack2() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("isoSaleFields", Arrays.asList("3", "4", "11", "12", "13", "22", "24", "41", "42"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF024(null);
        paymentRequestDto.setF022("021");
        paymentRequestDto.setF035(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            isoRequestValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_TRACK, thrown.getCode());
    }

    @Test
    void testInvalidExpiryDate() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("isoSaleFields", Arrays.asList("3", "4", "11", "12", "13", "22", "24", "41", "42"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF024(null);
        paymentRequestDto.setF022("011");
        paymentRequestDto.setF002("098765432341");
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            isoRequestValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_EXPIRATION_DATE, thrown.getCode());
    }

    @Test
    void testInvalidNetworkInternationalFields() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("isoSaleFields", Arrays.asList("3", "4", "11", "12", "13", "22", "24", "41", "42"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF024(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            isoRequestValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_NETWORK_INTERNATIONAL_ID, thrown.getCode());
    }

    @Test
    void testInvalidNoMsgType() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("isoSaleFields", Arrays.asList("3", "4", "110"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF024(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            isoRequestValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.ERROR_INVALID_REQUEST, thrown.getCode());
    }

    private void rblSaleFields(String name, List<String> stringList ) throws NoSuchFieldException, IllegalAccessException {
        Field rblSaleFieldsField = ISORequestValidator.class.getDeclaredField(name);
        rblSaleFieldsField.setAccessible(true);
        rblSaleFieldsField.set(isoRequestValidator, stringList);
    }

}
