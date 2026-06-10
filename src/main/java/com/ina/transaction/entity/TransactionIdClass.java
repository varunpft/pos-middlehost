package com.ina.transaction.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TransactionIdClass implements Serializable {

    private String mid;
    private String tid;
    private String stanNo;
    private String batchNo;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TransactionIdClass that = (TransactionIdClass) o;
        return Objects.equals(mid, that.mid) && Objects.equals(tid, that.tid) && Objects.equals(stanNo, that.stanNo)
                && Objects.equals(batchNo, that.batchNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mid, tid, stanNo, batchNo);
    }
}
