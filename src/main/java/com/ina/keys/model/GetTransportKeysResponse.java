package com.ina.keys.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.ina.common.model.CommonResponse;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class GetTransportKeysResponse extends CommonResponse {

	/**
	 *
	 */
	private static final long serialVersionUID = 8675272585342679772L;

	private String hostEphemeralPublicKey;

	private String transportKCV;

}
