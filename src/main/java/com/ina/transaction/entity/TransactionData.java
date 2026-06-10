package com.ina.transaction.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Getter
@Setter
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PUBLIC)
@IdClass(TransactionIdClass.class)
@Table(name = "txn_transactions")
public class TransactionData {

        @Id
        @Column(name = "mid", nullable = false)
        private String mid;

        @Id
        @Column(name = "tid", nullable = false)
        private String tid;

        @Id
        @Column(name = "stan_no", nullable = false)
        private String stanNo;

        @Id
        @Column(name = "batch_no", nullable = false)
        private String batchNo;

        @Column(name = "cloud_txn_id")
        private String cloudTransactionId;

        @Column(name = "device_id", nullable = false)
        private String deviceId;

        @Column(name = "trans_type", nullable = false)
        private String transType;

        @Column(name = "pos_entry_mode")
        private String posEntryMode;

        @Column(name = "pos_condition_code")
        private String posConditionCode;

        @Column(name = "txn_chip_data", length = 600)
        private String txnChipData;

        @Column(name = "txn_amount", nullable = false)
        private Double txnAmount;

        @Column(name = "txn_other_amount")
        private long txnOtherAmount;

        @Column(name = "txn_date", nullable = false)
        private Timestamp txnDate;

        @Column(name = "acc_last_4")
        private String accLast4;

        @Column(name = "pp_txn_rrn")
        private String ppTxnRrn;

        @Column(name = "pp_id", nullable = false)
        private int ppId;

        @Column(name = "pp_mid")
        private String ppMid;

        @Column(name = "pp_tid")
        private String ppTid;

        @Column(name = "pp_response_code")
        private String ppResponseCode;

        @Column(name = "pp_response_msg")
        private String ppResponseMsg;

        @Column(name = "pp_auth_code")
        private String ppAuthCode;

        @Column(name = "reversal_status", nullable = false)
        private String reverseStatus;

        @Column(name = "reversal_date")
        private Timestamp reversalDate;

        @Column(name = "reversal_txn_ref_id")
        private String reversalTxnRefId;

        @Column(name = "txn_status")
        private String transactionStatus;

        @Column(name = "invoice_nr")
        private String invoiceNumber;

        @Column(name = "msg_type")
        private String msgType;

        @Column(name = "batch_status")
        private String batchStatus;

}
