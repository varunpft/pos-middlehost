package com.ina.keys.controller;

import com.ina.common.crypto.model.keys.InjectBDKRequest;
import com.ina.common.model.CommonResponse;
import com.ina.common.model.Request;
import com.ina.keys.service.BDKKeysService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.ina.constants.ApiEndpoints.*;
import static com.ina.constants.ApiEndpoints.GET_SERVER_KEYS;

@RestController
@RequestMapping(value = SERVER_CONTEXT_FOR_TRANSACTION + API + VERSION + SERVER_CONTEXT_FOR_KEYS,
		consumes = MediaType.APPLICATION_JSON_VALUE,
		produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
@RequiredArgsConstructor
public class BDKKeysController {

	private final BDKKeysService bdkKeysService;

	@PostMapping(GENERATE_SERVER_KEY)
	public CommonResponse generateServerKey(@RequestBody @Validated Request request) {
		return bdkKeysService.generateServerKey(request);
	}

	@PostMapping(INJECT_ACQUIRER_KEY)
	public CommonResponse injectAcquirerKey(@RequestBody @Validated InjectBDKRequest request) {
		return bdkKeysService.injectAcquirerKey(request);
	}

	@PostMapping(GET_SERVER_KEYS)
	public CommonResponse getServerKeys(@RequestBody @Validated Request request) {
		return bdkKeysService.fetchServerKeys(request);
	}
}
