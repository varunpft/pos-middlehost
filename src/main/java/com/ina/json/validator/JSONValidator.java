package com.ina.json.validator;

import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.common.exception.IPISOException;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.enums.MessageTypeIndicator;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.util.CommonValidatorUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.ina.constants.AppConstants.*;

@Slf4j
@Component
public class JSONValidator {

    @Value("#{'${ina.rbl.sale.mandatory.fields}'.split(',')}")
    private List<String> rblSaleFields;

    @Value("#{'${ina.rbl.void.mandatory.fields}'.split(',')}")
    private List<String> rblVoidFields;

    @Value("#{'${ina.rbl.reversal.mandatory.fields}'.split(',')}")
    private List<String> rblReversalFields;

    @Value("#{'${ina.rbl.preAuth.mandatory.fields}'.split(',')}")
    private List<String> rblPreAuthFields;

    @Value("#{'${ina.rbl.preAuthCompletion.mandatory.fields}'.split(',')}")
    private List<String> rblPreAuthCompletionFields;

    @Value("#{'${ina.rbl.settlement.mandatory.fields}'.split(',')}")
    private List<String> rblSettlementFields;

    @Value("#{'${ina.rbl.batchSync.mandatory.fields}'.split(',')}")
    private List<String> batchSyncFields;

    /**
     * it will validate mandatory and condition based fields for every request based on msgType
     *
     * @param executeTransactionRequest executeTransactionRequest
     * @param isoMandatoryFields        isoMandatoryFields
     */
    private void validateFieldsMandatory(ExecuteTransactionRequest executeTransactionRequest, List<String> isoMandatoryFields) {
        PaymentRequestDto paymentRequestDto = executeTransactionRequest.getPaymentRequestDto();
        if (TIMEOUT_RESPONSE_CODE.equals(paymentRequestDto.getF039())) {
            isoMandatoryFields.remove("57");
        }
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
                                    validatePinAndPinBlock(paymentRequestDto,
                                            executeTransactionRequest.getApiInContext().getInputRefId());
                                    validateEmvData(val, paymentRequestDto,
                                            executeTransactionRequest.getApiInContext().getInputRefId());
                                    return val;
                                })
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId(),
                                        AppErrorConstants.INVALID_POS_ENTRY_CODE));

                        case "f025" -> Optional.ofNullable(value)
                                .map(Objects::toString)
                                .filter(fieldValue -> fieldValue.matches("^\\d{2}$"))
                                .map(val -> {
                                    validatePOSConditionCode(executeTransactionRequest.getApiInContext().getInputRefId(),
                                            paymentRequestDto.getF003(), paymentRequestDto.getF025(), paymentRequestDto.getMsgType());
                                    return val;
                                })
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                        , AppErrorConstants.INVALID_POS_CONDITION_CODE));

                        case "f035" -> Optional.ofNullable(value)
                                .map(Object::toString)
                                .filter(fieldValue -> fieldValue.matches("^[a-zA-Z0-9\\W]{1,128}$"))
                                .map(val -> {
                                    validateTrack2KSN(executeTransactionRequest.getApiInContext().getInputRefId(),
                                            paymentRequestDto.getF036(), paymentRequestDto.getMsgType());
                                    return val;
                                })
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                        , AppErrorConstants.INVALID_TRACK));

                        case "f037" -> Optional.ofNullable(value)
                                .map(Objects::toString)
                                .filter(fieldValue -> fieldValue.matches("^[a-zA-Z0-9\\s_-]{12}$"))
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                        , AppErrorConstants.INVALID_RETRIEVAL_REFERENCE_NR));

                        case "f038" -> Optional.ofNullable(value)
                                .map(Objects::toString)
                                .filter(fieldValue -> fieldValue.matches("^[a-zA-Z0-9\\W]{6}$"))
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                        , AppErrorConstants.INVALID_AUTHORIZATION_CODE));

                        case "f039" -> Optional.ofNullable(value)
                                .map(Object::toString)
                                .filter(fieldValue -> fieldValue.matches("^[a-zA-Z0-9]{2}$"))
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                        , AppErrorConstants.INVALID_RESPONSE_CODE));

                        case "f041" -> CommonValidatorUtil.validateF041(executeTransactionRequest, value);

                        case "f042" -> CommonValidatorUtil.validateF042(executeTransactionRequest, value);

                        case "f047" -> Optional.ofNullable(value)
                                .map(Objects::toString)
                                .filter(fieldValue -> fieldValue.matches("^\\d{2}$"))
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                        , AppErrorConstants.INVALID_ENCRYPTION_ID));

                        case "f057" -> Optional.ofNullable(value)
                                .map(Objects::toString)
                                .filter(fieldValue -> fieldValue.matches(AppConstants.REGEX_EXPRESSION_N6_BYTE))
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                        , AppErrorConstants.INVALID_BATCH_NUMBER));

                        case "f062" -> Optional.ofNullable(value)
                                .map(Objects::toString)
                                .filter(fieldValue -> fieldValue.matches("^[a-zA-Z0-9\\W]{1,30}$"))
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                        , AppErrorConstants.INVALID_INVOICE_NUMBER));

                        case "f063" -> Optional.ofNullable(value)
                                .map(Objects::toString)
                                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                        , AppErrorConstants.INVALID_PRIVATE_FIELD_63));

                        default -> throw new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                                , AppErrorConstants.INVALID_ATTRIBUTE);

                    }
                } catch (IllegalAccessException e) {
                    throw new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                            , AppErrorConstants.ERROR_INVALID_REQUEST);
                }
            });
        }
    }

    /**
     * validate the transaction request
     *
     * @param executeTransactionRequest executeTransactionRequest
     */
    public void validate(ExecuteTransactionRequest executeTransactionRequest) {
        log.info("validating request {}", executeTransactionRequest);
        validateFieldsMandatory(executeTransactionRequest, findRightFieldsOnMTI(executeTransactionRequest.getPaymentRequestDto().getMsgType()));
        log.info("validation done transaction processing {}", executeTransactionRequest);
    }

    /**
     * based on msgType it will return the mandatory fields
     *
     * @param mti msgType 0220 or 0100
     * @return list of String mandatory fields
     */
    private List<String> findRightFieldsOnMTI(String mti) {
        switch (MessageTypeIndicator.value(mti)) {
            case PRE_AUTH_COMPLETION:
                return rblPreAuthCompletionFields;
            case PREAUTH:
                return rblPreAuthFields;
            case SALE:
                return rblSaleFields;
            case VOID_SALE:
                return rblVoidFields;
            case SETTLEMENT:
                return rblSettlementFields;
            case BATCH_SYNC:
                return batchSyncFields;
            default:
                throw new IllegalArgumentException("Unexpected value: " + mti);
        }
    }

    /**
     * It will validate EMV data
     *
     * @param value             value
     * @param paymentRequestDto paymentRequestDto
     * @param inputRefId        inputRefId
     */
    private void validateEmvData(String value, PaymentRequestDto paymentRequestDto, String inputRefId) {
        if ((List.of(MessageTypeIndicator.SALE.getCode(), MessageTypeIndicator.PREAUTH.getCode()).contains(paymentRequestDto.getMsgType())
                && List.of(ZERO_FIVE, ZERO_SEVEN).contains(value.substring(0, 2)))
                && paymentRequestDto.getF055() == null) {
            throw new IPISOException(inputRefId, AppErrorConstants.MANDATORY_EMV_DATA);
        }

    }

    /**
     * validate pin and pin block
     *
     * @param paymentRequestDto paymentRequest
     * @param inputRefId        inputRefId
     */
    private void validatePinAndPinBlock(PaymentRequestDto paymentRequestDto, String inputRefId) {
        if (isSaleOrPreAuth(paymentRequestDto) && AppConstants.SALE_PROCESSING_CODE.equals(paymentRequestDto.getF003())) {
            String value = paymentRequestDto.getF022();

            if (isPinRequired(value)) {
                validatePinKsn(paymentRequestDto, inputRefId);
            }

            if (isPinEntryNotSupported(value) && paymentRequestDto.getF052() != null) {
                throw new IPISOException(inputRefId, AppErrorConstants.TERMINAL_PIN_ENTRY_NOT_SUPPORTED);
            }
        }
    }

    /**
     * it checks whether msgType is sale or preAuth
     *
     * @param paymentRequestDto paymentRequestDto
     * @return boolean
     */
    private boolean isSaleOrPreAuth(PaymentRequestDto paymentRequestDto) {
        return List.of(MessageTypeIndicator.SALE.getCode(), MessageTypeIndicator.PREAUTH.getCode())
                .contains(paymentRequestDto.getMsgType());
    }

    private boolean isPinRequired(String value) {
        return ONE.equals(value.substring(value.length() - 1));
    }

    private boolean isPinEntryNotSupported(String value) {
        return List.of(ZERO, TWO).contains(value.substring(value.length() - 1));
    }

    private void validatePinKsn(PaymentRequestDto paymentRequestDto, String inputRefId) {
        if (paymentRequestDto.getF052() != null && paymentRequestDto.getF053() == null) {
            throw new IPISOException(inputRefId, AppErrorConstants.MANDATORY_PIN_KSN);
        }
        if (StringUtils.isNotBlank(paymentRequestDto.getF053()) && !paymentRequestDto.getF053().matches("^[a-zA-Z0-9\\W]+$")) {
            throw new IPISOException(inputRefId, AppErrorConstants.INVALID_LENGTH_PIN_KSN);
        }
    }

    private void validateTrack2KSN(String inputRefId, String track2KSN, String msgType) {

        if (List.of(MessageTypeIndicator.SALE.getCode(), MessageTypeIndicator.PREAUTH.getCode()).contains(msgType) && track2KSN == null) {
            throw new IPISOException(inputRefId, AppErrorConstants.MANDATORY_TRACK2_KSN);
        }
        if(!track2KSN.matches("^[a-zA-Z0-9\\W]+$")) {
            throw new IPISOException(inputRefId, AppErrorConstants.INVALID_TRACK2_KSN_LENGTH);
        }
    }

    private void validatePOSConditionCode(String inputRefId, String processingCode, String posConditionCode, String msgType) {
        if ((MessageTypeIndicator.SALE.getCode().equals(msgType) && NORMAL_PRESENTMENT.equals(posConditionCode))
                && !SALE_PROCESSING_CODE.equals(processingCode)) {
            throw new IPISOException(inputRefId, AppErrorConstants.INVALID_POS_CONDITION_CODE);
        }

        if ((MessageTypeIndicator.REFUND.getCode().equals(msgType) && FOR_REFUND.equals(posConditionCode))
                && !REFUND_PROCESSING_CODE.equals(processingCode)) {
            throw new IPISOException(inputRefId, AppErrorConstants.INVALID_POS_CONDITION_CODE);
        }

        if ((MessageTypeIndicator.PREAUTH.getCode().equals(msgType) && PRE_AUTH.equals(posConditionCode))
                && !SALE_PROCESSING_CODE.equals(processingCode)) {
            throw new IPISOException(inputRefId, AppErrorConstants.INVALID_POS_CONDITION_CODE);
        }

        if ((MessageTypeIndicator.PRE_AUTH_COMPLETION.getCode().equals(msgType) && PRE_AUTH.equals(posConditionCode))
                && !SALE_PROCESSING_CODE.equals(processingCode)) {
            throw new IPISOException(inputRefId, AppErrorConstants.INVALID_POS_CONDITION_CODE);
        }
    }

}
