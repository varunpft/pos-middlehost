package com.ina.keys.service;


import com.ina.common.constants.AppErrorConstants;
import com.ina.common.crypto.model.keys.InjectBDKRequest;
import com.ina.common.crypto.model.keys.ServerKeysResponse;
import com.ina.common.crypto.service.BDKGenerationService;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.CommonResponse;
import com.ina.common.model.Request;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.ina.constants.AppErrorConstants.SERVER_KEYS_GENERATION_SUCCESS;
import static com.ina.constants.AppErrorConstants.SERVER_KEY_GENERATION_FAILED;
import static com.ina.constants.AppErrorConstants.ACQUIRER_KEY_INJECTION_SUCCESS;
import static com.ina.constants.AppErrorConstants.ACQUIRER_KEY_INJECTION_FAILED;
import static com.ina.constants.AppErrorConstants.SERVER_KEY_NOT_EXISTED;
import static com.ina.constants.AppErrorConstants.GET_SERVER_KEYS_SUCCESS;
import static com.ina.util.TXNUtil.getApiOutContext;
import static java.util.Objects.isNull;

@Service
@Slf4j
public class BDKKeysService extends CommonValidator<Request> {


    private final BDKGenerationService bdkGenerationService;

    protected BDKKeysService(InaPayMessages messages, BDKGenerationService bdkGenerationService) {
        super(messages);
        this.bdkGenerationService = bdkGenerationService;
    }

    @Override
    public void evaluate(Request request) throws CommonValidationException {
        // This method is intentionally left empty because it will be implemented in a subclass.
    }

    public CommonResponse generateServerKey(Request request) {
        CommonResponse response = new CommonResponse();
        ApiOutContext apiOutContext;
        String inputRefId = request.getApiInContext().getInputRefId();
        try {
            bdkGenerationService.generateBDKKey("TXN", inputRefId);
            apiOutContext = getApiOutContext(inputRefId, SERVER_KEYS_GENERATION_SUCCESS, messages, messages.get(AppErrorConstants.SUCCESS_CODE));

        } catch (CommonValidationException exception) {
            throw exception;
        } catch (Exception exception) {
            apiOutContext = getApiOutContext(inputRefId, SERVER_KEY_GENERATION_FAILED, messages, messages.get(AppErrorConstants.FAILED_CODE));
        }
        response.setApiOutContext(apiOutContext);
        return response;
    }

    public CommonResponse injectAcquirerKey(InjectBDKRequest request) {
        CommonResponse response = new CommonResponse();
        ApiOutContext apiOutContext;
        String inputRefId = request.getApiInContext().getInputRefId();
        try {
            bdkGenerationService.injectAcquirerBDK(request, inputRefId);
            apiOutContext = getApiOutContext(inputRefId,
                    ACQUIRER_KEY_INJECTION_SUCCESS, messages, messages.get(AppErrorConstants.SUCCESS_CODE));
        } catch (CommonValidationException exception) {
            throw exception;
        } catch (Exception exception) {
            apiOutContext = getApiOutContext(inputRefId, ACQUIRER_KEY_INJECTION_FAILED, messages, messages.get(AppErrorConstants.FAILED_CODE));
        }
        response.setApiOutContext(apiOutContext);
        return response;
    }

    public ServerKeysResponse fetchServerKeys(Request request) {
        ServerKeysResponse keysResponse = new ServerKeysResponse();
        ApiOutContext apiOutContext;
        String inputRefId = request.getApiInContext().getInputRefId();

        try {
            ServerKeysResponse response = bdkGenerationService.getBDKKeys(inputRefId);
            if (isNull(response)) {
                apiOutContext = getApiOutContext(inputRefId,
                        SERVER_KEY_NOT_EXISTED, messages, messages.get(AppErrorConstants.FAILED_CODE));
            } else {
                apiOutContext = getApiOutContext(inputRefId,
                        GET_SERVER_KEYS_SUCCESS, messages, messages.get(AppErrorConstants.SUCCESS_CODE));
                keysResponse.setServerKeys(response.getServerKeys());
            }
        } catch (CommonValidationException exception) {
            throw exception;
        } catch (Exception exception) {
            apiOutContext = getApiOutContext(inputRefId, SERVER_KEY_GENERATION_FAILED, messages, messages.get(AppErrorConstants.FAILED_CODE));
        }
        keysResponse.setApiOutContext(apiOutContext);
        return keysResponse;
    }
}

