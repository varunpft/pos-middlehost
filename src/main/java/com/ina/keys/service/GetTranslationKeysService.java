package com.ina.keys.service;

import com.ina.common.constants.AppErrorConstants;
import com.ina.common.crypto.model.keys.TranslationKeysResponse;
import com.ina.common.crypto.service.TranslationKeyGenerationService;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;
import com.ina.keys.model.GetTranslationKeysRequest;
import com.ina.keys.model.GetTranslationKeysResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.ina.common.constants.AppErrorConstants.TRANSLATION_KEY_CREATION_FAILED;
import static com.ina.util.TXNUtil.getApiOutContext;

@Service
@Slf4j
public class GetTranslationKeysService extends CommonValidator<GetTranslationKeysRequest> {

    private final TranslationKeyGenerationService translationKeyGenerationService;

    protected GetTranslationKeysService(InaPayMessages messages,
                                        TranslationKeyGenerationService translationKeyGenerationService) {
        super(messages);
        this.translationKeyGenerationService = translationKeyGenerationService;
    }

    public GetTranslationKeysResponse getTranslationKeys(GetTranslationKeysRequest request) throws Exception {
        log.info("Started invoking pulling all translation keys info :");
        evaluate(request);

        GetTranslationKeysResponse response = new GetTranslationKeysResponse();
        ApiOutContext apiOutContext;

        log.info("Inside getInitialRandomBytes method");

        String inputRefId = request.getApiInContext().getInputRefId();
        String deviceId = request.getDeviceMetadata().getDeviceId();

        try {

            TranslationKeysResponse translationKeysResponse = translationKeyGenerationService
                    .getIPEKData(request.getKeysMetaData(), deviceId, inputRefId);

            if(translationKeysResponse.getApiOutContext().getStatus().equalsIgnoreCase(messages.get(AppErrorConstants.SUCCESS_CODE))){
                response.setTranslationKeys(translationKeysResponse.getTranslationKeys());
                apiOutContext = translationKeysResponse.getApiOutContext();
            } else{
                apiOutContext = getApiOutContext(inputRefId, TRANSLATION_KEY_CREATION_FAILED, messages, messages.get(AppErrorConstants.FAILED_CODE));
            }
        } catch (CommonValidationException ce) {
            apiOutContext = getApiOutContext(inputRefId,ce.getCode(),messages, messages.get(AppErrorConstants.FAILED_CODE));
        }
        response.setApiOutContext(apiOutContext);

        log.info("Triggering event");
        return response;
    }

    @Override
    public void evaluate(GetTranslationKeysRequest request) throws CommonValidationException {
        //no validation for this logic
    }
}
