package com.ina.keys.controller;

import com.ina.keys.model.GetTranslationKeysRequest;
import com.ina.keys.model.GetTranslationKeysResponse;
import com.ina.keys.model.GetTransportKeysRequest;
import com.ina.keys.model.GetTransportKeysResponse;
import com.ina.keys.service.GetTranslationKeysService;
import com.ina.keys.service.GetTransportKeysService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.ina.constants.ApiEndpoints.*;

@RestController
@RequestMapping(value = SERVER_CONTEXT_FOR_TRANSACTION + API + VERSION + SERVER_CONTEXT_FOR_KEYS,
		consumes = MediaType.APPLICATION_JSON_VALUE,
		produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
@RequiredArgsConstructor
public class KeysController {

	private final GetTransportKeysService getTransportKeysService;

	private  final GetTranslationKeysService getTranslationKeysService;
	
	@PostMapping(GET_TRANSPORT_KEYS)
	public GetTransportKeysResponse getTransportKeys(@RequestBody @Validated GetTransportKeysRequest request) throws Exception {
		return getTransportKeysService.getTransportKeys(request);
	}

	@PostMapping(GET_TRANSLATION_KEYS)
	public GetTranslationKeysResponse getTranslationKeys(@RequestBody @Validated GetTranslationKeysRequest request) throws Exception {
		return getTranslationKeysService.getTranslationKeys(request);
	}
}
