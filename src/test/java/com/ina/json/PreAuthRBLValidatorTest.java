package com.ina.json;

import com.ina.json.validator.JSONValidator;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.enums.MessageTypeIndicator;
import com.ina.transaction.model.ExecuteTransactionRequest;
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
        "ina.rbl.preAuth.mandatory.fields=3, 4, 11, 12, 13, 22, 25, 37, 38, 41, 42, 57, 62"
})
class PreAuthRBLValidatorTest {

    @InjectMocks
    JSONValidator jsonValidator;

    @Value("#{'${ina.rbl.preAuth.mandatory.fields}'.split(',')}")
    private List<String> rblPreAuthFields;

    @Test
    void testValidateFieldsMandatory() throws NoSuchFieldException, IllegalAccessException {

        rblSaleFields("rblPreAuthFields", Arrays.asList("3", "4", "11", "12", "13", "22", "25", "37", "38", "41", "42", "57", "62"));

        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setMsgType(MessageTypeIndicator.PREAUTH.getCode());
        paymentRequestDto.setF037("000965970503");
        paymentRequestDto.setF038("556796");
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);

        jsonValidator.validate(executeTransactionRequest);
        assertNotNull(executeTransactionRequest);
    }

    private void rblSaleFields(String name, List<String> stringList ) throws NoSuchFieldException, IllegalAccessException {
        Field rblSaleFieldsField = JSONValidator.class.getDeclaredField(name);
        rblSaleFieldsField.setAccessible(true);
        rblSaleFieldsField.set(jsonValidator, stringList);
    }
}
