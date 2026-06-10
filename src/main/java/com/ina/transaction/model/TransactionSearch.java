package com.ina.transaction.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ina.common.model.CommonRequest;
import lombok.*;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionSearch extends CommonRequest {

    private String transactionNR;
    private String transType;
    private String transactionStatus;
    private String ppTxnRrn;
    private String startDate;
    private String endDate;
    private String sortBy;
    private String tid;
    private String mid;
    private String deviceId;
    private String batchNo;
    private Integer page;
    private Integer size;

}
