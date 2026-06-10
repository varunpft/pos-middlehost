package com.ina.transaction.mapper;

import com.ina.constants.AppConstants;
import com.ina.transaction.dto.TransactionPaymentProcessorDto;
import com.ina.transaction.entity.TransactionPaymentProcessor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Mapper
public interface TransactionPaymentProcessorMapper {

    TransactionPaymentProcessorMapper INSTANCE = Mappers.getMapper(TransactionPaymentProcessorMapper.class);

    @Mapping(target = "entryDate", source = "entryDate", qualifiedByName = "stringToTimestamp")
    @Mapping(target = "updatedDate", source = "updatedDate", qualifiedByName = "stringToTimestamp")
    TransactionPaymentProcessor toEntity(TransactionPaymentProcessorDto transactionPaymentProcessorDto);

    @Named("stringToTimestamp")
    default Timestamp convertStringToTimeStamp(String date) {
        if (date != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(AppConstants.DATE_FORMAT);
            LocalDateTime localDateTime = LocalDateTime.parse(date, formatter);
            return Timestamp.valueOf(localDateTime);
        }
        return null;
    }
}
