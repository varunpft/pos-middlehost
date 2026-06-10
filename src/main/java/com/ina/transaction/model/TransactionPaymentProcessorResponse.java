package com.ina.transaction.model;

import com.ina.common.model.CommonResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionPaymentProcessorResponse extends CommonResponse {

    private transient Object outputData;
}
