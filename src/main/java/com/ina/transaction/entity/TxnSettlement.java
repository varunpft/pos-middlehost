package com.ina.transaction.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Getter
@Setter
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PUBLIC)
@IdClass(TxnProfileIdClass.class)
@Table(name = "txn_mw_batch")
public class TxnSettlement {

    @Id
    @Column(name = "mid", nullable = false, length = 15)
    private String mid;

    @Id
    @Column(name = "tid", nullable = false, length = 16)
    private String tid;

    @Id
    @Column(name = "batch_no", nullable = false)
    private int batchNo;

    @Column(name = "pos_batch_no", nullable = false)
    private int posBatchNo;

    @Column(name = "batch_start", nullable = false)
    private Timestamp batchStart;

    @Column(name = "batch_end")
    private Timestamp batchEnd;

    @Column(name = "batch_extracted")
    private Timestamp batchExtracted;

    @Column(name = "status")
    private String status;

    @Column(name = "sale_count")
    private int saleCount;

    @Column(name = "sale_total")
    private long saleTotal;

    @Column(name = "void_count")
    private int voidCount;

    @Column(name = "void_total")
    private long voidTotal;

    @Column(name = "refund_count")
    private int refundCount;

    @Column(name = "refund_total")
    private long refundTotal;

}
