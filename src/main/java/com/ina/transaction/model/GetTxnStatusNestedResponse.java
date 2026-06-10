package com.ina.transaction.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetTxnStatusNestedResponse {

    private String tid;

    private String mid;

    private String transactionType;

    private Double amount;

    private String batchNumber;

    private String rrn;

    private String approvalCode;

    private String invoiceNumber;

    private String cardNumber;

    private String expiryDate;

    private String cardType;

    private String acquirerId;

    private Timestamp transactionDate;


}
