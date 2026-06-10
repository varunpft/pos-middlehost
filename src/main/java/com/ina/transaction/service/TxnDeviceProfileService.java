package com.ina.transaction.service;


import com.ina.common.exception.CommonValidationException;
import com.ina.common.exception.IPISOException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;
import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.dto.TxnDeviceProfileDto;
import com.ina.transaction.entity.AuditDetails;
import com.ina.transaction.entity.TxnDeviceProfile;
import com.ina.transaction.model.TxnDeviceProfileResponse;
import com.ina.transaction.model.audit.Changeset;
import com.ina.transaction.model.audit.EventSubType;
import com.ina.transaction.model.audit.EventType;
import com.ina.transaction.repository.AuditDetailsRepository;
import com.ina.transaction.repository.TxnDeviceRepository;
import com.ina.transaction.utils.CommonUtils;
import com.ina.util.TXNUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class TxnDeviceProfileService extends CommonValidator<TxnDeviceProfileDto> {

    TxnDeviceRepository txnDeviceRepository;

    CommonRepositoryService commonRepositoryService;

    private final AuditDetailsRepository auditDetailsRepository;

    @Autowired
    public TxnDeviceProfileService(InaPayMessages messages,
                                   TxnDeviceRepository txnDeviceRepository,
                                   CommonRepositoryService commonRepositoryService, AuditDetailsRepository auditDetailsRepository) {
        super(messages);
        this.txnDeviceRepository = txnDeviceRepository;
        this.commonRepositoryService = commonRepositoryService;
        this.auditDetailsRepository = auditDetailsRepository;
    }

    /**
     * it will save txn device profile details
     *
     * @param txnDeviceProfileDto txnDeviceProfileDto
     * @return it returns txnDeviceProfileResponse
     */
    public TxnDeviceProfileResponse saveOrUpdateTxnDeviceProfileResponse(TxnDeviceProfileDto txnDeviceProfileDto) {

        log.info("check terminal details exists or not");
        TxnDeviceProfile txnDeviceProfile = commonRepositoryService.fetchDeviceProfileDetails(txnDeviceProfileDto.getSerialId());

        if (txnDeviceProfile != null) {
            return updateTxnDeviceProfileResponse(txnDeviceProfileDto, txnDeviceProfile);
        }

        log.info("save txn device profile details {}", txnDeviceProfileDto);

        return buildTxnDeviceProfileResponse(txnDeviceProfileDto, AppConstants.TXN_DEVICE_PROFILE_CREATED_SUCCESSFULLY, null, EventSubType.CREATE);
    }

    /**
     * update txn device profile details
     *
     * @param txnDeviceProfileDto txnDeviceProfileDto
     * @return it returns txnDeviceProfileResponse
     */
    public TxnDeviceProfileResponse updateTxnDeviceProfileResponse(TxnDeviceProfileDto txnDeviceProfileDto, TxnDeviceProfile txnDeviceProfile) {
        log.info("update txn device profile details {}", txnDeviceProfileDto);
        return buildTxnDeviceProfileResponse(txnDeviceProfileDto, AppConstants.TXN_DEVICE_PROFILE_UPDATED_SUCCESSFULLY, txnDeviceProfile, EventSubType.UPDATE);
    }

    /**
     * it will return txnDeviceProfileResponse
     *
     * @param txnDeviceProfileDto txnDeviceProfileDto
     * @return txnDeviceProfileResponse
     */
    private TxnDeviceProfileResponse buildTxnDeviceProfileResponse(TxnDeviceProfileDto txnDeviceProfileDto,
                                                                   String message, TxnDeviceProfile dbTxnDeviceProfile, EventSubType eventSubType) {
        TxnDeviceProfile createTxnDeviceProfile = null;
        if (dbTxnDeviceProfile == null) {
            createTxnDeviceProfile = createTxnDeviceProfile(txnDeviceProfileDto);
            createTxnDeviceProfile.setBatchNo(0);
        } else {
            createTxnDeviceProfile = createTxnDeviceProfile(txnDeviceProfileDto);
            createTxnDeviceProfile.setId(dbTxnDeviceProfile.getId());
            createTxnDeviceProfile.setBatchNo(dbTxnDeviceProfile.getBatchNo());
        }

        TxnDeviceProfile txnDeviceProfile = txnDeviceRepository.save(createTxnDeviceProfile);
        Changeset changeSet = TXNUtil.getChangeSet(txnDeviceProfile);
        AuditDetails auditDetails = TXNUtil.prepareAuditDetails(changeSet, txnDeviceProfile.getId(),
                EventType.DEVICE_PROFILE, eventSubType, message);
        auditDetailsRepository.save(auditDetails);
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setCode(AppErrorConstants.SUCCESS_CODE);
        apiOutContext.setMessage(messages.get(message));
        apiOutContext.setTimeStamp(CommonUtils.getTimesAndZone());
        apiOutContext.setOutputRefId(txnDeviceProfileDto.getApiInContext().getInputRefId());
        TxnDeviceProfileResponse txnDeviceProfileResponse = new TxnDeviceProfileResponse();
        txnDeviceProfileResponse.setApiOutContext(apiOutContext);
        txnDeviceProfileResponse.setOutputData(txnDeviceProfile);
        return txnDeviceProfileResponse;
    }

    /**
     * mapping dto to txn_device_profile entity
     *
     * @param txnDeviceProfileDto txnDeviceProfileDto
     * @return txnDeviceProfile response
     */
    private static TxnDeviceProfile createTxnDeviceProfile(TxnDeviceProfileDto txnDeviceProfileDto) {
        return TxnDeviceProfile.builder()
                .mid(txnDeviceProfileDto.getMid())
                .tid(txnDeviceProfileDto.getTid())
                .serialId(txnDeviceProfileDto.getSerialId())
                .storeId(txnDeviceProfileDto.getStoreId())
                .batchStartTransactionDate(CommonUtils.getCurrentTimeStamp())
                .batchEndTransactionDate(CommonUtils.getCurrentTimeStamp())
                .status(txnDeviceProfileDto.getStatus())
                .enteredBy(txnDeviceProfileDto.getEnteredBy())
                .entryDate(CommonUtils.convertStringToTimeStamp(txnDeviceProfileDto.getEntryDate()))
                .updatedBy(txnDeviceProfileDto.getUpdatedBy())
                .updatedDate(CommonUtils.convertStringToTimeStamp(txnDeviceProfileDto.getUpdatedDate())).build();
    }

    @Override
    public void evaluate(TxnDeviceProfileDto txnDeviceProfileDto) throws CommonValidationException {
        //no validation for this service
    }
}
