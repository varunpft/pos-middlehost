package com.ina.transaction.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.ina.common.model.CommonResponse;
import com.ina.transaction.dto.PaymentResponseDto;
import lombok.*;

import java.io.Serial;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class ExecuteTransactionResponse extends CommonResponse {

	/**
	 * 
	 */
	@Serial
	private static final long serialVersionUID = -8675272585342679772L;

	private PaymentResponseDto paymentResponseDto;

	@Override
	public String toString() {
		return "ExecuteTransactionResponse{" +
				"paymentResponseDto=" + paymentResponseDto +
				'}';
	}
}
