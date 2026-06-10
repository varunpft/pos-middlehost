package com.ina.keys.service;

import com.ina.common.constants.AppErrorConstants;
import com.ina.common.crypto.model.keys.TransportKeyResponse;
import com.ina.common.crypto.service.TransportKeyGenerationService;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;
import com.ina.keys.model.GetTransportKeysRequest;
import com.ina.keys.model.GetTransportKeysResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.ina.common.constants.AppErrorConstants.TRANSPORT_KEY_CREATION_FAILED;
import static com.ina.util.TXNUtil.getApiOutContext;

@Service
@Slf4j
public class GetTransportKeysService extends CommonValidator<GetTransportKeysRequest> {

    private final TransportKeyGenerationService transportKeyGenerationService;

    protected GetTransportKeysService(InaPayMessages messages,
                                      TransportKeyGenerationService transportKeyGenerationService) {
        super(messages);
        this.transportKeyGenerationService = transportKeyGenerationService;
    }

    public GetTransportKeysResponse getTransportKeys(GetTransportKeysRequest request) throws Exception {
        log.info("Inside getTransportKeys method");

        evaluate(request);

        GetTransportKeysResponse response = new GetTransportKeysResponse();
        ApiOutContext apiOutContext = new ApiOutContext();

        log.info("Inside getTransportKeys method");

        String inputRefId = request.getApiInContext().getInputRefId();
        String deviceId = request.getDeviceMetadata().getDeviceId();

        try {

            TransportKeyResponse transportKeyResponse = transportKeyGenerationService
                    .getTransportKey(request.getEphemeralKey(), inputRefId, deviceId);

            if(transportKeyResponse.getApiOutContext().getStatus().equalsIgnoreCase(messages.get(AppErrorConstants.SUCCESS_CODE))){
                response.setHostEphemeralPublicKey(transportKeyResponse.getTransportKeyInfo().getRecp_eph_pk());
                response.setTransportKCV(transportKeyResponse.getTransportKeyInfo().getKcv());
                apiOutContext = transportKeyResponse.getApiOutContext();
            } else{
                apiOutContext = getApiOutContext(inputRefId, TRANSPORT_KEY_CREATION_FAILED, messages, messages.get(AppErrorConstants.FAILED_CODE));
                apiOutContext.setStatus(messages.get(AppErrorConstants.FAILED_CODE));
            }
        } catch (CommonValidationException ce) {
            apiOutContext = getApiOutContext(inputRefId, ce.getCode(), messages, messages.get(AppErrorConstants.FAILED_CODE));
        }
        response.setApiOutContext(apiOutContext);

        log.info("Triggering event");
        return response;
    }

    @Override
    public void evaluate(GetTransportKeysRequest getTransportKeysRequest) throws CommonValidationException {
        // This method is intentionally left empty because it will be implemented in a subclass.
    }


}
