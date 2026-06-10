package com.ina.transaction.model;

import com.ina.transaction.entity.TransactionData;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class TransactionSearchResponseDto{

    private  List<TransactionData> transactionDataList;

    private Integer totalCount;

}
