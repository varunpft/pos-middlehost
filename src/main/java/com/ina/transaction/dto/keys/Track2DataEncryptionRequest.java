package com.ina.transaction.dto.keys;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@Builder
@ToString
public class Track2DataEncryptionRequest implements Serializable {

    /**
     *
     */
    @Serial
    private static final long serialVersionUID = 9104443031942260805L;

    @JsonProperty("key_lmk")
    private String keyLmk;

    private String ksn;

    @JsonProperty("encr_mode")
    private String encryptionMode;

    private String iv;

    private String msg;

    private String algo;

}
