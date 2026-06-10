package com.ina.transaction.repository;

import com.ina.transaction.entity.TransactionPaymentProcessorWithMidAndTid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransactionPaymentProcessorWithMidAndTidRepository extends JpaRepository<TransactionPaymentProcessorWithMidAndTid, UUID> {


    Optional<TransactionPaymentProcessorWithMidAndTid> findByIdId(UUID ppId);

}
