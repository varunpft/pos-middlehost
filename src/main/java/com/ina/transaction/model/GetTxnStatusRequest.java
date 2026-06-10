package com.ina.transaction.model;

import com.ina.common.model.Request;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GetTxnStatusRequest extends Request {

    private String cloudTransactionId;

}
