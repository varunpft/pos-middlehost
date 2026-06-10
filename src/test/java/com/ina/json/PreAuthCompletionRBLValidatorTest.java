package com.ina.json;

import com.ina.common.exception.IPISOException;
import com.ina.constants.AppErrorConstants;
import com.ina.json.validator.JSONValidator;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.enums.MessageTypeIndicator;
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
        "ina.rbl.preAuthCompletion.mandatory.fields=3, 4, 11, 12, 13, 22, 25, 37, 38, 41, 42, 57, 62"
})
class PreAuthCompletionRBLValidatorTest {

    @InjectMocks
    JSONValidator jsonValidator;

    @Value("#{'${ina.rbl.preAuthCompletion.mandatory.fields}'.split(',')}")
    private List<String> rblPreAuthCompletionFields;

    @Test
    void testValidateFieldsMandatory() throws NoSuchFieldException, IllegalAccessException {

        rblSaleFields("rblPreAuthCompletionFields", Arrays.asList("3", "4", "11", "12", "13", "22", "25", "37", "38", "41", "42", "57", "62"));

        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setMsgType(MessageTypeIndicator.PRE_AUTH_COMPLETION.getCode());
        paymentRequestDto.setF037("000965970503");
        paymentRequestDto.setF038("556796");
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);

        jsonValidator.validate(executeTransactionRequest);
        assertNotNull(executeTransactionRequest);
    }

    @Test
    void testInvalidRRN() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblPreAuthCompletionFields", Arrays.asList("3", "4", "11", "12", "13", "22", "25", "37", "38", "41", "42", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setMsgType(MessageTypeIndicator.PRE_AUTH_COMPLETION.getCode());
        paymentRequestDto.setF037(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_RETRIEVAL_REFERENCE_NR, thrown.getCode());
    }

    @Test
    void testInvalidAuthCode() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblPreAuthCompletionFields", Arrays.asList("3", "4", "11", "12", "13", "22", "25", "37", "38", "41", "42", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setMsgType(MessageTypeIndicator.PRE_AUTH_COMPLETION.getCode());
        paymentRequestDto.setF037("000965970503");
        paymentRequestDto.setF038(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_AUTHORIZATION_CODE, thrown.getCode());
    }

    private void rblSaleFields(String name, List<String> stringList ) throws NoSuchFieldException, IllegalAccessException {
        Field rblSaleFieldsField = JSONValidator.class.getDeclaredField(name);
        rblSaleFieldsField.setAccessible(true);
        rblSaleFieldsField.set(jsonValidator, stringList);
    }
}
