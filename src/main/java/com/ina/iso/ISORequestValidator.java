package com.ina.iso;

import com.ina.common.exception.IPISOException;
import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.enums.MessageTypeIndicator;
import com.ina.transaction.model.ExecuteTransactionRequest;

import com.ina.util.CommonValidatorUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.ina.constants.AppConstants.TWO;


@Component
@Slf4j
public class ISORequestValidator {

    @Value("#{'${ina.hdfc.sale.mandatory.fields}'.split(',')}")
    private List<String> isoSaleFields;

    @Value("#{'${ina.hdfc.void.mandatory.fields}'.split(',')}")
    private List<String> isoVoidFields;

    @Value("#{'${ina.hdfc.reversal.mandatory.fields}'.split(',')}")
    private List<String> isoReversalFields;

    @Value("#{'${ina.rbl.settlement.mandatory.fields}'.split(',')}")
    private List<String> rblSettlementFields;


    /**
     * @param executeTransactionRequest executeTransactionRequest
     * @param isoMandatoryFields        isoMandatoryFields
     */
    private void validateFieldsMandatory(ExecuteTransactionRequest executeTransactionRequest, List<String> isoMandatoryFields) {
        PaymentRequestDto paymentRequestDto = executeTransactionRequest.getPaymentRequestDto();
        if (!CollectionUtils.isEmpty(isoMandatoryFields)) {
            isoMandatoryFields.forEach(field -> {
                String fieldName = "f" + String.format("%03d", Integer.parseInt(field.trim()));
                try {
                    String value = (String) FieldUtils.readField(paymentRequestDto, fieldName, true);
                    switch (fieldName) {

                        case "f003" -> CommonValidatorUtil.validateF003(executeTransactionRequest, value);

                        case "f004" -> CommonValidatorUtil.validateF004(executeTransactionRequest, value);

                        case "f011" -> CommonValidatorUtil.validateF011(executeTransactionRequest, value);

                        case "f012" -> CommonValidatorUtil.validateF012(executeTransactionRequest, value);

                        case "f013" -> CommonValidatorUtil.validateF013(executeTransactionRequest, value);

                        case "f022" -> Optional.ofNullable(value)
                                .map(Objects::toString)
                                .filter(fieldValue -> fieldValue.matches("^\\d{3}$"))
                                .map(val -> {
                                    validatePOSEntryCode(paymentRequestDto,
                                            executeTransactionRequest.getApiInContext().getInputRefId());
                                    return val;
                                })
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId(),
                                        AppErrorConstants.INVALID_POS_ENTRY_CODE));

                        case "f024" ->
                            Optional.ofNullable(value)
                                    .map(Objects::toString)
                                .filter(fieldValue -> fieldValue.length() == 3)
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                        , AppErrorConstants.INVALID_NETWORK_INTERNATIONAL_ID));

                        case "f041" -> CommonValidatorUtil.validateF041(executeTransactionRequest, value);

                        case "f042" -> CommonValidatorUtil.validateF042(executeTransactionRequest, value);

                        default -> throw new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                , AppErrorConstants.INVALID_ATTRIBUTE);

                    }
                } catch (IllegalArgumentException | IllegalAccessException e) {
                    throw new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                            , AppErrorConstants.ERROR_INVALID_REQUEST);
                }
            });
        }
    }

    public void validate(ExecuteTransactionRequest executeTransactionRequest) throws IPISOException {
        validateFieldsMandatory(executeTransactionRequest, findRightFieldsOnMTI(executeTransactionRequest.getPaymentRequestDto().getMsgType()));
    }

    private List<String> findRightFieldsOnMTI(String mti) {
        switch (MessageTypeIndicator.value(mti)) {
            case SALE:
                return isoSaleFields;
            case REVERSAL:
                return isoReversalFields;
            case VOID:
                return isoVoidFields;
            case SETTLEMENT:
                return rblSettlementFields;
            default:
                throw new IllegalArgumentException("Unexpected value: " + mti);
        }
    }

    private void validatePOSEntryCode(PaymentRequestDto paymentRequestDto, String inputRefId) {
        String value = paymentRequestDto.getF022();
        if (AppConstants.ZERO_ONE.equals(value.substring(0, 2))) {
            Optional.ofNullable(paymentRequestDto.getF002())
                    .map(Objects::toString)
                    .filter(fieldValue -> fieldValue.matches("^\\d{12}$"))
                    .orElseThrow(() -> new IPISOException(inputRefId
                            , AppErrorConstants.INVALID_PRIMARY_ACCOUNT_NUMBER));
            Optional.ofNullable(paymentRequestDto.getF014())
                    .map(Objects::toString)
                    .filter(fieldValue -> fieldValue.matches("^\\d{4}$"))
                    .orElseThrow(() -> new IPISOException(inputRefId
                            , AppErrorConstants.INVALID_EXPIRATION_DATE));
        } else if (AppConstants.ZERO_TWO.equals(value.substring(0, 2))) {
            Optional.ofNullable(paymentRequestDto.getF035())
                    .map(Objects::toString)
                    .filter(fieldValue -> fieldValue.matches("^\\d{74}$"))
                    .orElseThrow(() -> new IPISOException(inputRefId
                            , AppErrorConstants.INVALID_TRACK));
        }

        if (TWO.equals(value.substring((value.length() - 1))) && paymentRequestDto.getF052() != null) {
            throw new IPISOException(inputRefId
                    , AppErrorConstants.INVALID_NO_PIN_ENTRY_CAPABILITY);
        }
    }

}