package com.ina.transaction.service;


import com.ina.common.connector.ClientService;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.crypto.config.PropertyConfig;
import com.ina.common.crypto.repository.ServerKeyRepository;
import com.ina.common.response.message.InaPayMessages;
import com.ina.transaction.dto.keys.*;
import com.ina.transaction.entity.TransactionKsnCounter;
import com.ina.transaction.repository.TransactionKsnCounterRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import static com.ina.common.constants.AppConstants.CRYPTO;
import static com.ina.common.constants.AppConstants.HSM_VARIABLE;
import static com.ina.common.crypto.util.CryptoUtils.certHandlerException;
import static com.ina.constants.AppErrorConstants.*;
import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Slf4j
@Service("mhDataAndPinTranslationService")
public class DataAndPinTranslationService {

    HttpConnectionManager connectionManager;

    PropertyConfig propertyConfig;

    InaPayMessages messages;

    ServerKeyRepository serverKeyRepository;

    TransactionKsnCounterRepository transactionKsnCounterRepository;

    @Autowired
    public DataAndPinTranslationService(PropertyConfig propertyConfig,
                                        InaPayMessages messages,
                                        ServerKeyRepository serverKeyRepository,
                                        HttpConnectionManager connectionManager,
                                        TransactionKsnCounterRepository transactionKsnCounterRepository) {
        this.propertyConfig = propertyConfig;
        this.messages = messages;
        this.serverKeyRepository = serverKeyRepository;
        this.connectionManager = connectionManager;
        this.transactionKsnCounterRepository = transactionKsnCounterRepository;
    }

    public DataAndPinTranslationResponse dataTranslation(DataAndPinTranslationRequest request, String inputReferenceId) {
        log.info("Started data and pin translation....!");

        DataAndPinTranslationResponse response;
        try {
            response = new DataAndPinTranslationResponse();

            String serverBDK = getServerBDKLmkKey();

            log.info("Server BDK from DB : {}", serverBDK);

            Track2DataIPEKResponse dataIPEKResponse = deriveSessionKey(request.getTrack2Ksn(), inputReferenceId, serverBDK);

            log.info("Derived data iPEK data : {}", dataIPEKResponse);

            Track2DataDecryptionResponse decryptedTrack2Data = decryptTrack2Data(request, inputReferenceId, dataIPEKResponse);

            log.info("Decrypted Track2 data : {}", decryptedTrack2Data);

            String asciiData = convertHexaDecimalToAsciiString(decryptedTrack2Data.getMsg());
            log.info("ascii data : {}", asciiData);
            String panData = getCardNumber(asciiData);

            String ksnCounter = getKsnCounter(request);


            PinTranslationResponse pinTranslationResponse;
            if (StringUtils.isNotBlank(request.getPinBlock())) {
                pinTranslationResponse = pinTranslation(request, panData, inputReferenceId, ksnCounter, serverBDK);

                log.info("Translated Pin data : {}", pinTranslationResponse);
                response.setTranslatedPinData(pinTranslationResponse.getDestinationPinBlock());
            }

            Track2DataEncryptionResponse track2DataEncryptionResponse = encryptTrack2Data(request, asciiData, inputReferenceId, ksnCounter);

            response.setEncryptedTrack2Data(track2DataEncryptionResponse.getEncryptionMsg());

            response.setKsnCounter(ksnCounter);

            log.info("Encrypted Track data and translated pin data : {}", response);
        } catch (Exception e) {
            log.info("exception occurred while doing data and pin translation......!");
            throw certHandlerException(inputReferenceId,
                    DATA_AND_PIN_TRANSLATION_FAILED, messages.get(DATA_AND_PIN_TRANSLATION_FAILED));
        }

        return response;
    }

    private String getKsnCounter(DataAndPinTranslationRequest request) {
        log.info("Generate KSN value.....!");
        PropertyConfig.KSNCounterDetails ksnCounterDetails = propertyConfig.getKsnCounterDetails();

        String incrementedKsnCounter = getIncrementedKsnCounter(request);
        String ksnWithCounter = ksnCounterDetails.getVendorId()
                + request.getTid()
                + ksnCounterDetails.getKsnPrefix()
                + incrementedKsnCounter;

        TransactionKsnCounter existingTransactionCounter = transactionKsnCounterRepository
                .fetchTransactionKsnCounter(request.getDeviceId(), request.getTid(), request.getMid());

        updateTransactionCounterIntoDB(request, existingTransactionCounter, incrementedKsnCounter);
        return ksnWithCounter;


    }

    private String getIncrementedKsnCounter(DataAndPinTranslationRequest request) {
        log.info("Incrementing KSN counter before each transaction.....!");
        TransactionKsnCounter existingTransactionCounter = transactionKsnCounterRepository
                .fetchTransactionKsnCounter(request.getDeviceId(), request.getTid(), request.getMid());

        int nextCounterValue;
        if (nonNull(existingTransactionCounter)
                && isNotBlank(existingTransactionCounter.getKsnCounter())
                && existingTransactionCounter.getKsnCounter().matches("A\\d{5}")) {
            // Strip 'A'
            int currentValue = Integer.parseInt(existingTransactionCounter
                    .getKsnCounter().substring(1));

            nextCounterValue = currentValue + 1;

        } else {
            // Start from A000001
            nextCounterValue = 1;
        }

        log.info("incremented counter: {}", String.format("A%05d", nextCounterValue));

        return String.format("A%05d", nextCounterValue);
    }

    private void updateTransactionCounterIntoDB(DataAndPinTranslationRequest request,
                                                TransactionKsnCounter existingTransactionCounter, String incrementedKsnCounter) {
        log.info("Update KSN info to DB...!");
        if (nonNull(existingTransactionCounter)
                && isNotBlank(existingTransactionCounter.getKsnCounter())) {
            transactionKsnCounterRepository
                    .updateKsnCounter(incrementedKsnCounter, request.getDeviceId(), request.getTid(), request.getMid());
        } else {
            TransactionKsnCounter transactionKsnCounter = new TransactionKsnCounter();
            transactionKsnCounter.setTid(request.getTid());
            transactionKsnCounter.setMid(request.getMid());
            transactionKsnCounter.setDeviceId(request.getDeviceId());
            transactionKsnCounter.setKsnCounter(incrementedKsnCounter);
            transactionKsnCounter.setEntryDate(LocalDateTime.now());
            transactionKsnCounter.setEnteredBy("SYSTEM");
            transactionKsnCounterRepository.save(transactionKsnCounter);
        }
    }

    public PinTranslationResponse pinTranslation(DataAndPinTranslationRequest request, String cardData, String inputReferenceId, String ksnCounter, String serverBDK) {

        if (StringUtils.isNotBlank(serverBDK)) {

            String zpkLmkKey = getZonalLmkKey(request.getAcquireId(), "ZPK_LMK");

            if (StringUtils.isNotBlank(zpkLmkKey)) {

                PinTranslationRequest pinTranslationRequest = PinTranslationRequest.builder()
                        .keyLmk(serverBDK)
                        .ksn(request.getPinKsn())
                        .srcPinBlock(request.getPinBlock())
                        .destinationKey(convertZPKToBase64UrlEncodedString(zpkLmkKey))
                        .pan(cardData)
                        .destinationKSN(ksnCounter)
                        .build();

                return callApiToDecryptPinData(pinTranslationRequest, inputReferenceId);
            } else {
                throw certHandlerException(inputReferenceId, ZPK_KEY_IS_NOT_EXISTED, messages.get(ZPK_KEY_IS_NOT_EXISTED));
            }
        } else {
            throw certHandlerException(inputReferenceId, BDK_KEY_IS_NOT_EXISTED, messages.get(BDK_KEY_IS_NOT_EXISTED));
        }

    }

    public Track2DataEncryptionResponse encryptTrack2Data(DataAndPinTranslationRequest request,
                                                          String decryptedTrac2DataInAsciiFormat, String inputReferenceId, String ksnCounter) {

        log.info("Started encrypting Track 2 Data........!");

        // Get Data encryption BDK key
        String zekLmk = getZonalLmkKey(request.getAcquireId(), "ZEK_LMK");

        if (StringUtils.isNotBlank(zekLmk)) {

            String decryptedTrac2DataAfterRemovalOfSpecialCharacters =
                    decryptedTrac2DataInAsciiFormat.replaceAll("[F[^a-zA-Z0-9=]]", "");
            log.info("Cleaned String: {}", decryptedTrac2DataAfterRemovalOfSpecialCharacters);

            String paddedFsAtLastToMakeMultiplesOf16 = padFsAtLastToMultipleOf16(decryptedTrac2DataAfterRemovalOfSpecialCharacters);
            log.info("F's Padded String to make multiples of 16: {}", paddedFsAtLastToMakeMultiplesOf16);

            // Convert data encrypt BDK key to base64 url encoded string
            String base64UrlEncodedZekLmk = convertZPKToBase64UrlEncodedString(zekLmk);

            Track2DataEncryptionRequest track2DataEncryptionRequest = Track2DataEncryptionRequest.builder()
                    .keyLmk(base64UrlEncodedZekLmk)
                    .encryptionMode("CBC")
                    .ksn(ksnCounter)
                    .msg(onlyReplacedAndConvertedTrack2Data(paddedFsAtLastToMakeMultiplesOf16))
                    .algo("TDES")
                    .iv("0000000000000000")
                    .build();

            return callApiToEncryptTrack2Data(track2DataEncryptionRequest, inputReferenceId);
        } else {
            throw certHandlerException(inputReferenceId, ZEK_KEY_IS_NOT_EXISTED, messages.get(ZEK_KEY_IS_NOT_EXISTED));
        }

    }

    private Track2DataEncryptionResponse callApiToEncryptTrack2Data(Track2DataEncryptionRequest transportKeyRequest, String inputReferenceId) {
        try {
            ClientService<Track2DataEncryptionRequest, Track2DataEncryptionResponse> clientService = encryptTrack2DataWithAcquirerKey(inputReferenceId);
            log.info("Request for crypto service to encrypt the decrypt track 2 data: {}", transportKeyRequest.toString());
            // Calling Api and getting response
            return clientService.process(transportKeyRequest, Track2DataEncryptionResponse.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId, TRACk_2_DATA_ENCRYPTION_FAILED, messages.get(TRACk_2_DATA_ENCRYPTION_FAILED));
        }
    }

    private ClientService<Track2DataEncryptionRequest, Track2DataEncryptionResponse> encryptTrack2DataWithAcquirerKey(String inputReferenceId) {
        Map<String, String> headers = new HashMap<>();
        headers.put("inputRefId", inputReferenceId);

        // Prepare client service connection
        return new ClientService<>(
                connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(),
                propertyConfig.getCryptoConfig().getPathToEncryptData()
                        + HSM_VARIABLE
                        + propertyConfig.getCryptoConfig().getHsmName(), CRYPTO, headers);
    }

    private Track2DataDecryptionResponse decryptTrack2Data(DataAndPinTranslationRequest request, String inputReferenceId, Track2DataIPEKResponse dataIPEKResponse) {
        Track2DataDecryptionRequest track2DataDecryptionRequest = Track2DataDecryptionRequest.builder()
                .keyLmk(dataIPEKResponse.getIPEKLmk())
                .iv("00000000000000000000000000000000")
                .encryptionMode("CBC")
                .encryptionMsg(request.getTrack2Data())
                .algo("A128")
                .build();

        return callApiToDecryptData(track2DataDecryptionRequest, inputReferenceId);
    }

    private Track2DataIPEKResponse deriveSessionKey(String track2Ksn, String inputReferenceId, String serverBDK) {

        log.info("Generate Session key....!");

        Track2DataIPEKDeriveRequest deriveDataIPEKRequest = Track2DataIPEKDeriveRequest.builder()
                .bdkLMK(serverBDK)
                .iKSN(track2Ksn)
                .useMode("ENCR")
                .algo("A128")
                .build();

        return callApiToGenerateIPEKData(deriveDataIPEKRequest, inputReferenceId);
    }

    private Track2DataDecryptionResponse callApiToDecryptData(Track2DataDecryptionRequest transportKeyRequest, String inputReferenceId) {
        try {
            ClientService<Track2DataDecryptionRequest, Track2DataDecryptionResponse> clientService = decryptTrack2DataBySessionKey(inputReferenceId);
            log.info("Request for pki service to decrypt the data: {}", transportKeyRequest.toString());
            // Calling Api and getting response
            return clientService.process(transportKeyRequest, Track2DataDecryptionResponse.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId, DATA_DECRYPTION_FAILED, messages.get(DATA_DECRYPTION_FAILED));
        }
    }

    private ClientService<Track2DataDecryptionRequest, Track2DataDecryptionResponse> decryptTrack2DataBySessionKey(String inputReferenceId) {
        Map<String, String> headers = new HashMap<>();
        headers.put("inputRefId", inputReferenceId);

        // Prepare client service connection
        return new ClientService<>(
                connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(),
                propertyConfig.getCryptoConfig().getPathToDecryptData()
                        + HSM_VARIABLE
                        + propertyConfig.getCryptoConfig().getHsmName(), CRYPTO, headers);
    }

    private Track2DataIPEKResponse callApiToGenerateIPEKData(Track2DataIPEKDeriveRequest deriveDataIPEKRequest, String inputReferenceId) {
        try {
            ClientService<Track2DataIPEKDeriveRequest, Track2DataIPEKResponse> clientService = deriveSessionKeyFromHSM(inputReferenceId);

            log.info("Derive data iPEK data : {}", deriveDataIPEKRequest.toString());
            // Calling Api and getting response
            return clientService.process(deriveDataIPEKRequest, Track2DataIPEKResponse.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId,
                    IPEK_DATA_GENERATION_FAILED, messages.get(IPEK_DATA_GENERATION_FAILED));
        }
    }

    private ClientService<Track2DataIPEKDeriveRequest, Track2DataIPEKResponse> deriveSessionKeyFromHSM(String inputReferenceId) {
        Map<String, String> headers = new HashMap<>();
        headers.put("inputRefId", inputReferenceId);
        // Prepare client service connection
        return new ClientService<>(
                connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(),
                propertyConfig.getCryptoConfig().getPathToGenerateIPEK()
                        + HSM_VARIABLE
                        + propertyConfig.getCryptoConfig().getHsmName(), CRYPTO, headers);
    }

    private PinTranslationResponse callApiToDecryptPinData(PinTranslationRequest transportKeyRequest, String inputReferenceId) {
        try {
            ClientService<PinTranslationRequest, PinTranslationResponse> clientService = translatePinWithHSM(inputReferenceId);
            log.info("Request for pki service to translate pin block: {}", transportKeyRequest.toString());
            // Calling Api and getting response
            return clientService.process(transportKeyRequest, PinTranslationResponse.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId, PIN_DATA_DECRYPTION_FAILED, messages.get(PIN_DATA_DECRYPTION_FAILED));
        }
    }

    private ClientService<PinTranslationRequest, PinTranslationResponse> translatePinWithHSM(String inputReferenceId) {
        Map<String, String> headers = new HashMap<>();
        headers.put("inputRefId", inputReferenceId);

        // Prepare client service connection
        return new ClientService<>(
                connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(),
                propertyConfig.getCryptoConfig().getPathToPinTrans()
                        + HSM_VARIABLE
                        + propertyConfig.getCryptoConfig().getHsmName(), CRYPTO, headers);
    }

    private String getServerBDKLmkKey() {
        String keyContent = serverKeyRepository
                .fetchKeyContentByKeyTypeAndKeyAlias("AES", "SERVER_BDK");
        JSONObject jsonObject = new JSONObject(keyContent);
        return jsonObject.getString("key_lmk");
    }


    private String getZonalLmkKey(String issuerId, String keyAlias) {
        String keyContent = serverKeyRepository
                .fetchKeyContentByCertIssuerIdAndKeyTypeAndKeyAlias(issuerId, "TDES", keyAlias);
        JSONObject jsonObject = new JSONObject(keyContent);
        return jsonObject.getString("key_lmk");
    }

    public String onlyReplacedAndConvertedTrack2Data(String originalTrack2Data) {

        // Step 1: Replace '=' with 'D'

        return originalTrack2Data.replace('=', 'D');
    }

    public String convertHexaDecimalToAsciiString(String hex) {
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < hex.length(); i += 2) {
            String str = hex.substring(i, i + 2);
            int value = Integer.parseInt(str, 16);
            output.append((char) value);
        }
        return output.toString();
    }

    private String convertZPKToBase64UrlEncodedString(String zpkKey) {

        log.info("Zonal key extracted from db : {}", zpkKey);
        byte[] inputBytes = zpkKey.getBytes(StandardCharsets.UTF_8);

        // Encode to Base64 URL
        String encodedZPK = Base64.getUrlEncoder().encodeToString(inputBytes);

        log.info("Base64 URL Encoded Zonal key : {}", encodedZPK);

        return encodedZPK;
    }

    public String getCardNumber(String data) {
        int dIndex = data.indexOf('=');
        if (dIndex > 0) {
            return data.substring(0, dIndex);
        } else {
            return null;
        }
    }

    public String padFsAtLastToMultipleOf16(String input) {
        int length = input.length();
        int remainder = length % 16;
        if (remainder == 0) {
            return input;
        }
        int paddingLength = 16 - remainder;
        return input + "F".repeat(paddingLength);
    }

}



