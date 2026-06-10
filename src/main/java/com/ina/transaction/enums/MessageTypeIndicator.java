package com.ina.transaction.enums;

import java.util.Arrays;
import java.util.Optional;

public enum MessageTypeIndicator {

	NETWORK("0800"), NETWORK_RESP("0810"), PREAUTH("0100"), PREAUTH_RESP("0110"), SALE("0200"), SALE_RESP("0210"),
	VOID_RESP("0230"), REVERSAL("0400"), REVERSAL_RESP("0410"), PRE_AUTH_COMPLETION("0220"),
	REFUND("0200"), VOID_SALE("0420"), VOID("0200"), SETTLEMENT("0500"), BATCH_SYNC("0900"), BATCH_SYNC_RESP("0910"),
	SETTLEMENT_RESP("0510");

	private final String code;

	MessageTypeIndicator(String code) {
		this.code = code;
	}

	public String getCode() {
		return this.code;
	}
	
	public static MessageTypeIndicator value(String code) {
		Optional<MessageTypeIndicator> optMti = Arrays.stream(values()).filter(mti -> mti.getCode().equals(code)).findFirst();
		return optMti.isPresent()? optMti.get(): null;
	}

}
