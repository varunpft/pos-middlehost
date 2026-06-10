package com.ina.util;

import com.ina.common.exception.IPISOException;
import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.model.ExecuteTransactionRequest;

import java.util.Objects;
import java.util.Optional;

public class CommonValidatorUtil {

    private CommonValidatorUtil() {
    }

    public static void validateF042(ExecuteTransactionRequest executeTransactionRequest, String value) {
        Optional.ofNullable(value)
                .map(Objects::toString)
                .filter(fieldValue -> fieldValue.matches("^[a-zA-Z0-9\\W]{15}$"))
                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_CARD_ACCEPTOR_ID));
    }

    public static void validateF041(ExecuteTransactionRequest executeTransactionRequest, String value) {
        Optional.ofNullable(value)
                .map(Objects::toString)
                .filter(fieldValue -> fieldValue.matches("^[a-zA-Z0-9\\W]{8}$"))
                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_TERMINAL_ID));
    }

    public static void validateF013(ExecuteTransactionRequest executeTransactionRequest, String value) {
        Optional.ofNullable(value)
                .map(Objects::toString)
                .filter(fieldValue -> fieldValue.length() == 4 && fieldValue.matches("^(0\\d|1[0-2])([0-2]\\d|3[01])$"))
                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_DATE_TRANSACTION));
    }

    public static void validateF012(ExecuteTransactionRequest executeTransactionRequest, String value) {
        Optional.ofNullable(value)
                .map(Objects::toString)
                .filter(fieldValue -> fieldValue.length() == 6 && fieldValue.matches("^([01]?\\d|2[0-3])\\d{2}\\d{2}$"))
                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_TIME_TRANSACTION));
    }

    public static void validateF011(ExecuteTransactionRequest executeTransactionRequest, String value) {
        Optional.ofNullable(value)
                .map(Objects::toString)
                .filter(fieldValue -> fieldValue.matches(AppConstants.REGEX_EXPRESSION_N6_BYTE))
                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_STAN));
    }

    public static void validateF004(ExecuteTransactionRequest executeTransactionRequest, String value) {
        Optional.ofNullable(value)
                .map(Objects::toString)
                .filter(fieldValue -> fieldValue.matches("^\\d{12}$"))
                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_AMOUNT));
    }

    public static void validateF003(ExecuteTransactionRequest executeTransactionRequest, String value) {
        Optional.ofNullable(value)
                .map(Objects::toString)
                .filter(fieldValue -> fieldValue.matches(AppConstants.REGEX_EXPRESSION_N6_BYTE))
                .orElseThrow(() -> new IPISOException(executeTransactionRequest.getApiInContext().getInputRefId()
                        , AppErrorConstants.INVALID_PROCESSING_CODE));
    }
}
