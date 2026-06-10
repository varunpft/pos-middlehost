package com.ina.keys.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.ina.common.crypto.model.keys.KeysMetadataResponse;
import com.ina.common.model.CommonResponse;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class GetTranslationKeysResponse extends CommonResponse {

	private Map<String, KeysMetadataResponse> translationKeys;
}
