package com.ina.iso.mapper;

import com.ina.iso.model.TransactionData;
import com.ina.transaction.dto.PaymentRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ISOJSONToTransactionAccountDataMapper {

    ISOJSONToTransactionAccountDataMapper INSTANCE = Mappers.getMapper(ISOJSONToTransactionAccountDataMapper.class);

    @Mapping(source = "f004", target = "totalAmount")
    @Mapping(source = "f011", target = "systemTraceNumber")
    @Mapping(source = "f022", target = "posEntryMode")
    @Mapping(source = "f024", target = "networkIntId")
    @Mapping(source = "f041", target = "terminalId")
    @Mapping(source = "f042", target = "merchantId")
    @Mapping(source = "f002", target = "account.number")
    @Mapping(source = "f014", target = "account.expiryMMYY")
    @Mapping(source = "f035", target = "account.track2")
    TransactionData isoJsonToMerchantTransactionData(PaymentRequestDto paymentRequest);
}