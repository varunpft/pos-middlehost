package com.ina.transaction.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetTxnStatusResponse {

    private String responseCode;

    private String responseMessage;

    private String cloudTransactionReferenceId;

    private GetTxnStatusNestedResponse transactionData;
}
