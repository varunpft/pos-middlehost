package com.ina.transaction.service;

import com.ina.common.exception.CommonValidationException;
import com.ina.common.exception.IPISOException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.CommonResponse;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;
import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.dto.TransactionPaymentProcessorDto;
import com.ina.transaction.dto.TxnPaymentProcessorDto;
import com.ina.transaction.entity.AuditDetails;
import com.ina.transaction.entity.TransactionPaymentProcessor;
import com.ina.transaction.mapper.TransactionPaymentProcessorMapper;
import com.ina.transaction.model.TransactionPaymentProcessorResponse;
import com.ina.transaction.model.audit.Changeset;
import com.ina.transaction.model.audit.EventSubType;
import com.ina.transaction.model.audit.EventType;
import com.ina.transaction.repository.AuditDetailsRepository;
import com.ina.transaction.repository.TransactionPaymentProcessorRepository;
import com.ina.transaction.utils.CommonUtils;
import com.ina.util.TXNUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TransactionPaymentProcessorService extends CommonValidator<TransactionPaymentProcessorDto> {

    private final TransactionPaymentProcessorRepository transactionPaymentProcessorRepository;

    private final AuditDetailsRepository auditDetailsRepository;

    public TransactionPaymentProcessorService(InaPayMessages messages, TransactionPaymentProcessorRepository transactionPaymentProcessorRepository, AuditDetailsRepository auditDetailsRepository) {
        super(messages);
        this.transactionPaymentProcessorRepository = transactionPaymentProcessorRepository;
        this.auditDetailsRepository = auditDetailsRepository;
    }

    public TransactionPaymentProcessorResponse saveAcquirerDetails(TransactionPaymentProcessorDto transactionPaymentProcessorDto) {
        TransactionPaymentProcessor dBTransactionPaymentProcessor = transactionPaymentProcessorRepository
                .findByPpName(transactionPaymentProcessorDto.getPpName()).orElse(null);

        TransactionPaymentProcessor dBTransactionPaymentProcessor1 = transactionPaymentProcessorRepository
                .findByPpId(transactionPaymentProcessorDto.getPpId()).orElse(null);

        if(dBTransactionPaymentProcessor1 != null) {
            throw new IPISOException(transactionPaymentProcessorDto.getApiInContext().getInputRefId(),
                    AppErrorConstants.INVALID_ACQUIRER_ID);
        }

        if (dBTransactionPaymentProcessor != null) {
            throw new IPISOException(transactionPaymentProcessorDto.getApiInContext().getInputRefId(),
                    AppErrorConstants.INVALID_PP_NAME);
        }
        log.info("save mapping dto to entity payment processor {}", transactionPaymentProcessorDto);
        TransactionPaymentProcessor transactionPaymentProcessor = TransactionPaymentProcessorMapper.INSTANCE.toEntity(transactionPaymentProcessorDto);
        TransactionPaymentProcessor transactionPaymentProcess = transactionPaymentProcessorRepository.save(transactionPaymentProcessor);
        Changeset changeSet = TXNUtil.getChangeSet(transactionPaymentProcessor);
        AuditDetails auditDetails = TXNUtil.prepareAuditDetails(changeSet, transactionPaymentProcess.getId(),
                EventType.ACQUIRER, EventSubType.CREATE, messages.get(AppConstants.ACQUIRER_CREATED_SUCCESSFULLY));
        auditDetailsRepository.save(auditDetails);
        log.info("pp acquirer created successfully");
        return buildTransactionPaymentProcessorResponse(transactionPaymentProcessorDto, transactionPaymentProcess, AppConstants.ACQUIRER_CREATED_SUCCESSFULLY);
    }

    private TransactionPaymentProcessorResponse buildTransactionPaymentProcessorResponse(TransactionPaymentProcessorDto transactionPaymentProcessorDto,
                                                                                         TransactionPaymentProcessor transactionPaymentProcess,
                                                                                         String message) {
        CommonResponse commonResponse = new CommonResponse();
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setCode(String.valueOf(HttpStatus.CREATED.value()));
        apiOutContext.setMessage(messages.get(message));
        apiOutContext.setOutputRefId(transactionPaymentProcessorDto.getApiInContext().getInputRefId());
        apiOutContext.setTimeStamp(CommonUtils.getTimesAndZone());
        apiOutContext.setStatus(HttpStatus.OK.name());
        commonResponse.setApiOutContext(apiOutContext);
        TransactionPaymentProcessorResponse transactionPaymentProcessorResponse = new TransactionPaymentProcessorResponse();
        transactionPaymentProcessorResponse.setOutputData(transactionPaymentProcess);
        transactionPaymentProcessorResponse.setApiOutContext(apiOutContext);
        return transactionPaymentProcessorResponse;
    }

    public TransactionPaymentProcessorResponse updateAcquirerDetails(TransactionPaymentProcessorDto transactionPaymentProcessorDto) {
        log.info("fetch transaction payment processor {}", transactionPaymentProcessorDto);
        TransactionPaymentProcessor dBTransactionPaymentProcessor = transactionPaymentProcessorRepository
                .findByPpName(transactionPaymentProcessorDto.getPpName())
                .orElseThrow(() -> new IPISOException(transactionPaymentProcessorDto.getApiInContext().getInputRefId(),
                        AppErrorConstants.INVALID_PP_NAME));

        log.info("update mapping dto to entity payment processor {}", transactionPaymentProcessorDto);
        TransactionPaymentProcessor transactionPaymentProcessor = TransactionPaymentProcessorMapper.INSTANCE.toEntity(transactionPaymentProcessorDto);
        transactionPaymentProcessor.setId(dBTransactionPaymentProcessor.getId());
        TransactionPaymentProcessor transactionPaymentProcess = transactionPaymentProcessorRepository.save(transactionPaymentProcessor);
        log.info("pp acquirer updated successfully");
        Changeset changeSet = TXNUtil.getChangeSet(dBTransactionPaymentProcessor, transactionPaymentProcessor);
        AuditDetails auditDetails = TXNUtil.prepareAuditDetails(changeSet, transactionPaymentProcess.getId(),
                EventType.ACQUIRER, EventSubType.UPDATE, messages.get(AppConstants.ACQUIRER_UPDATED_SUCCESSFULLY));
        auditDetailsRepository.save(auditDetails);
        return buildTransactionPaymentProcessorResponse(transactionPaymentProcessorDto, transactionPaymentProcess, AppConstants.ACQUIRER_UPDATED_SUCCESSFULLY);
    }

    /**
     * It will delete acquirer details
     * @param transactionPaymentProcessorDto transactionPaymentProcessorDto
     * @return CommonResponse
     */
    public CommonResponse deleteAcquirerDetails(TxnPaymentProcessorDto transactionPaymentProcessorDto) {
        TransactionPaymentProcessor transactionPaymentProcessor = transactionPaymentProcessorRepository
                .findByPpName(transactionPaymentProcessorDto.getPpName())
                .orElseThrow(() -> new IPISOException(transactionPaymentProcessorDto.getApiInContext().getInputRefId(),
                        AppErrorConstants.INVALID_PP_NAME));

        transactionPaymentProcessorRepository.deleteAcquirerDetails(transactionPaymentProcessorDto.getPpName());
        Changeset changeSet = TXNUtil.getChangeSet(transactionPaymentProcessorDto);
        AuditDetails auditDetails = TXNUtil.prepareAuditDetails(changeSet, transactionPaymentProcessor.getId(),
                EventType.ACQUIRER, EventSubType.DELETE, messages.get(AppConstants.ACQUIRER_DELETED_SUCCESSFULLY));
        auditDetailsRepository.save(auditDetails);
        CommonResponse commonResponse = new CommonResponse();
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setCode(String.valueOf(HttpStatus.CREATED.value()));
        apiOutContext.setMessage(messages.get(AppConstants.ACQUIRER_DELETED_SUCCESSFULLY));
        apiOutContext.setOutputRefId(transactionPaymentProcessorDto.getApiInContext().getInputRefId());
        apiOutContext.setTimeStamp(CommonUtils.getTimesAndZone());
        apiOutContext.setStatus(HttpStatus.OK.name());
        commonResponse.setApiOutContext(apiOutContext);
        return commonResponse;
    }

    @Override
    public void evaluate(TransactionPaymentProcessorDto transactionPaymentProcessorDto) throws CommonValidationException {
     //no validation for this service
    }
}
