package com.ina.constants;

public class ApiEndpoints {

    private ApiEndpoints(){}

    public static final String SERVER_CONTEXT_FOR_TRANSACTION = "txn";
    public static final String SERVER_CONTEXT_FOR_KEYS = "/key";
    public static final String API = "/api";
    public static final String VERSION = "/v1";
    public static final String GET_TRANSPORT_KEYS = "/getTransportKeys";
    public static final String GET_TRANSLATION_KEYS = "/getTranslationKeys";
    public static final String EXECUTE_TRANSACTIONS = "/executeTransactions";

    public static final String GENERATE_SERVER_KEY = "/generateServerKey";
    public static final String INJECT_ACQUIRER_KEY = "/injectAcquirerKey";
    public static final String GET_SERVER_KEYS = "/getServerKeys";

    public static final String SEARCH_TRANSACTION = "/search";
    public static final String CREATE = "/create";
    public static final String ACQUIRER = "/acquirer";
    public static final String UPDATE = "/update";
    public static final String DEVICE_PROFILE = "/device/profile";
    public static final String DELETE = "/delete";
    public static final String GET_STATUS = "/getTxnStatus";
    public static final String INITIATE_PAYMENT = "/initiatePayment";
    public static final String CALL_BACK_URL = "/callbackURL";
    public static final String CHECK_ORDER_STATUS = "/checkOrderStatus";
    public static final String UPI = "/upi";
}
