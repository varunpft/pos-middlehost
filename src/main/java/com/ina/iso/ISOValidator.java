package com.ina.iso;

import java.util.List;
import java.util.Optional;

import com.ina.constants.AppErrorConstants;
import com.ina.transaction.enums.MessageTypeIndicator;
import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.ina.common.exception.IPISOException;

@Component
public class ISOValidator {

    @Value("#{'${ina.hdfc.saleResponse.mandatory.fields}'.split(',')}")
    private List<String> isoSaleFields;

    @Value("${ina.iso.void.mandatory.fields:\\[\\]}")
    private List<String> isoVoidFields;

    @Value("${ina.iso.reversal.mandatory.fields:\\[\\]}")
    private List<String> isoReversalFields;

    @Value("${ina.iso.preauth.mandatory.fields:\\[\\]}")
    private List<String> isoPreAuthFields;

    @Value("${ina.iso.net.mandatory.fields:\\[\\]}")
    private List<String> isoNetworkFields;

    /**
     * This method validate iso response
     *
     * @param isoMsg isoMsg
     * @param isoMandatoryFields isoMandatoryFields
     */
    private void validateFieldsMandatory(ISOMsg isoMsg, List<String> isoMandatoryFields, String inputRefId) {
        if (!CollectionUtils.isEmpty(isoMandatoryFields)) {
            isoMandatoryFields.parallelStream().forEach(field -> {
                switch (field) {
                    case "4" -> Optional.ofNullable(isoMsg.getString(field))
                            .orElseThrow(() -> new IPISOException(inputRefId, AppErrorConstants.INVALID_AMOUNT));

                    case "11" -> Optional.ofNullable(isoMsg.getString(field))
                            .orElseThrow(() -> new IPISOException(inputRefId, AppErrorConstants.INVALID_STAN));

                    case "12" -> Optional.ofNullable(isoMsg.getString(field))
                            .orElseThrow(() -> new IPISOException(inputRefId, AppErrorConstants.INVALID_TIME_TRANSACTION));

                    case "24" -> Optional.ofNullable(isoMsg.getString(field))
                            .orElseThrow(() -> new IPISOException(inputRefId, AppErrorConstants.INVALID_NETWORK_INTERNATIONAL_ID));

                    case "37" -> Optional.ofNullable(isoMsg.getString(field))
                            .orElseThrow(() -> new IPISOException(inputRefId, AppErrorConstants.INVALID_RETRIEVAL_REFERENCE_NR));

                    case "41" -> Optional.ofNullable(isoMsg.getString(field))
                            .orElseThrow(() -> new IPISOException(inputRefId, AppErrorConstants.INVALID_TERMINAL_ID));

                    default -> throw new IPISOException(inputRefId, AppErrorConstants.INVALID_ATTRIBUTE);
                }
            });
        }
    }

    /**
     * @param isoMsg isoMsg
     * @throws ISOException isoException
     */
    public void validate(ISOMsg isoMsg, String inputRefId) throws IPISOException {
        try {
            validateFieldsMandatory(isoMsg, findRightFieldsOnMTI(isoMsg.getMTI()), inputRefId);
        } catch (ISOException e) {
            throw new IPISOException(inputRefId, AppErrorConstants.ERROR_INVALID_REQUEST + " " + e.getMessage());
        }
    }

    private List<String> findRightFieldsOnMTI(String mti) {
        switch (MessageTypeIndicator.value(mti)) {
            case NETWORK:
                return isoNetworkFields;
            case PREAUTH:
                return isoPreAuthFields;
            case SALE:
                return isoSaleFields;
            case REVERSAL:
                return isoReversalFields;
            case VOID:
                return isoVoidFields;
            default:
                throw new IllegalArgumentException("Unexpected value: " + mti);
        }
    }

}
