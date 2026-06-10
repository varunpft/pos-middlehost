package com.ina.transaction.model;

import com.ina.common.model.CommonResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;

@Getter
@Setter
public class TransactionSearchResponse extends CommonResponse {

    @Serial
    private static final long serialVersionUID = 9184449811941094805L;

    private transient Object outputData;
}
