package com.ina.transaction.repository;

import com.ina.transaction.entity.TransactionDeviceSecureData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionDeviceSecureDataRepository extends JpaRepository<TransactionDeviceSecureData, String> {


}
