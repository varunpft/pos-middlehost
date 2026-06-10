package com.ina.constants;

public class AppErrorConstants {

    private AppErrorConstants(){}

    public static final String SUCCESS_CODE = "0000";

    public static final String ERROR_INVALID_REQUEST = "1000";

    public static final String ERROR_BAD_REQUEST = "0404";

    //sale transaction errors
    public static final String INVALID_ACQUIRER_ID = "1001";
    public static final String INVALID_DEVICE_ID = "1002";
    public static final String INVALID_PROCESSING_CODE = "0003";
    public static final String INVALID_AMOUNT = "2013";
    public static final String INVALID_STAN = "0011";
    public static final String INVALID_POS_ENTRY_CODE = "0022";
    public static final String INVALID_POS_CONDITION_CODE = "0025";
    public static final String INVALID_TRACK = "20X1";
    public static final String INVALID_TERMINAL_ID = "0041";
    public static final String INVALID_CARD_ACCEPTOR_ID = "0042";
    public static final String INVALID_ENCRYPTION_ID = "0047";
    public static final String INVALID_BATCH_NUMBER = "0057";
    public static final String INVALID_INVOICE_NUMBER = "0062";
    public static final String MANDATORY_TRACK2_KSN = "0036";
    public static final String INVALID_TRACK2_KSN_LENGTH = "0136";
    public static final String MANDATORY_PIN_KSN = "0052";
    public static final String MANDATORY_ADDITIONAL_AMOUNTS = "0054";
    public static final String MANDATORY_EMV_DATA = "0055";
    //Terminal Pin entry not supported
    public static final String TERMINAL_PIN_ENTRY_NOT_SUPPORTED = "1052";
    public static final String INVALID_TRANSACTION_REQUEST = "1003";
    public static final String INVALID_MSG_TYPE = "1004";
    public static final String INVALID_LENGTH_PIN_KSN = "0152";
    public static final String INVALID_RETRIEVAL_REFERENCE_NR = "0037";
    public static final String INVALID_AUTHORIZATION_CODE = "0038";
    public static final String INVALID_RESPONSE_CODE = "0039";
    public static final String INVALID_TIME_TRANSACTION = "0012";
    public static final String INVALID_DATE_TRANSACTION = "0013";
    public static final String TRANSACTION_ALREADY_VOIDED = "1013";
    public static final String INVALID_PRIMARY_ACCOUNT_NUMBER = "0002";
    public static final String INVALID_EXPIRATION_DATE = "0014";
    public static final String INVALID_NETWORK_INTERNATIONAL_ID = "0024";
    public static final String INVALID_NO_PIN_ENTRY_CAPABILITY = "2052";
    public static final String INVALID_PP_NAME= "1101";
    public static final String INVALID_ACQUIRER_NAME_ALREADY_EXISTS="1104";


    public static final String INVALID_SALE_COUNT = "1105";
    public static final String INVALID_SALE_TOTAL = "1106";
    public static final String INVALID_VOID_COUNT = "1107";
    public static final String INVALID_VOID_TOTAL = "1108";
    public static final String INVALID_REFUND_COUNT = "1109";
    public static final String INVALID_REFUND_TOTAL = "1110";
    public static final String INVALID_TERMINAL_DETAILS_ALREADY_EXISTS = "1113";
    public static final String INVALID_NO_TRANSACTION_RECORD_FOUND = "1114";
    public static final String INVALID_TERMINAL_ACTIVITY = "1115";
    public static final String INVALID_TERMINAL_DETAILS_NOT_FOUND = "1116";
    public static final String INVALID_BATCH_NO_SHOULD_BE_SYNC = "1118";
    public static final String INVALID_PRIVATE_FIELD_63 = "0063";
    public static final String INVALID_ATTRIBUTE = "1119";
    public static final String INVALID_UNPACK_ERROR = "Invalid Error Unpack";
    public static final String INVALID_PACK_ERROR = "Invalid Error Pack";
    public static final String INVALID_TERMINAL_DETAILS_DELETED = "1120";

    public static final String PIN_DATA_DECRYPTION_FAILED = "1122";

    public static final String TRACk_2_DATA_ENCRYPTION_FAILED = "1123";

    public static final String ZPK_KEY_IS_NOT_EXISTED = "1124";

    public static final String ZEK_KEY_IS_NOT_EXISTED = "1125";

    public static final String DATA_AND_PIN_TRANSLATION_FAILED = "1126";

    public static final String BDK_KEY_IS_NOT_EXISTED = "1127";

    public static final String IPEK_DATA_GENERATION_FAILED = "1128";

    public static final String DATA_DECRYPTION_FAILED = "1129";

    public static final String ACQUIRER_KEY_INJECTION_SUCCESS = "1130";
    public static final String ACQUIRER_KEY_INJECTION_FAILED = "1131";
    public static final String GET_SERVER_KEYS_SUCCESS = "1132";
    public static final String SERVER_KEY_NOT_EXISTED = "1133";
    public static final String SERVER_KEYS_GENERATION_SUCCESS = "1134";
    public static final String SERVER_KEY_GENERATION_FAILED = "1135";
}