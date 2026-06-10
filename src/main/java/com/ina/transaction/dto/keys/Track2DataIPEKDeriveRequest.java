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
public class Track2DataIPEKDeriveRequest implements Serializable {

    @JsonProperty("bdk_lmk")
    private String bdkLMK;

    private String iKSN;

    @JsonProperty("use_mode")
    private String useMode;

    private String algo;

}
