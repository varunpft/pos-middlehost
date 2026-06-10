package com.ina.transaction.service;

import com.ina.common.exception.CommonValidationException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;
import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.entity.TransactionData;
import com.ina.transaction.model.*;
import com.ina.transaction.repository.TransactionPaymentProcessorRepository;
import com.ina.transaction.repository.TransactionRepository;
import com.ina.transaction.utils.CommonUtils;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class TransactionService extends CommonValidator<ExecuteTransactionRequest> {

    TransactionRepository transactionRepository;

    TransactionPaymentProcessorRepository transactionPaymentProcessorRepository;


    @Autowired
    public TransactionService(TransactionRepository transactionRepository, TransactionPaymentProcessorRepository transactionPaymentProcessorRepository
                              , InaPayMessages messages) {
        super(messages);
        this.transactionRepository = transactionRepository;
        this.transactionPaymentProcessorRepository = transactionPaymentProcessorRepository;
    }

    public TransactionSearchResponse searchTransactions(TransactionSearch search) {

        List<TransactionData> transactionData;

        log.info("......Inside searchTransactions method......");

        if(search.getPage() == null || search.getSize() == null){
            transactionData = transactionRepository.findAll(searchCriteriaBuilder(search),
                    search.getSortBy() != null ? Sort.by(search.getSortBy()) : Sort.unsorted());
        }
        else {
            Page<TransactionData> transactionDataPage = transactionRepository.findAll(searchCriteriaBuilder(search), buildPageable(search));
            transactionData = transactionDataPage.getContent();
        }

        TransactionSearchResponseDto transactionSearchResponseDto = TransactionSearchResponseDto
                .builder()
                .transactionDataList(transactionData)
                .totalCount(
                        transactionRepository.findAll(
                                searchCriteriaBuilder(search)
                        ).size()
                )
                .build();

        log.info("......Fetched  transactions method......");

        TransactionSearchResponse transactionSearchResponse = new TransactionSearchResponse();
        transactionSearchResponse.setOutputData(transactionSearchResponseDto);
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setOutputRefId(search.getApiInContext().getInputRefId());
        apiOutContext.setTimeStamp(search.getApiInContext().getTimeStamp());
        apiOutContext.setCode(AppErrorConstants.SUCCESS_CODE);
        apiOutContext.setMessage(messages.get(AppErrorConstants.SUCCESS_CODE));
        transactionSearchResponse.setApiOutContext(apiOutContext);

        return transactionSearchResponse;
    }

    public Pageable buildPageable(TransactionSearch search) {
        return PageRequest.of(
                search.getPage(),
                search.getSize(),
                search.getSortBy() != null ? Sort.by(search.getSortBy()) : Sort.unsorted()
        );
    }

    public static Specification<TransactionData> searchCriteriaBuilder(TransactionSearch transactionSearch) {

        return (Root<TransactionData> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            addValueToPredicateIfNotEmpty(transactionSearch.getTid(), AppConstants.TXN_TID, root, criteriaBuilder, predicates);
            addValueToPredicateIfNotEmpty(transactionSearch.getMid(), AppConstants.TXN_MID, root, criteriaBuilder, predicates);
            addValueToPredicateIfNotEmpty(transactionSearch.getDeviceId(), AppConstants.DEVICE_ID, root, criteriaBuilder, predicates);
            addValueToPredicateIfNotEmpty(transactionSearch.getBatchNo(), AppConstants.BATCH_NO, root, criteriaBuilder, predicates);
            addValueToPredicateIfNotEmpty(transactionSearch.getTransactionNR(), AppConstants.TRANSACTION_NR, root, criteriaBuilder, predicates);
            addValueToPredicateIfNotEmpty(transactionSearch.getTransType(), AppConstants.TRANS_TYPE, root, criteriaBuilder, predicates);
            addValueToPredicateIfNotEmpty(transactionSearch.getTransactionStatus(), AppConstants.TRANSACTION_STATUS, root, criteriaBuilder, predicates);
            addValueToPredicateIfNotEmpty(transactionSearch.getPpTxnRrn(), AppConstants.PP_TXN_RRN, root, criteriaBuilder, predicates);

            if (transactionSearch.getStartDate() != null && transactionSearch.getEndDate() != null) {
                predicates.add(criteriaBuilder.between(root.get(AppConstants.TXN_DATE),
                        CommonUtils.convertStringToTimeStamp(transactionSearch.getStartDate()),
                        CommonUtils.convertStringToTimeStamp(transactionSearch.getEndDate())));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static void addValueToPredicateIfNotEmpty(String value, String field, Root<TransactionData> root,
                                                      CriteriaBuilder criteriaBuilder, List<Predicate> predicates) {
        if (value != null && !value.isEmpty()) {
            predicates.add(criteriaBuilder.equal(root.get(field), value));
        }
    }

    @Override
    public void evaluate(ExecuteTransactionRequest getTranslationKeysRequest) throws CommonValidationException {
        // This method is intentionally left empty because it will be implemented in a subclass.

    }

    public GetTxnStatusResponse getTxnStatus(String cloudTxnId){

        Optional<TransactionData> txnData = transactionRepository.findByCloudTransactionId(cloudTxnId);
        GetTxnStatusNestedResponse nestedResponse = new GetTxnStatusNestedResponse();

        if (txnData.isEmpty()){
            return new GetTxnStatusResponse("", "", "", null);
        } else {
            TransactionData data = txnData.get();

            nestedResponse.setMid(data.getMid());
            nestedResponse.setTid(data.getTid());
            nestedResponse.setTransactionType(data.getTransType());
            nestedResponse.setAmount(data.getTxnAmount());
            nestedResponse.setBatchNumber(data.getBatchNo());
            nestedResponse.setRrn(data.getPpTxnRrn());
            nestedResponse.setApprovalCode(data.getPpAuthCode());
            nestedResponse.setInvoiceNumber(data.getInvoiceNumber());
            nestedResponse.setCardNumber(data.getAccLast4());
            nestedResponse.setExpiryDate("XX-XXXX");
            nestedResponse.setCardType("TEST");
            nestedResponse.setAcquirerId(String.valueOf(data.getPpId()));
            nestedResponse.setTransactionDate(data.getTxnDate());

            String transactionStatus = data.getTransactionStatus();
            String responseCode = transactionStatus.equalsIgnoreCase("Approved") ? "0" : (transactionStatus.equalsIgnoreCase("Declined") ? "1" : "2");

            return new GetTxnStatusResponse(responseCode, transactionStatus, cloudTxnId, nestedResponse);

        }
    }
}
