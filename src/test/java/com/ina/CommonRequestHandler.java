package com.ina;

import com.ina.common.model.*;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.entity.TransactionPaymentProcessor;
import com.ina.transaction.entity.TransactionPaymentProcessorWithMidAndTid;
import com.ina.transaction.entity.TxnPpMidTidPK;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.PaymentResponse;

import java.util.LinkedHashMap;
import java.util.UUID;

public class CommonRequestHandler {

    public static DeviceMetadata getDeviceMetadata() {
        DeviceMetadata deviceMetadata = new DeviceMetadata();
        deviceMetadata.setDeviceId("1234");
        return deviceMetadata;
    }

    public static ApiInContext getApiInContext() {
        ApiInContext apiInContext = new ApiInContext();
        apiInContext.setInputRefId("1234");
        apiInContext.setTimeStamp("2025-01-27T12:00:00");
        return apiInContext;
    }

    public static Request requestAPI(){
        Request request = new Request();
        ApiInContext apiInContext = getApiInContext();
        request.setApiInContext(apiInContext);
        return request;
    }

    public static ApiOutContext getApiOutContextData(){
        ApiOutContext apiOutContext=new ApiOutContext();
        apiOutContext.setOutputRefId("1234");
        apiOutContext.setTimeStamp("2025-01-27T12:00:00");
        apiOutContext.setStatus("success");
        apiOutContext.setCode("1234");
        return  apiOutContext;
    }

    public static PaymentRequestDto getPaymentRequest(String msgType) {
        PaymentRequestDto paymentRequestDto = new PaymentRequestDto();
        paymentRequestDto.setMsgType(msgType);
        paymentRequestDto.setF039("00");
        return paymentRequestDto;
    }

    public static Object createMap() {
        LinkedHashMap<String, Object> linkedHashMap = new LinkedHashMap<>();
        linkedHashMap.put("F062", "001020");
        linkedHashMap.put("F041", "10017675");
        linkedHashMap.put("F052", "2");
        linkedHashMap.put("F011", "001020");
        linkedHashMap.put("F022", "051");
        linkedHashMap.put("F055", "8A023030910A266C3833DA4B4A9E30309F360204BE");
        linkedHashMap.put("MsgType", "0210");
        linkedHashMap.put("F012", "183020");
        linkedHashMap.put("F013", "0329");
        linkedHashMap.put("F046", "00 - APPROVED");
        linkedHashMap.put("F003", "000000");
        linkedHashMap.put("F058", "          RBL Bank Ltd\n        Test-Merchant-13\n             Mumbai\n Date/Time: 29/03/2022 18:30:20\n\nMID:107111000076301 TID:10017675\nBATCH NO:220329    INV NR:001020\n              SALE\n476136******0249            CHIP\nCARD TYPE : VISA\nAID: A0000000031010\nAPPNAME: VISA TEST\nRRN:208818001020  AUTH ID:002459\nTRAN AMOUNT : Rs. 1.00\n\n");
        linkedHashMap.put("F047", "VISA|P|C");
        linkedHashMap.put("F004", "000000000100");
        linkedHashMap.put("F037", "208818001020");
        linkedHashMap.put("F059", "591478");
        linkedHashMap.put("F038", "002459");
        linkedHashMap.put("F104", "RBL Bank Ltd");
        linkedHashMap.put("F039", "00");
        return (Object) linkedHashMap;
    }

    public static TransactionPaymentProcessor createTransactionPaymentProcessor(String name) {
        TransactionPaymentProcessor transactionPaymentProcessor = new TransactionPaymentProcessor();
        transactionPaymentProcessor.setId(UUID.randomUUID());
        transactionPaymentProcessor.setPpName(name);
        transactionPaymentProcessor.setPpId(1);
        transactionPaymentProcessor.setPpBaseUrl("https://rbl.com");
        return transactionPaymentProcessor;
    }

    public static TransactionPaymentProcessorWithMidAndTid createTransactionPaymentProcessorWithMidTid() {
        TxnPpMidTidPK txnPpMidTidPK = new TxnPpMidTidPK();
        txnPpMidTidPK.setId(UUID.randomUUID());
        txnPpMidTidPK.setDeviceId("1234");
        txnPpMidTidPK.setPpMid("123456");
        txnPpMidTidPK.setPpTid("1234567");
        TransactionPaymentProcessorWithMidAndTid transactionPaymentProcessorWithMidAndTid = new TransactionPaymentProcessorWithMidAndTid();
        transactionPaymentProcessorWithMidAndTid.setId(txnPpMidTidPK);
        return transactionPaymentProcessorWithMidAndTid;
    }

    public static PaymentRequestDto createPaymentRequest() {
        PaymentRequestDto paymentRequestDto = new PaymentRequestDto();
        paymentRequestDto.setF003("000000");
        paymentRequestDto.setF004("000000001000");
        paymentRequestDto.setF011("040631");
        paymentRequestDto.setF012("135710");
        paymentRequestDto.setF013("0214");
        paymentRequestDto.setF022("051");
        paymentRequestDto.setF025("00");
        paymentRequestDto.setF035("4385c1d945a06c961c0080d3a8d868087e5112a5cdd70395");
        paymentRequestDto.setF036("10001027672500A00151");
        paymentRequestDto.setF041("10276725");
        paymentRequestDto.setF042("107113000215192");
        paymentRequestDto.setF047("22");
        paymentRequestDto.setF052("75767EC810ADBAF2");
        paymentRequestDto.setF053("10001027672500A00151");
        paymentRequestDto.setF055("9F260876E8EE5CA3C200DD9F2701809F100706011203A088009F370482BE4FA79F360203C8950580800480009A032501309C01009F02060000000010005F2A020356820218009F1A0203569F03060000000000009F3303E068E88407A00000000310109F34034203009F3501229F1E0832303030303236305F3401009F0902000250095649534120544553549B026800");
        paymentRequestDto.setF057("250130");
        paymentRequestDto.setF062("040627");
        paymentRequestDto.setMsgType("0200");
        return paymentRequestDto;
    }

    public static ExecuteTransactionRequest createExecuteTransactionRequest() {
        ExecuteTransactionRequest executeTransactionRequest = new ExecuteTransactionRequest();
        ApiInContext apiInContext = getApiInContext();
        DeviceMetadata deviceMetadata = getDeviceMetadata();
        executeTransactionRequest.setApiInContext(apiInContext);
        executeTransactionRequest.setDeviceMetadata(deviceMetadata);
        return executeTransactionRequest;
    }

    public static PaymentResponse getPaymentResponse() {
        PaymentResponse paymentResponse = new PaymentResponse();
        paymentResponse.setF062("001020");
        paymentResponse.setF041("10017675");
        paymentResponse.setF052("2");
        paymentResponse.setF011("001020");
        paymentResponse.setF022("051");
        paymentResponse.setF055("8A023030910A266C3833DA4B4A9E30309F360204BE");
        paymentResponse.setMsgType("0210");
        paymentResponse.setF012("183020");
        paymentResponse.setF013("0329");
        paymentResponse.setF046("00 - APPROVED");
        paymentResponse.setF003("000000");
        paymentResponse.setF058("          RBL Bank Ltd\n        Test-Merchant-13\n             Mumbai\n Date/Time: 29/03/2022 18:30:20\n\nMID:107111000076301 TID:10017675\nBATCH NO:220329    INV NR:001020\n              SALE\n476136******0249            CHIP\nCARD TYPE : VISA\nAID: A0000000031010\nAPPNAME: VISA TEST\nRRN:208818001020  AUTH ID:002459\nTRAN AMOUNT : Rs. 1.00\n\n");
        paymentResponse.setF047("VISA|P|C");
        paymentResponse.setF004("000000000100");
        paymentResponse.setF037("208818001020");
        paymentResponse.setF059("591478");
        paymentResponse.setF038("002459");
        paymentResponse.setF104("RBL Bank Ltd");
        paymentResponse.setF039("00");
        return paymentResponse;
    }

}
