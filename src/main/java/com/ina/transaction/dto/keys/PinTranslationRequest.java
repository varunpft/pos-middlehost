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
public class PinTranslationRequest implements Serializable {

    /**
     *
     */
    @Serial
    private static final long serialVersionUID = 9104443031942260805L;

    @JsonProperty("key_lmk")
    private String keyLmk;

    private String ksn;

    @JsonProperty("src_pinblk")
    private String srcPinBlock;

    @JsonProperty("dest_key")
    private String destinationKey;

    @JsonProperty("dest_ksn")
    private String destinationKSN;

    private String pan;

}
