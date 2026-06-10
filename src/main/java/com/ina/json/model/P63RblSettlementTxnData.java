package com.ina.json.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class P63RblSettlementTxnData {

    private Integer saleCount;
    private Long saleTotal;
    private Integer voidCount;
    private Long voidTotal;
    private Integer refundCount;
    private Long refundTotal;
}
