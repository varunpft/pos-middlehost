package com.ina.transaction.controller;

import com.ina.transaction.dto.TxnDeviceProfileDto;
import com.ina.transaction.model.TxnDeviceProfileResponse;
import com.ina.transaction.service.TxnDeviceProfileService;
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
@RequestMapping(value = SERVER_CONTEXT_FOR_TRANSACTION + API + DEVICE_PROFILE,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class TxnDeviceProfileController {

    TxnDeviceProfileService txnDeviceProfileService;

    @Autowired
    public TxnDeviceProfileController(TxnDeviceProfileService txnDeviceProfileService) {
        this.txnDeviceProfileService = txnDeviceProfileService;
    }

    @PostMapping(CREATE)
    public TxnDeviceProfileResponse saveOrUpdateTxnDeviceProfile(@RequestBody @Valid TxnDeviceProfileDto txnDeviceProfileDto) {
        return txnDeviceProfileService.saveOrUpdateTxnDeviceProfileResponse(txnDeviceProfileDto);
    }

}
