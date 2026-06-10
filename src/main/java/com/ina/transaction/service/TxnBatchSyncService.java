package com.ina.transaction.service;

import com.ina.common.exception.CommonValidationException;
import com.ina.common.exception.IPISOException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;
import com.ina.constants.AppErrorConstants;
import com.ina.json.validator.JSONValidator;
import com.ina.transaction.dto.PaymentResponseDto;
import com.ina.transaction.entity.TxnDeviceProfile;
import com.ina.transaction.enums.MessageTypeIndicator;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.ExecuteTransactionResponse;
import com.ina.transaction.model.PaymentResponse;
import com.ina.transaction.repository.TxnDeviceRepository;
import com.ina.transaction.utils.CommonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TxnBatchSyncService extends CommonValidator<ExecuteTransactionRequest> {

    TxnDeviceRepository txnDeviceRepository;

    JSONValidator jsonValidator;

    protected TxnBatchSyncService(InaPayMessages messages,
                                  TxnDeviceRepository txnDeviceRepository,
                                  JSONValidator jsonValidator) {
        super(messages);
        this.txnDeviceRepository = txnDeviceRepository;
        this.jsonValidator = jsonValidator;
    }

    public ExecuteTransactionResponse fetchBatchSyncNo(ExecuteTransactionRequest request) {
        log.info("validate batch sync request");
        evaluate(request);
        log.info("fetch device profile details for batch no");
        TxnDeviceProfile txnDeviceProfile = txnDeviceRepository.findByIdMidTidSerialId(
                request.getPaymentRequestDto().getF041(),
                request.getPaymentRequestDto().getF042(),
                request.getDeviceMetadata().getDeviceId()).orElseThrow(() ->
                new IPISOException(request.getApiInContext().getInputRefId(),
                        AppErrorConstants.ERROR_INVALID_REQUEST));

        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setCode(AppErrorConstants.SUCCESS_CODE);
        apiOutContext.setMessage(messages.get(AppErrorConstants.SUCCESS_CODE));
        apiOutContext.setTimeStamp(CommonUtils.getTimesAndZone());
        apiOutContext.setOutputRefId(request.getApiInContext().getInputRefId());
        ExecuteTransactionResponse executeTransactionResponse = new ExecuteTransactionResponse();
        PaymentResponseDto paymentResponseDto = new PaymentResponseDto();
        paymentResponseDto.setF057(String.format("%06d", txnDeviceProfile.getBatchNo() + 1));
        paymentResponseDto.setMsgType(MessageTypeIndicator.BATCH_SYNC_RESP.getCode());
        executeTransactionResponse.setPaymentResponseDto(paymentResponseDto);
        executeTransactionResponse.setApiOutContext(apiOutContext);

        return executeTransactionResponse;

    }

    @Override
    public void evaluate(ExecuteTransactionRequest executeTransactionRequest) throws CommonValidationException {
        jsonValidator.validate(executeTransactionRequest);
    }
}
