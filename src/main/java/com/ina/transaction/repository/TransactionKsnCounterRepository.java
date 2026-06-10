package com.ina.transaction.repository;

import com.ina.transaction.entity.TransactionKsnCounter;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TransactionKsnCounterRepository extends JpaRepository<TransactionKsnCounter, UUID>{

    @Query("SELECT txnCounter FROM TransactionKsnCounter txnCounter WHERE txnCounter.tid = :tid " +
            "AND txnCounter.mid = :mid " +
            "AND txnCounter.deviceId = :deviceId ")
    TransactionKsnCounter fetchTransactionKsnCounter(String deviceId,
                                                     String tid,
                                                     String mid);

    @Transactional
    @Modifying
    @Query("UPDATE TransactionKsnCounter txnCounter SET txnCounter.ksnCounter = :ksnCounter" +
            " where txnCounter.deviceId = :deviceId  AND txnCounter.tid = :tid AND txnCounter.mid = :mid")
    void updateKsnCounter(@Param("ksnCounter") String ksnCounter, @Param("deviceId") String deviceId,
                          @Param("tid") String tid, @Param("mid") String mid);

}