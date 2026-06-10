package com.ina.transaction.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PUBLIC)
@Table(name = "transaction_ksn_counter")
public class TransactionKsnCounter {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        @Column(name = "id", nullable = false)
        UUID id;

        @Column(name = "mid", nullable = false)
        private String mid;

        @Column(name = "tid", nullable = false)
        private String tid;

        @Column(name = "device_id", nullable = false)
        private String deviceId;

        @Column(name = "ksn_counter", nullable = false)
        private String ksnCounter;

        @Column(name = "entered_by", nullable = false)
        String enteredBy;

        @Column(name = "entry_date", nullable = false)
        LocalDateTime entryDate;

        @Column(name = "update_by")
        String updatedBy;

        @Column(name = "updated_date")
        @UpdateTimestamp
        LocalDateTime updatedDate;

}
