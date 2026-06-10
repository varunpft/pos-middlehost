package com.ina.transaction.service;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Getter
public class TransactionServiceFacade {

    private final SaleTransactionService saleTransactionService;
    private final VoidTransactionService voidTransactionService;
    private final RefundTransactionService refundTransactionService;
    private final PreAuthTransactionService preAuthTransactionService;
    private final PreAuthCompletionTransactionService preAuthCompletionTransactionService;

    @Autowired
    public TransactionServiceFacade(SaleTransactionService saleTransactionService,
                                    VoidTransactionService voidTransactionService,
                                    RefundTransactionService refundTransactionService,
                                    PreAuthTransactionService preAuthTransactionService,
                                    PreAuthCompletionTransactionService preAuthCompletionTransactionService) {
        this.saleTransactionService = saleTransactionService;
        this.voidTransactionService = voidTransactionService;
        this.refundTransactionService = refundTransactionService;
        this.preAuthTransactionService = preAuthTransactionService;
        this.preAuthCompletionTransactionService = preAuthCompletionTransactionService;
    }
}