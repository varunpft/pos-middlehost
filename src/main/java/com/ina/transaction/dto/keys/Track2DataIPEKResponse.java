package com.ina.transaction.dto.keys;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;

@Getter
@Setter
@Validated
@ToString
public class Track2DataIPEKResponse implements Serializable {

    private String status;

    private String detail;

    @JsonProperty("ipek_lmk")
    private String iPEKLmk;

    private String kcv;

    @JsonProperty("ipek_tk")
    private String iPEKTk;

}
