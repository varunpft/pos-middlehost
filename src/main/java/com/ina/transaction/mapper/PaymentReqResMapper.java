package com.ina.transaction.mapper;

import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.dto.PaymentResponseDto;
import com.ina.transaction.model.PaymentRequest;
import com.ina.transaction.model.PaymentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface PaymentReqResMapper {

    PaymentReqResMapper INSTANCE = Mappers.getMapper(PaymentReqResMapper.class);

    PaymentRequest dtoToPaymentRequestMode(PaymentRequestDto paymentRequestDto);

    PaymentResponseDto modelToPaymentResponseDto(PaymentResponse paymentResponse);

}
