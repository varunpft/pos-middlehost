package com.ina.transaction.repository;

import com.ina.transaction.entity.TransactionPaymentProcessor;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransactionPaymentProcessorRepository extends JpaRepository<TransactionPaymentProcessor, Integer> {

    Optional<TransactionPaymentProcessor> findByPpId(int ppId);

    Optional<TransactionPaymentProcessor> findByPpName(String ppName);

    @Modifying
    @Transactional
    @Query("DELETE FROM TransactionPaymentProcessor t WHERE t.ppName = :ppName")
    void deleteAcquirerDetails(String ppName);

}
