package com.ina.transaction.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PUBLIC)
@Table(name = "txn_device_activity")
public class TransactionDeviceActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    int id;

    @Column(name = "device_id", length = 15, nullable = false)
    String deviceId;

    @Column(name = "request_id", length = 40)
    String requestId;

    @Column(name = "request_type", length = 30, nullable = false)
    String requestType;

    @Column(name = "req_date_time", nullable = false)
    LocalDateTime reqDateTime;

    @Column(name = "resp_date_time")
    LocalDateTime respDateTime;

    @Column(name = "response_code", length = 10)
    String responseCode;
}
