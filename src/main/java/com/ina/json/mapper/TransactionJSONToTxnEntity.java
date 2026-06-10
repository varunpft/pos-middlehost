package com.ina.json.mapper;

import com.ina.constants.AppConstants;
import com.ina.transaction.dto.PaymentRequestDto;
import com.ina.transaction.entity.TransactionData;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Mapper
public interface TransactionJSONToTxnEntity {

    TransactionJSONToTxnEntity INSTANCE = Mappers.getMapper(TransactionJSONToTxnEntity.class);

    @Mapping(source = "f042", target = "mid")
    @Mapping(source = "f041", target = "tid")
    @Mapping(source = "f011", target = "stanNo")
    @Mapping(source = "f022", target = "posEntryMode")
    @Mapping(source = "f025", target = "posConditionCode")
    @Mapping(source = "f055", target = "txnChipData")
    @Mapping(expression = "java(Long.parseLong(source.getF004()) / 100.00)", target = "txnAmount")
    @Mapping(source = "f054", target = "txnOtherAmount")
    @Mapping(target = "txnDate", expression = "java(convertToTimestamp(source.getF013(), source.getF012()))")
    @Mapping(source = "f002", target = "accLast4", qualifiedByName = "fetchLastDigits")
    @Mapping(source = "f062", target = "invoiceNumber")
    @Mapping(source = "f057", target = "batchNo")
    TransactionData transactionDataToTxnEntity(PaymentRequestDto source);

    @Named("fetchLastDigits")
    default String fetchLastDigits(String accNo) {
        if(accNo != null){
            return accNo.substring(accNo.length() - 4);
        }
        return null;
    }

    default Timestamp convertToTimestamp(String f013, String f012) {
        if (f013 != null && f012 != null) {
            int currentYear = java.time.LocalDate.now().getYear();
            String dateTimeStr = currentYear + "-" + f013.substring(0, 2) + "-" + f013.substring(2) + "T" +
                    f012.substring(0, 2) + ":" + f012.substring(2, 4) + ":" + f012.substring(4) + ".000Z";
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(AppConstants.DATE_FORMAT);
            LocalDateTime localDateTime = LocalDateTime.parse(dateTimeStr, formatter);
            return Timestamp.valueOf(localDateTime);
        }
        return null;
    }
}
