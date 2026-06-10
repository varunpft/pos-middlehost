package com.ina.transaction.service;

import com.ina.common.exception.CommonValidationException;
import com.ina.common.exception.IPISOException;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.dto.keys.DataAndPinTranslationRequest;
import com.ina.transaction.dto.keys.DataAndPinTranslationResponse;
import com.ina.transaction.entity.*;
import com.ina.transaction.enums.DeviceStatus;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.repository.*;
import com.ina.transaction.utils.CommonUtils;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
public class CommonRepositoryService {

    TransactionDeviceActivityRepository transactionDeviceActivityRepository;

    TransactionPaymentProcessorRepository transactionPaymentProcessorRepository;

    TransactionPaymentProcessorWithMidAndTidRepository transactionPaymentProcessorWithMidAndTidRepository;

    TxnDeviceRepository txnDeviceRepository;

    TransactionRepository transactionRepository;

    DataAndPinTranslationService dataAndPinTranslationService;

    @Autowired
    public CommonRepositoryService(TransactionDeviceActivityRepository transactionDeviceActivityRepository,
                                   TransactionPaymentProcessorRepository transactionPaymentProcessorRepository,
                                   TransactionPaymentProcessorWithMidAndTidRepository transactionPaymentProcessorWithMidAndTidRepository,
                                   TxnDeviceRepository txnDeviceRepository,
                                   TransactionRepository transactionRepository,
                                   DataAndPinTranslationService dataAndPinTranslationService) {
        this.transactionDeviceActivityRepository = transactionDeviceActivityRepository;
        this.transactionPaymentProcessorRepository = transactionPaymentProcessorRepository;
        this.transactionPaymentProcessorWithMidAndTidRepository = transactionPaymentProcessorWithMidAndTidRepository;
        this.txnDeviceRepository = txnDeviceRepository;
        this.transactionRepository = transactionRepository;
        this.dataAndPinTranslationService = dataAndPinTranslationService;
    }

    /**
     * save transaction device activity details
     *
     * @param request     executeTransactionRequest
     * @param requestType sale or void or refund
     * @return TransactionDeviceActivity
     */
    public TransactionDeviceActivity saveTransactionDeviceActivityDetails(ExecuteTransactionRequest request, String requestType) {
        TransactionDeviceActivity transactionDeviceActivity = CommonUtils.createTransactionDeviceActivity(request, requestType);
        log.info("save device activity details before transaction{} {}", transactionDeviceActivity , requestType);
        return transactionDeviceActivityRepository.save(transactionDeviceActivity);
    }

    /**
     * update transaction device activity details
     *
     * @param deviceId deviceId
     * @param responseCode           responseCode
     */
    public void updateTransactionDeviceActivityDetails(String deviceId, String responseCode, LocalDateTime respDateTime) {
        transactionDeviceActivityRepository.updateResponseCodeInTransactionDevice(deviceId, responseCode, respDateTime);
    }

    /**
     * fetch transaction payment processor details from DB
     *
     * @param acquirerId acquirerID
     * @param inputRefId inputRefId
     * @return TransactionPaymentProcessor
     */
    public TransactionPaymentProcessor fetchTransactionPaymentProcessor(int acquirerId, String inputRefId) {
        log.info("acr");
        return transactionPaymentProcessorRepository
                .findByPpId(acquirerId).orElseThrow(() -> new IPISOException(inputRefId, AppErrorConstants.INVALID_ACQUIRER_ID));
    }

    /**
     * fetch Transaction payment processor mid tid details
     *
     * @param id id
     * @return TransactionPaymentProcessorWithMidAndTid
     */
    public TransactionPaymentProcessorWithMidAndTid fetchTransactionPaymentProcessorWithMidAndTid(UUID id) {
        return transactionPaymentProcessorWithMidAndTidRepository
                .findByIdId(id).orElse(null);
    }

    public void checkTerminalIsActiveOrInActive(String deviceId, String tid, String mid, String inputRefId, String batchNo) {
        log.info("check terminal details exists or not");
        TxnDeviceProfile txnDeviceProfile = txnDeviceRepository.findByIdMidTidSerialId(tid, mid, deviceId).orElse(null);

        if (txnDeviceProfile != null && txnDeviceProfile.getStatus().equals(DeviceStatus.D.name())) {
            throw new IPISOException(inputRefId,
                    AppErrorConstants.INVALID_TERMINAL_DETAILS_DELETED);
        }

        if (txnDeviceProfile != null && !txnDeviceProfile.getStatus().equals(DeviceStatus.A.name())) {
            throw new IPISOException(inputRefId,
                    AppErrorConstants.INVALID_TERMINAL_ACTIVITY);
        }

        if (txnDeviceProfile == null) {
            throw new IPISOException(inputRefId,
                    AppErrorConstants.INVALID_TERMINAL_DETAILS_NOT_FOUND);
        }

        if(!Objects.equals(String.format("%06d", txnDeviceProfile.getBatchNo() + 1), batchNo)) {
            throw new IPISOException(inputRefId,
                    AppErrorConstants.INVALID_BATCH_NO_SHOULD_BE_SYNC);
        }

    }

    public TxnDeviceProfile fetchDeviceProfileDetails(String serialId) {
        return txnDeviceRepository.findByIdSerialId(serialId).orElse(null);
    }

    public void saveTransaction(TransactionData transactionData, String inputRefId) {
        try {
            transactionRepository.save(transactionData);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation: {}", e.getMessage());
            throw new CommonValidationException(inputRefId, AppErrorConstants.ERROR_INVALID_REQUEST + " " + e.getMessage());
        } catch (ConstraintViolationException e) {
            log.error("Constraint violation: {}", e.getMessage());
            throw new CommonValidationException(inputRefId, AppErrorConstants.ERROR_INVALID_REQUEST + " " + e.getMessage());
        } catch (Exception e) {
            log.error("An unexpected error occurred: {}", e.getMessage());
            throw new CommonValidationException(inputRefId, AppErrorConstants.ERROR_INVALID_REQUEST + " " + e.getMessage());

        }
    }

    public void dataAndPinTranslation(ExecuteTransactionRequest request) {

        DataAndPinTranslationRequest dataAndPinTranslationRequest = getDataAndPinTranslationRequest(request);

        DataAndPinTranslationResponse dataAndPinTranslationResponse = dataAndPinTranslationService.dataTranslation(
                dataAndPinTranslationRequest, request.getApiInContext().getInputRefId());
        if (Objects.nonNull(request.getPaymentRequestDto().getF035())) {
            request.getPaymentRequestDto().setF035(dataAndPinTranslationResponse.getEncryptedTrack2Data());
            request.getPaymentRequestDto().setF036(dataAndPinTranslationResponse.getKsnCounter());
        }

        if (Objects.nonNull(request.getPaymentRequestDto().getF052())) {
            request.getPaymentRequestDto().setF052(dataAndPinTranslationResponse.getTranslatedPinData());
            request.getPaymentRequestDto().setF053(dataAndPinTranslationResponse.getKsnCounter());
        }
    }

    private static DataAndPinTranslationRequest getDataAndPinTranslationRequest(ExecuteTransactionRequest request) {
        DataAndPinTranslationRequest dataAndPinTranslationRequest = new DataAndPinTranslationRequest();
        if (StringUtils.isNotBlank(request.getPaymentRequestDto().getF035())) {
            dataAndPinTranslationRequest.setTrack2Data(request.getPaymentRequestDto().getF035());
            dataAndPinTranslationRequest.setTrack2Ksn(request.getPaymentRequestDto().getF036());
        }
        if(StringUtils.isNotBlank(request.getPaymentRequestDto().getF052())) {
            dataAndPinTranslationRequest.setPinBlock(request.getPaymentRequestDto().getF052());
            dataAndPinTranslationRequest.setPinKsn(request.getPaymentRequestDto().getF053());
        }
        dataAndPinTranslationRequest.setAcquireId(String.valueOf(request.getAcquirerId()));
        dataAndPinTranslationRequest.setDeviceId(request.getDeviceMetadata().getDeviceId());
        dataAndPinTranslationRequest.setTid(request.getPaymentRequestDto().getF041());
        dataAndPinTranslationRequest.setMid(request.getPaymentRequestDto().getF042());
        return dataAndPinTranslationRequest;
    }

}
