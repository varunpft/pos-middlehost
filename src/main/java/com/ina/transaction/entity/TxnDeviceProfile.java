package com.ina.transaction.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PUBLIC)
@Table(name = "txn_device_profile")
public class TxnDeviceProfile {

    @Id
    @GeneratedValue(generator = "UUID")
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "mid", nullable = false, length = 15)
    private String mid;

    @Column(name = "tid", nullable = false, length = 16)
    private String tid;

    @Column(name = "serial_id", nullable = false, length = 16, unique = true)
    private String serialId;

    @Column(name = "store_id", length = 30)
    private String storeId;

    @Column(name = "batch_no")
    private Integer batchNo;

    @Column(name = "batch_start_txn_date")
    private Timestamp batchStartTransactionDate;

    @Column(name = "batch_end_txn_date")
    private Timestamp batchEndTransactionDate;

    @Column(name = "status", length = 1)
    private String status;

    @Column(name = "entered_by", length = 50, nullable = false)
    String enteredBy;

    @Column(name = "entry_date", nullable = false)
    Timestamp entryDate;

    @Column(name = "update_by", length = 50)
    String updatedBy;

    @Column(name = "updated_date")
    Timestamp updatedDate;

    @Column(name = "batch_status")
    String batchStatus;

}