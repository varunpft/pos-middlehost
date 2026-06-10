package com.ina.transaction.service;


import com.ina.CommonRequestHandler;
import com.ina.common.model.ApiInContext;
import com.ina.common.response.message.InaPayMessages;
import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.transaction.entity.TransactionData;
import com.ina.transaction.enums.MessageTypeIndicator;
import com.ina.transaction.model.TransactionSearch;
import com.ina.transaction.model.TransactionSearchResponse;
import com.ina.transaction.repository.TransactionRepository;
import com.ina.transaction.utils.CommonUtils;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @InjectMocks
    TransactionService transactionService;

    @Mock
    TransactionRepository transactionRepository;

    @Mock
    private InaPayMessages messages;

    @BeforeEach()
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testTransactionSearch() {

        String successMessage = "Success";
        lenient().when(messages.get(AppErrorConstants.SUCCESS_CODE)).thenReturn(successMessage);

        when(transactionRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(createTxnList(List.of("VOID", "SALE", "REFUND")));
        TransactionSearch transactionSearch = TransactionSearch.builder().transactionNR("1234").mid("1234").tid("123")
                .batchNo("12").transactionStatus(AppConstants.APPROVED)
                .deviceId("345634")
                .endDate("2025-02-13T10:00:00.000Z")
                .startDate("2025-02-13T10:00:00.000Z")
                .sortBy("batchNo")
                .ppTxnRrn("34567")
                .transType(MessageTypeIndicator.SALE.name())
                .build();

        transactionSearch.setApiInContext(CommonRequestHandler.getApiInContext());
        TransactionSearchResponse transactionSearchResponse = transactionService.searchTransactions(transactionSearch);
        assertNotNull(transactionSearchResponse);
        assertNotNull(transactionSearchResponse.getOutputData());

    }

    @Test
    void testSearchCriteriaBuilderScenario() {

        Specification<TransactionData> specification = getTransactionDataSpecification();

        assertNotNull(specification, "The specification should not be null");

        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        Root<TransactionData> root = mock(Root.class);

        Predicate predicate1 = mock(Predicate.class);
        Predicate predicate2 = mock(Predicate.class);
        Predicate predicateBetween = mock(Predicate.class);

        when(criteriaBuilder.equal(root.get(AppConstants.TXN_TID), "12345")).thenReturn(predicate1);
        when(criteriaBuilder.equal(root.get(AppConstants.TXN_MID), "MID_001")).thenReturn(predicate2);
        when(criteriaBuilder.between(root.get(AppConstants.TXN_DATE),
                CommonUtils.convertStringToTimeStamp("2025-02-13T10:00:00.000Z"),
                CommonUtils.convertStringToTimeStamp("2025-02-13T10:00:00.000Z"))).thenReturn(predicateBetween);

        specification.toPredicate(root, query, criteriaBuilder);

        verify(criteriaBuilder).equal(root.get(AppConstants.TXN_TID), "12345");
        verify(criteriaBuilder).equal(root.get(AppConstants.TXN_MID), "MID_001");

    }

    private static Specification<TransactionData> getTransactionDataSpecification() {
        TransactionSearch transactionSearch = new TransactionSearch();
        transactionSearch.setTid("12345");
        transactionSearch.setMid("MID_001");
        transactionSearch.setDeviceId("device123");
        transactionSearch.setBatchNo("batch001");
        transactionSearch.setTransactionNR("txn001");
        transactionSearch.setTransType("credit");
        transactionSearch.setTransactionStatus("success");
        transactionSearch.setPpTxnRrn("txnRrn001");
        transactionSearch.setStartDate("2025-02-13T10:00:00.000Z");
        transactionSearch.setEndDate("2025-02-13T10:00:00.000Z");
        transactionSearch.setSortBy("tid");

        ApiInContext apiInContext = new ApiInContext();
        apiInContext.setInputRefId("refId_123");
        apiInContext.setTimeStamp("2025-02-13T10:00:00.000Z");
        transactionSearch.setApiInContext(apiInContext);
        transactionSearch.setDeviceMetadata(CommonRequestHandler.getDeviceMetadata());

        return TransactionService.searchCriteriaBuilder(transactionSearch);
    }

    private List<TransactionData> createTxnList(List<String> transType) {
        List<TransactionData> transactionDataList = new ArrayList<>();
        transType.forEach(tranType -> {
            TransactionData transactionData = new TransactionData();
            transactionData.setTransType(tranType);
            transactionData.setTxnAmount(1000d);
            transactionDataList.add(transactionData);
        });

        return transactionDataList;

    }



}
