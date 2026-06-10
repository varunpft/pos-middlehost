package com.ina.transaction.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;

@Getter
@Setter
@Validated
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRequest implements Serializable {

    @JsonProperty("F001")
    private String f001;

    @JsonProperty("F002")
    private String f002;

    @JsonProperty("F003")
    private String f003;

    @JsonProperty("F004")
    private String f004;

    @JsonProperty("F005")
    private String f005;

    @JsonProperty("F006")
    private String f006;

    @JsonProperty("F007")
    private String f007;

    @JsonProperty("F008")
    private String f008;

    @JsonProperty("F009")
    private String f009;

    @JsonProperty("F010")
    private String f010;

    @JsonProperty("F011")
    private String f011;

    @JsonProperty("F012")
    private String f012;

    @JsonProperty("F013")
    private String f013;

    @JsonProperty("F014")
    private String f014;

    @JsonProperty("F015")
    private String f015;

    @JsonProperty("F016")
    private String f016;

    @JsonProperty("F017")
    private String f017;

    @JsonProperty("F018")
    private String f018;

    @JsonProperty("F019")
    private String f019;

    @JsonProperty("F020")
    private String f020;

    @JsonProperty("F021")
    private String f021;

    @JsonProperty("F022")
    private String f022;

    @JsonProperty("F023")
    private String f023;

    @JsonProperty("F024")
    private String f024;

    @JsonProperty("F025")
    private String f025;

    @JsonProperty("F026")
    private String f026;

    @JsonProperty("F027")
    private String f027;

    @JsonProperty("F028")
    private String f028;

    @JsonProperty("F029")
    private String f029;

    @JsonProperty("F030")
    private String f030;

    @JsonProperty("F031")
    private String f031;

    @JsonProperty("F032")
    private String f032;

    @JsonProperty("F033")
    private String f033;

    @JsonProperty("F034")
    private String f034;

    @JsonProperty("F035")
    private String f035;

    @JsonProperty("F036")
    private String f036;

    @JsonProperty("F037")
    private String f037;

    @JsonProperty("F038")
    private String f038;

    @JsonProperty("F039")
    private String f039;

    @JsonProperty("F040")
    private String f040;

    @JsonProperty("F041")
    private String f041;

    @JsonProperty("F042")
    private String f042;

    @JsonProperty("F043")
    private String f043;

    @JsonProperty("F044")
    private String f044;

    @JsonProperty("F045")
    private String f045;

    @JsonProperty("F046")
    private String f046;

    @JsonProperty("F047")
    private String f047;

    @JsonProperty("F048")
    private String f048;

    @JsonProperty("F049")
    private String f049;

    @JsonProperty("F050")
    private String f050;

    @JsonProperty("F051")
    private String f051;

    @JsonProperty("F052")
    private String f052;

    @JsonProperty("F053")
    private String f053;

    @JsonProperty("F054")
    private String f054;

    @JsonProperty("F055")
    private String f055;

    @JsonProperty("F056")
    private String f056;

    @JsonProperty("F057")
    private String f057;

    @JsonProperty("F058")
    private String f058;

    @JsonProperty("F059")
    private String f059;

    @JsonProperty("F060")
    private String f060;

    @JsonProperty("F061")
    private String f061;

    @JsonProperty("F062")
    private String f062;

    @JsonProperty("F063")
    private String f063;

    @JsonProperty("F064")
    private String f064;

    @JsonProperty("MsgType")
    private String msgType;

    @Override
    public String toString() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            return mapper.writeValueAsString(this); // JSON-style, nulls removed
        } catch (JsonProcessingException e) {
            return super.toString();
        }
    }

}
