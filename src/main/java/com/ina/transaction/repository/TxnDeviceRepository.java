package com.ina.transaction.repository;

import com.ina.transaction.entity.TxnDeviceProfile;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.Optional;

@Repository
public interface TxnDeviceRepository extends JpaRepository<TxnDeviceProfile, Integer> {

    @Query("SELECT dev FROM TxnDeviceProfile dev WHERE dev.tid = :tid " +
            "AND dev.mid = :mid AND dev.serialId = :serialId")
    Optional<TxnDeviceProfile> findByIdMidTidSerialId(@Param("tid") String tid,
                                                      @Param("mid") String mid,
                                                      @Param("serialId") String serialId);

    @Query("SELECT dev FROM TxnDeviceProfile dev WHERE dev.serialId = :serialId")
    Optional<TxnDeviceProfile> findByIdSerialId(@Param("serialId") String serialId);

    @Transactional
    @Modifying
    @Query("UPDATE TxnDeviceProfile dev SET dev.batchNo = :batchNo, " +
            "dev.batchStartTransactionDate = :batchStartTransactionDate, " +
            "dev.batchEndTransactionDate = :batchEndTransactionDate, " +
            "dev.batchStatus = :batchStatus " +
            "where dev.tid = :tid " +
            "AND dev.mid = :mid " +
            "AND dev.serialId = :serialId ")
    void updateBatchNoStartEndDateInDeviceProfile(@Param("tid") String tid,
                                                  @Param("mid") String mid,
                                                  @Param("serialId") String serialId,
                                                  @Param("batchNo") Integer batchNo,
                                                  @Param("batchStartTransactionDate") Timestamp batchStartTransactionDate,
                                                  @Param("batchEndTransactionDate") Timestamp batchEndTransactionDate,
                                                  @Param("batchStatus") String batchStatus);
}
