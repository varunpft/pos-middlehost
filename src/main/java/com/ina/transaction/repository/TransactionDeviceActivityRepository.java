package com.ina.transaction.repository;

import com.ina.transaction.entity.TransactionDeviceActivity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface TransactionDeviceActivityRepository extends JpaRepository<TransactionDeviceActivity, String> {

    @Modifying
    @Transactional
    @Query("UPDATE TransactionDeviceActivity tda SET tda.responseCode = :responseCode, tda.respDateTime = :respDateTime " +
            "where tda.deviceId = :deviceId")
     void updateResponseCodeInTransactionDevice(@Param("deviceId") String deviceId,
                                                @Param("responseCode") String responseCode,
                                                @Param("respDateTime") LocalDateTime respDateTime);

}
