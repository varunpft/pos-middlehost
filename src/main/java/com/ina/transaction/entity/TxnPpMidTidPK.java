package com.ina.transaction.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
@Getter
@Setter
public class TxnPpMidTidPK implements Serializable {

    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "mh_mid", length = 15, nullable = false)
    private String mhMid;

    @Column(name = "device_id", length = 16, nullable = false)
    private String deviceId;

    @Column(name = "pp_mid", length = 15, nullable = false)
    private String ppMid;

    @Column(name = "pp_tid", length = 16, nullable = false)
    private String ppTid;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TxnPpMidTidPK that = (TxnPpMidTidPK) o;
        return Objects.equals(id, that.id) && Objects.equals(mhMid, that.mhMid) && Objects.equals(deviceId, that.deviceId) && Objects.equals(ppMid, that.ppMid) && Objects.equals(ppTid, that.ppTid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, mhMid, deviceId, ppMid, ppTid);
    }
}