package com.ina.json;

import com.ina.common.exception.IPISOException;
import com.ina.constants.AppErrorConstants;
import com.ina.json.validator.JSONValidator;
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
        "ina.rbl.sale.mandatory.fields=3,4,11,12,13,22,25,35,41,42,47,57,62"
})
class SaleRefundReversalMandatoryRBLValidatorTest {

    @InjectMocks
    JSONValidator jsonValidator;

    @Value("#{'${ina.rbl.sale.mandatory.fields}'.split(',')}")
    private List<String> rblSaleFields;

    @Test
    void testValidateFieldsMandatory() throws NoSuchFieldException, IllegalAccessException {

        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "13", "22", "25", "35", "41", "42", "47", "57", "62"));

        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        executeTransactionRequest.setAcquirerId(28);

        jsonValidator.validate(executeTransactionRequest);
        assertNotNull(executeTransactionRequest);
    }

    @Test
    void testInvalidProcessingCode() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "13", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF003(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_PROCESSING_CODE, thrown.getCode());
    }

    @Test
    void testInvalidAmount() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "13", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF004(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_AMOUNT, thrown.getCode());
    }

    @Test
    void testInvalidStanNo() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "13", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF011(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_STAN, thrown.getCode());
    }

    @Test
    void testInvalidTimeTransaction() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "12", "13", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF012(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_TIME_TRANSACTION, thrown.getCode());
    }

    @Test
    void testInvalidDateTransaction() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "13", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF013(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_DATE_TRANSACTION, thrown.getCode());
    }

    @Test
    void testInvalidPosEntry() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF022(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_POS_ENTRY_CODE, thrown.getCode());
    }


    @Test
    void testInvalidPosCondition() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF025(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_POS_CONDITION_CODE, thrown.getCode());
    }

    @Test
    void testInvalidTrack2() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF035(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_TRACK, thrown.getCode());
    }

    @Test
    void testInvalidTerminal() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF041(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_TERMINAL_ID, thrown.getCode());
    }

    @Test
    void testInvalidMerchant() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF042(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_CARD_ACCEPTOR_ID, thrown.getCode());
    }

    @Test
    void testInvalidEncryptionCode() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF047(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_ENCRYPTION_ID, thrown.getCode());
    }

    @Test
    void testInvalidBatchNum() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF057(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_BATCH_NUMBER, thrown.getCode());
    }

    @Test
    void testInvalidInvoiceNumber() throws NoSuchFieldException, IllegalAccessException {
        rblSaleFields("rblSaleFields", Arrays.asList("3", "4", "11", "12", "22", "25", "35", "41", "42", "47", "57", "62"));
        ExecuteTransactionRequest executeTransactionRequest = createExecuteTransactionRequest();
        PaymentRequestDto paymentRequestDto = createPaymentRequest();
        paymentRequestDto.setF062(null);
        executeTransactionRequest.setPaymentRequestDto(paymentRequestDto);
        IPISOException thrown = Assertions.assertThrows(IPISOException.class, () -> {
            jsonValidator.validate(executeTransactionRequest);
        });

        Assertions.assertEquals(AppErrorConstants.INVALID_INVOICE_NUMBER, thrown.getCode());
    }

    private void rblSaleFields(String name, List<String> stringList ) throws NoSuchFieldException, IllegalAccessException {
        Field rblSaleFieldsField = JSONValidator.class.getDeclaredField(name);
        rblSaleFieldsField.setAccessible(true);
        rblSaleFieldsField.set(jsonValidator, stringList);
    }
}
