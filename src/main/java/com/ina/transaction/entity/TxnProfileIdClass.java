package com.ina.transaction.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TxnProfileIdClass {
    private String mid;
    private String tid;
    private int batchNo;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TxnProfileIdClass that = (TxnProfileIdClass) o;
        return Objects.equals(mid, that.mid) && Objects.equals(tid, that.tid) && Objects.equals(batchNo, that.batchNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mid, tid, batchNo);
    }
}
