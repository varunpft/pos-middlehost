package com.ina.transaction.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.connector.ClientService;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.exception.IPISOException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.response.message.InaPayMessages;
import com.ina.constants.AppConstants;
import com.ina.constants.AppErrorConstants;
import com.ina.json.mapper.TransactionJSONToTxnEntity;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.dto.PaymentResponseDto;
import com.ina.transaction.entity.TransactionData;
import com.ina.transaction.entity.TransactionDeviceActivity;
import com.ina.transaction.entity.TransactionPaymentProcessor;
import com.ina.transaction.entity.TransactionPaymentProcessorWithMidAndTid;
import com.ina.transaction.enums.RequestType;
import com.ina.transaction.enums.ReversalStatus;
import com.ina.transaction.mapper.PaymentReqResMapper;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.ExecuteTransactionResponse;
import com.ina.transaction.model.PaymentRequest;
import com.ina.transaction.model.PaymentResponse;
import com.ina.transaction.repository.TransactionRepository;
import com.ina.transaction.service.CommonRepositoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.HttpClientErrorException;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.ina.constants.AppConstants.*;

@Slf4j
public class CommonUtils {

    private CommonUtils() {

    }

    public static TransactionDeviceActivity createTransactionDeviceActivity(ExecuteTransactionRequest request, String requestType) {
        return TransactionDeviceActivity.builder()
                .deviceId(request.getDeviceMetadata().getDeviceId())
                .requestId(request.getApiInContext().getInputRefId())
                .requestType(requestType)
                .reqDateTime(LocalDateTime.now())
                .build();
    }

    public static PaymentResponseDto callApiToSendPaymentRequest(PaymentRequestDto paymentRequestDto, String baseURl,
                                                                 HttpConnectionManager connectionManager,
                                                                 ObjectMapper objectMapper,
                                                                 String inputRefId)  {
        Object object = null;
        PaymentRequest paymentRequest = PaymentReqResMapper.INSTANCE.dtoToPaymentRequestMode(paymentRequestDto);
        paymentRequest.setMsgType(paymentRequestDto.getMsgType());
        try {

            log.info("Final Payment request Object sending to aquirer : {} ", paymentRequest);
            ClientService<PaymentRequest, Object> clientService = new ClientService<>(
                    connectionManager, baseURl, "", "v1", null);
            log.info("request from POS Terminal : {}", paymentRequest);
            object = clientService.process(paymentRequest, Object.class);
        } catch(HttpClientErrorException httpClientErrorException) {
            throw new IPISOException(inputRefId, httpClientErrorException.getStatusCode().toString(),
                    extractMessageFromError(httpClientErrorException.getStatusCode().toString()),
                    httpClientErrorException.getMessage(),
                    httpClientErrorException);
        }
        Map<String, String> map = new ObjectMapper().convertValue(object, new TypeReference<Map<String, String>>() {});
        PaymentResponse paymentResponse =  objectMapper.convertValue(map, PaymentResponse.class);
        return PaymentReqResMapper.INSTANCE.modelToPaymentResponseDto(paymentResponse);
    }

    public static String extractMessageFromError(String message) {

        String errorMessage = "";

        // Regex to find F046 value
        Pattern pattern = Pattern.compile("\\\\\"F046\\\\\":\\\\\"(.*?)\\\\\"");
        Matcher matcher = pattern.matcher(message);

        if (matcher.find()) {
            errorMessage = matcher.group(1);
        } else {
            errorMessage = "No Response in f046Value";
        }
        return errorMessage;
    }

    public static TransactionData extractTransactionDataToEntity(ExecuteTransactionRequest request,
                                                                 TransactionPaymentProcessorWithMidAndTid transactionPaymentProcessorWithMidAndTid,
                                                                 String reversalStatus, String requestType, TransactionPaymentProcessor transactionPaymentProcessor) {
        TransactionData transactionData = TransactionJSONToTxnEntity.INSTANCE.transactionDataToTxnEntity(request.getPaymentRequestDto());
        transactionData.setDeviceId(request.getDeviceMetadata().getDeviceId());

        transactionData.setPpId(transactionPaymentProcessor.getPpId());
        transactionData.setPpMid(transactionPaymentProcessorWithMidAndTid != null ?
                transactionPaymentProcessorWithMidAndTid.getId().getPpMid() : request.getPaymentRequestDto().getF042());
        transactionData.setPpTid(transactionPaymentProcessorWithMidAndTid != null ?
                transactionPaymentProcessorWithMidAndTid.getId().getPpTid() : request.getPaymentRequestDto().getF041());
        transactionData.setReverseStatus(reversalStatus);
        transactionData.setTransactionStatus(PENDING);
        transactionData.setTransType(requestType);
        transactionData.setCloudTransactionId(request.getCloudTransactionId());
        return transactionData;
    }

    public static TransactionData updateResponseDetailsInTxnTable(PaymentResponseDto paymentResponseDto, TransactionData transactionData) {

        transactionData.setPpResponseCode(paymentResponseDto.getF039());

        if (paymentResponseDto.getF039().equals(APPROVED_CODE)) {
            transactionData.setTransactionStatus(APPROVED);
            transactionData.setPpTxnRrn(paymentResponseDto.getF037());
            transactionData.setPpAuthCode(paymentResponseDto.getF038());
            transactionData.setAccLast4(getAccLast4(paymentResponseDto));
        } else if (paymentResponseDto.getF039().trim().isEmpty() || TIMEOUT_RESPONSE_CODE.equals(paymentResponseDto.getF039())) {
            transactionData.setTransactionStatus(TIME_OUT);
        } else {
            transactionData.setTransactionStatus(DECLINED);
        }
        return transactionData;
    }

    public static String getAccLast4(PaymentResponseDto paymentResponseDto) {
        Pattern pattern = Pattern.compile("x+\\d+");
        Matcher matcher = pattern.matcher(paymentResponseDto.getF058());
        if(matcher.find()){
            return matcher.group();
        }
        else{
            return "";
        }
    }

    public static ExecuteTransactionResponse buildTransactionResponse(ExecuteTransactionRequest request, PaymentResponseDto paymentResponseDto, InaPayMessages messages) {
        ExecuteTransactionResponse executeTransactionResponse = new ExecuteTransactionResponse();
        executeTransactionResponse.setPaymentResponseDto(paymentResponseDto);
        ApiOutContext apiOutContext = new ApiOutContext();

        if (APPROVED_CODE.equals(paymentResponseDto.getF039())) {
            apiOutContext.setCode(AppErrorConstants.SUCCESS_CODE);
            apiOutContext.setMessage(messages.get(AppErrorConstants.SUCCESS_CODE));
        } else {
            apiOutContext.setCode(paymentResponseDto.getF039());
            apiOutContext.setMessage(paymentResponseDto.getF046());
        }

        apiOutContext.setOutputRefId(request.getApiInContext().getInputRefId());
        apiOutContext.setTimeStamp(request.getApiInContext().getTimeStamp());
        executeTransactionResponse.setApiOutContext(apiOutContext);
        return executeTransactionResponse;
    }

    public static String getTimesAndZone() {
        ZonedDateTime currentDateTime = ZonedDateTime.now(ZoneId.systemDefault());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(AppConstants.DATE_FORMAT);
        return currentDateTime.format(formatter);
    }

    public static Timestamp convertToTimestamp(String f013, String f012) {
        if (f013 != null && f012 != null) {
            int currentYear = java.time.LocalDate.now().getYear();
            String dateTimeStr = currentYear + "-" + f013.substring(0, 2) + "-" + f013.substring(2) + "T" +
                    f012.substring(0, 2) + ":" + f012.substring(2, 4) + ":" + f012.substring(4) + ".000Z";
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(AppConstants.DATE_FORMAT);
            LocalDateTime localDateTime = LocalDateTime.parse(dateTimeStr, formatter);
            return Timestamp.valueOf(localDateTime);
        }
        return null;
    }

    public static Timestamp getCurrentTimeStamp() {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.systemDefault());
        String formattedDate = zonedDateTime.format(DateTimeFormatter.ofPattern(AppConstants.DATE_FORMAT));
        return convertStringToTimeStamp(formattedDate);
    }

    public static Timestamp convertStringToTimeStamp(String date) {
        if (date != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(AppConstants.DATE_FORMAT);
            LocalDateTime localDateTime = LocalDateTime.parse(date, formatter);
            return Timestamp.valueOf(localDateTime);
        }
        return null;
    }

    public static String getTodayDateWithYear() {
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyMMdd");
        return currentDate.format(formatter);
    }

    public static ExecuteTransactionResponse commonExecuteTransResponse(ExecuteTransactionRequest request,
                                                                        CommonRepositoryService commonRepositoryService,
                                                                        HttpConnectionManager httpConnectionManager,
                                                                        ObjectMapper objectMapper,
                                                                        InaPayMessages messages,
                                                                        TransactionRepository transactionRepository,
                                                                        String transType) {

        log.info("fetch payment processor details {}", request.getAcquirerId());
        TransactionPaymentProcessor transactionPaymentProcessor = commonRepositoryService.fetchTransactionPaymentProcessor(
                request.getAcquirerId(), request.getApiInContext().getInputRefId());

        log.info("fetch payment processor mid tid {}", request.getAcquirerId());
        TransactionPaymentProcessorWithMidAndTid transactionPaymentProcessorWithMidAndTid = commonRepositoryService
                .fetchTransactionPaymentProcessorWithMidAndTid(transactionPaymentProcessor.getId());

        log.info("{} extract request data into transaction entity", transType);
        TransactionData transactionData = CommonUtils.extractTransactionDataToEntity(
                request, transactionPaymentProcessorWithMidAndTid, ReversalStatus.N.name(), transType,
                transactionPaymentProcessor);
        log.info("save transaction details before transaction {} {}", transactionData, transType);
        commonRepositoryService.saveTransaction(transactionData, request.getApiInContext().getInputRefId());

        if(List.of(RequestType.PRE_AUTH.name(), RequestType.REFUND.name()).contains(transType)) {

            if (Objects.nonNull(request.getPaymentRequestDto().getF036()) || Objects.nonNull(request.getPaymentRequestDto().getF053())) {
                commonRepositoryService.dataAndPinTranslation(request);
            }
        }

        log.info("call processor api");
        PaymentResponseDto paymentResponseDto = CommonUtils.callApiToSendPaymentRequest(request.getPaymentRequestDto(),
                transactionPaymentProcessor.getPpBaseUrl(), httpConnectionManager, objectMapper, request.getApiInContext().getInputRefId());

        log.info("save PreAuth transaction details after transactions {}", transactionData);
        TransactionData txnData = CommonUtils.updateResponseDetailsInTxnTable(paymentResponseDto, transactionData);
        transactionRepository.updateSaleTransactionDetails(txnData.getPpResponseCode(), txnData.getTransactionStatus(), txnData.getPpTxnRrn(), txnData.getPpAuthCode(),
                txnData.getStanNo(), txnData.getTid(), txnData.getMid(), txnData.getAccLast4());

        log.info("PreAuth transaction completed successfully {}", transactionData);
        return CommonUtils.buildTransactionResponse(request, paymentResponseDto, messages);
    }

    public static Long convertTxnAmountDoubleToLong(TransactionData transactionData){
        Double amount = transactionData.getTxnAmount() * 100;
        return amount.longValue();
    }

}
