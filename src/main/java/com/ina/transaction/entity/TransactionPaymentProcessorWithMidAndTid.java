package com.ina.transaction.entity;

import jakarta.persistence.*;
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
@Table(name = "txn_pp_mid_id")
public class TransactionPaymentProcessorWithMidAndTid {

        @EmbeddedId
        private TxnPpMidTidPK id;

        @Lob
        @Column(name = "key_content")
        private byte[] keyContent;

        @Column(name = "entered_by", length = 50)
        private String enteredBy;

        @Column(name = "entry_date", nullable = false)
        private LocalDateTime entryDate;

        @Column(name = "update_by", length = 50)
        private String updatedBy;

        @Column(name = "updated_date")
        private LocalDateTime updatedDate;

        @Column(name = "status", length = 1, nullable = false)
        private String status;

    }
