package com.ina.transaction.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PUBLIC)
@Table(name = "txn_device_security_data")
public class TransactionDeviceSecureData {
    @Id
    @Column(name = "device_id", nullable = false)
    String deviceId;

    @Column(name = "mtls_enabled", nullable = false)
    Boolean mtlsEnabled = false;

    @Column(name = "pin_trans_required", nullable = false)
    int pinTransRequired;

    @Column(name = "data_enc_required", nullable = false)
    int dataEncRequired;

    @Column(name = "mac_check_required", nullable = false)
    int macCheckRequired;

    @Column(name = "status", nullable = false)
    String status;

    @Column(name = "token_auth_fail_count", nullable = false)
    int tokenAuthFailCount = 0;

    @Column(name = "entered_by", nullable = false)
    String enteredBy;

    @Column(name = "entry_date", nullable = false)
    LocalDateTime entryDate;

    @Column(name = "update_by")
    String updatedBy;

    @Column(name = "updated_date")
    LocalDateTime updatedDate;
}
