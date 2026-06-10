package com.ina.iso;

import com.ina.common.exception.IPISOException;
import com.ina.constants.AppErrorConstants;
import com.ina.iso.model.AccountData;
import com.ina.iso.model.TransactionData;
import com.ina.transaction.enums.MessageTypeIndicator;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.packager.GenericPackager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
@Slf4j
public class ISO8583Packager {

	private GenericPackager genericPackager = null;

	@Value("classpath:iso-packer/inapay-iso8583.xml")
	Resource resourceFile;

	ISOValidator isoValidator;
	
	public ISO8583Packager(ISOValidator isoValidator) {
		this.isoValidator = isoValidator;
	}

	@PostConstruct
	public void loadISO8583Packager() throws ISOException, IOException {
		try (InputStream inputStream = resourceFile.getInputStream()) {
			genericPackager = new GenericPackager(inputStream);
		}
	}

	public String pack(TransactionData transactionData, String inputRefId) throws ISOException {
		// Setting packager
		ISOMsg isoMsg = new ISOMsg();
		isoMsg.setPackager(genericPackager);

		isoMsg.set(0, transactionData.getMti().getCode());
		isoMsg.set(3, transactionData.getProcessingcode());

		// Setting transaction amount
		isoMsg.set(4, transactionData.getTotalAmount());

		// Setting transmission date and time
		isoMsg.set(7, transactionData.getTxnDateTime());

		// Setting system trace audit number
		isoMsg.set(11, transactionData.getSystemTraceNumber());

		isoMsg.set(12, transactionData.getDeviceTime());
		isoMsg.set(14, transactionData.getAccount().getExpiryMMYY());
		isoMsg.set(22, transactionData.getPosEntryMode());
		isoMsg.set(23, transactionData.getAppPanSequenceNumber());
		isoMsg.set(24, transactionData.getNetworkIntId());
		isoMsg.set(29, transactionData.getSettlementAmountFee());
		isoMsg.set(35, transactionData.getAccount().getTrack2());
		isoMsg.set(37, transactionData.getRrn());
		isoMsg.set(38, transactionData.getAuthIdResp());
		isoMsg.set(39, transactionData.getResponseCode());
		isoMsg.set(40, transactionData.getServiceRestrictionCode());
		isoMsg.set(41, transactionData.getTerminalId());
		isoMsg.set(42, transactionData.getMerchantId());
		isoMsg.set(46, transactionData.getIsoAdditionalData());
		isoMsg.set(48, transactionData.getPrivateAdditionalData());
		isoMsg.set(49, transactionData.getCurrency());
		isoMsg.set(52, transactionData.getPinBlock());
		isoMsg.set(53, transactionData.getSecurityInfo());
		isoMsg.set(54, transactionData.getAdditionalAmount());
		isoMsg.set(55, transactionData.getEmvData());
		isoMsg.set(62, transactionData.getTxnInvoice());
		isoMsg.set(64, transactionData.getMsgAuthCode());

		byte[] bIsoMsg = null;

		try{
			bIsoMsg = isoMsg.pack();
		} catch(ISOException e) {
			throw new IPISOException(inputRefId, AppErrorConstants.INVALID_PACK_ERROR + " " + e.getMessage());
		}

		// output ISO 8583 Message String
		StringBuilder isoMessage = new StringBuilder();
		for (int i = 0; i < bIsoMsg.length; i++) {
			isoMessage.append((char) bIsoMsg[i]);
		}
		return isoMessage.toString();
	}

	public TransactionData unPack(String isoMessage, String inputRefId) throws IPISOException {
		byte[] isoMessageBytes = new byte[isoMessage.length()];
		for (int i = 0; i < isoMessageBytes.length; i++) {
			isoMessageBytes[i] = (byte) isoMessage.charAt(i);
		}
		return unPack(isoMessage.getBytes(), inputRefId);
	}

	public TransactionData unPack(byte[] isoMessageBytes, String inputRefId) throws IPISOException {
		try {
			TransactionData transactionData = new TransactionData();
			AccountData accountData = new AccountData();
			ISOMsg isoMsg = new ISOMsg();
			isoMsg.setPackager(genericPackager);
			isoMsg.unpack(isoMessageBytes);

			isoValidator.validate(isoMsg, inputRefId);

			log.info("MTI='{}'", isoMsg.getMTI());
			transactionData.setMti(MessageTypeIndicator.value(isoMsg.getMTI()));
			accountData.setNumber(isoMsg.getString(2));
			transactionData.setProcessingcode(isoMsg.getString(3));
			transactionData.setTotalAmount(isoMsg.getString(4));
			transactionData.setTxnDateTime(isoMsg.getString(7));
			transactionData.setSystemTraceNumber(isoMsg.getString(11));
			transactionData.setDeviceTime(isoMsg.getString(12));
			transactionData.setDeviceDate(isoMsg.getString(13));
			accountData.setExpiryMMYY(isoMsg.getString(14));
			transactionData.setMerchantType(isoMsg.getString(18));
			transactionData.setPosEntryMode(isoMsg.getString(22));
			transactionData.setAppPanSequenceNumber(isoMsg.getString(23));
			transactionData.setNetworkIntId(isoMsg.getString(24));
			transactionData.setDeviceConditionCode(isoMsg.getString(25));
			transactionData.setTxnAmountFee(isoMsg.getString(28));
			transactionData.setSettlementAmountFee(isoMsg.getString(29));
			accountData.setTrack2(isoMsg.getString(35));
			transactionData.setRrn(isoMsg.getString(37));
			transactionData.setAuthIdResp(isoMsg.getString(38));
			transactionData.setResponseCode(isoMsg.getString(39));
			transactionData.setServiceRestrictionCode(isoMsg.getString(40));
			transactionData.setTerminalId(isoMsg.getString(41));
			transactionData.setMerchantId(isoMsg.getString(42));
			accountData.setName(isoMsg.getString(43));
			accountData.setTrack1(isoMsg.getString(45));
			transactionData.setIsoAdditionalData(isoMsg.getString(46));
			transactionData.setPrivateAdditionalData(isoMsg.getString(48));
			transactionData.setCurrency(isoMsg.getString(49));
			transactionData.setPinBlock(isoMsg.getString(52));
			transactionData.setSecurityInfo(isoMsg.getString(53));
			transactionData.setAdditionalAmount(isoMsg.getString(54));
			transactionData.setEmvData(isoMsg.getString(55));
			accountData.setServiceCode(isoMsg.getString(61));
			accountData.setAccCVV(isoMsg.getString(61));
			transactionData.setTxnInvoice(isoMsg.getString(62));
			transactionData.setMsgAuthCode(isoMsg.getString(64));
			transactionData.setAccount(accountData);
			return transactionData;
		} catch (ISOException e) {
			log.error("Error in unpacking the ISO message", e);
			throw new IPISOException(inputRefId, AppErrorConstants.INVALID_UNPACK_ERROR + " " + e.getMessage());
		} catch (Exception ex) {
			log.error("Error in unpacking the ISO message", ex);
			throw new IPISOException(inputRefId, AppErrorConstants.ERROR_INVALID_REQUEST + " " + ex.getMessage());
		}
	}
}
