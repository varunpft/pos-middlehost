package com.ina.transaction.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.ina.common.model.CommonRequest;
import com.ina.transaction.dto.PaymentRequestDto;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@JsonInclude(Include.NON_NULL)
public class ExecuteTransactionRequest extends CommonRequest {

	/**
	 * 
	 */
	private static final long serialVersionUID = 9104443031941160805L;

	@NotNull(message = "payment cannot be null or blank.")
	private PaymentRequestDto paymentRequestDto;

	private int acquirerId;

	private String cloudTransactionId;

	@Override
	public String toString() {
		return "ExecuteTransactionRequest{" +
				"paymentRequestDto=" + paymentRequestDto +
				", acquirerId=" + acquirerId +
				'}';
	}
}
