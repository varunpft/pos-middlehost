package com.ina.transaction.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.response.message.InaPayMessages;
import com.ina.common.validator.CommonValidator;
import com.ina.json.validator.JSONValidator;
import com.ina.transaction.enums.RequestType;
import com.ina.transaction.model.ExecuteTransactionRequest;
import com.ina.transaction.model.ExecuteTransactionResponse;
import com.ina.transaction.repository.TransactionRepository;
import com.ina.transaction.utils.CommonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class PreAuthCompletionTransactionService extends CommonValidator<ExecuteTransactionRequest> {

    JSONValidator jsonValidator;

    ObjectMapper objectMapper;

    TransactionRepository transactionRepository;

    HttpConnectionManager connectionManager;

    CommonRepositoryService commonRepositoryService;

    @Autowired
    protected PreAuthCompletionTransactionService(InaPayMessages messages,
                                                  JSONValidator jsonValidator,
                                                  ObjectMapper objectMapper,
                                                  TransactionRepository transactionRepository,
                                                  HttpConnectionManager httpConnectionManager,
                                                  CommonRepositoryService commonRepositoryService) {
        super(messages);
        this.jsonValidator = jsonValidator;
        this.objectMapper = objectMapper;
        this.transactionRepository = transactionRepository;
        this.connectionManager = httpConnectionManager;
        this.commonRepositoryService = commonRepositoryService;
    }

    /**
     * It will execute pew auth completion transaction and save details
     *
     * @param request executeTransactionRequest
     * @return executeTransactionResponse
     */
    public ExecuteTransactionResponse executeTransaction(ExecuteTransactionRequest request) {

        log.info("started executing sale transaction");
        evaluate(request);
        return CommonUtils.commonExecuteTransResponse(request, commonRepositoryService, connectionManager,
                objectMapper, messages, transactionRepository, RequestType.PRE_AUTH_COMPLETION.name());
    }

    @Override
    public void evaluate(ExecuteTransactionRequest executeTransactionRequest) throws CommonValidationException {
        jsonValidator.validate(executeTransactionRequest);
    }

}
