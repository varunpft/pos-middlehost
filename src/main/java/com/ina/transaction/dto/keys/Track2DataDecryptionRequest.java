package com.ina.transaction.dto.keys;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

@Getter
@Setter
@Builder
@ToString
public class Track2DataDecryptionRequest implements Serializable {

    @JsonProperty("key_lmk")
    private String keyLmk;

    private String ksn;

    private String iv;

    @JsonProperty("encr_mode")
    private String encryptionMode;

    @JsonProperty("encr_msg")
    private String encryptionMsg;

    private String algo;

}
