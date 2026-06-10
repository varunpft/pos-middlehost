package com.ina.iso.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class AccountData {

	private String number; // 02
	private String expiryMMYY;// 14
	private String track2; // 35
	private String track2Ksn; // 36
	private String name; // 43
	private String accCVV; // 61
	private String serviceCode; // 61
	private String track1; // 45
}
