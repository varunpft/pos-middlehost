package com.ina.transaction.repository;

import com.ina.transaction.entity.TransactionData;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionData, Integer>, JpaSpecificationExecutor<TransactionData> {

    @Query("SELECT txn FROM TransactionData txn WHERE txn.tid = :tid " +
            "AND txn.mid = :mid " +
            "AND txn.invoiceNumber = :invoiceNumber " +
            "AND txn.batchNo = :batchNo " +
            "AND txn.deviceId = :deviceId " +
            "AND txn.reversalDate IS NULL " +
            "AND txn.reversalTxnRefId IS NULL")
    Optional<TransactionData> fetchSaleTransaction(String tid, String mid, String invoiceNumber, String deviceId, String batchNo);

    @Transactional
    @Modifying
    @SuppressWarnings("squid:S00107")
    @Query("UPDATE TransactionData txn SET txn.ppResponseCode = :ppResponseCode, txn.transactionStatus = :transactionStatus, txn.ppTxnRrn = :ppTxnRrn," +
            " txn.ppAuthCode = :ppAuthCode, txn.accLast4 = :accLast4 where txn.stanNo = :stanNo AND txn.tid = :tid AND txn.mid = :mid")
    void updateSaleTransactionDetails(@Param("ppResponseCode") String ppResponseCode,
                                      @Param("transactionStatus") String transactionStatus, @Param("ppTxnRrn") String ppTxnRrn,
                                      @Param("ppAuthCode") String ppAuthCode, @Param("stanNo") String stanNo,
                                      @Param("tid") String tid, @Param("mid") String mid,@Param("accLast4") String accLast4);

    @Transactional
    @Modifying
    @Query("UPDATE TransactionData txn SET txn.reversalTxnRefId = :reversalTxnRefId, txn.reversalDate = :reversalDate where txn.stanNo = :stanNo AND txn.tid = :tid AND txn.mid = :mid")
    void updateVoidTxnToSaleTxn(@Param("reversalTxnRefId") String reversalTxnRefId,
                                @Param("reversalDate") Timestamp reversalDate, @Param("stanNo") String stanNo,
                                @Param("tid") String tid, @Param("mid") String mid);


    @Transactional
    @Modifying
    @Query("UPDATE TransactionData txn SET txn.reverseStatus = :reverseStatus " +
            "where txn.tid = :tid " +
            "AND txn.mid = :mid " +
            "AND txn.invoiceNumber = :invoiceNumber " +
            "AND txn.deviceId = :deviceId " +
            "AND txn.transactionStatus = :transactionStatus")
    void updateTimeOutTransactions(@Param("reverseStatus") String reverseStatus,
                                   @Param("tid") String tid,
                                   @Param("mid") String mid,
                                   @Param("invoiceNumber") String invoiceNumber,
                                   @Param("deviceId") String deviceId,
                                   @Param("transactionStatus") String transactionStatus);

    @Transactional
    @Modifying
    @Query("UPDATE TransactionData txn SET txn.batchStatus = :batchStatus where txn.batchNo = :batchNo")
    void updateBatchStatusInTxn(@Param("batchStatus") String batchStatus,
                                @Param("batchNo") String batchNo);

    Optional<TransactionData> findByCloudTransactionId(String cloudTransactionId);

}