package com.ina.transaction.dto.keys;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;

@Getter
@Setter
@Validated
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Track2DataDecryptionResponse implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 9104443031942260805L;

    private String status;

    private String detail;

    private String msg;

}
