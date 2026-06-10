package com.ina.transaction.enums;

import java.util.Arrays;
import java.util.Optional;

public enum Settlement {
    O("Open"), S("Settled"), E("Extracted");

    private final String code;

    Settlement(String code) {
        this.code = code;
    }

    public String getCode() {
        return this.code;
    }

    public static Settlement value(String code) {
        Optional<Settlement> acquirerStatus = Arrays.stream(values()).filter(acquirerSta -> acquirerSta.getCode().equals(code)).findFirst();
        return acquirerStatus.orElse(null);
    }
}
