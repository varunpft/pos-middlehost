package com.ina.transaction.repository;

import com.ina.transaction.entity.TxnSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TxnSettlementRepository extends JpaRepository<TxnSettlement, Integer> {

}
