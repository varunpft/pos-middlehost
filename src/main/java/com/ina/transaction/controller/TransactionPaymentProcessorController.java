package com.ina.transaction.controller;

import com.ina.common.model.CommonResponse;
import com.ina.transaction.dto.TransactionPaymentProcessorDto;
import com.ina.transaction.dto.TxnPaymentProcessorDto;
import com.ina.transaction.model.TransactionPaymentProcessorResponse;
import com.ina.transaction.service.TransactionPaymentProcessorService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.ina.constants.ApiEndpoints.*;

@RestController
@RequestMapping(value = SERVER_CONTEXT_FOR_TRANSACTION + API + ACQUIRER,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class TransactionPaymentProcessorController {

    private final TransactionPaymentProcessorService transactionPaymentProcessorService;

    @Autowired
    public TransactionPaymentProcessorController(TransactionPaymentProcessorService transactionPaymentProcessorService) {
        this.transactionPaymentProcessorService = transactionPaymentProcessorService;
    }

    @PostMapping(CREATE)
    public TransactionPaymentProcessorResponse saveAcquirerDetails(@RequestBody @Valid TransactionPaymentProcessorDto transactionPaymentProcessorDto) {
        return transactionPaymentProcessorService.saveAcquirerDetails(transactionPaymentProcessorDto);
    }

    @PostMapping(UPDATE)
    public TransactionPaymentProcessorResponse updateAcquirerDetails(@RequestBody @Valid TransactionPaymentProcessorDto transactionPaymentProcessorDto) {
        return transactionPaymentProcessorService.updateAcquirerDetails(transactionPaymentProcessorDto);
    }

    @PostMapping(DELETE)
    public CommonResponse deleteAcquirerDetails(@RequestBody @Valid TxnPaymentProcessorDto transactionPaymentProcessorDto) {
        return transactionPaymentProcessorService.deleteAcquirerDetails(transactionPaymentProcessorDto);
    }

}