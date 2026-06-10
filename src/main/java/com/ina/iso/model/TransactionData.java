package com.ina.iso.model;

import com.ina.transaction.enums.MessageTypeIndicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class TransactionData {

	private MessageTypeIndicator mti; // 00
	private String processingcode; // 03
	private String adjustment;
	private String totalAmount; // 04
	private String tip;
	private String txnDateTime; // 07
	private String systemTraceNumber; // 11
	private String deviceTime;// 12
	private String deviceDate; // 13
	private String merchantType;// 18
	private AccountData account;
	private String posEntryMode; // 22
	private String appPanSequenceNumber; // 23
	private String networkIntId; // 24
	private String deviceConditionCode; // 25
	private String txnAmountFee; // 28
	private String settlementAmountFee; // 29
	private String rrn; // 37
	private String authIdResp; // 38
	private String responseCode; // 39
	private String serviceRestrictionCode; // 40
	private String terminalId; // 41
	private String merchantId; // 42
	private String isoAdditionalData; // 46
	private String nationalAddnData; // 47
	private String privateAdditionalData; // 48
	private String currency; // 49
	private String pinBlock; // 52
	private String securityInfo; // 53
	private String additionalAmount; // 54
	private String emvData; // 55
	private String batchNumber; // 57
	private String printData; // 58
	private String merchantReferenceNumber; // 61
	private String txnInvoice; // 62
	private String msgAuthCode; // 64

}
