package com.ina.transaction.dto.keys;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DataAndPinTranslationResponse {

    private String encryptedTrack2Data;

    private String translatedPinData;

    private String ksnCounter;

}
