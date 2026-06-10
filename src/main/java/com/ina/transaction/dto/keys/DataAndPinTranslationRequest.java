package com.ina.transaction.dto.keys;

import lombok.*;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class DataAndPinTranslationRequest implements Serializable {

    /**
     *
     */
    @Serial
    private static final long serialVersionUID = 9104443031942260805L;

    private String track2Data;

    private String track2Ksn;

    private String pinBlock;

    private String pinKsn;

    private String acquireId;

    private String deviceId;

    private String tid;

    private String mid;

}
