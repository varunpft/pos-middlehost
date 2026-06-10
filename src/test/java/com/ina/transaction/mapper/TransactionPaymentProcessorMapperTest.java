package com.ina.transaction.mapper;


import com.ina.transaction.enums.Settlement;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class TransactionPaymentProcessorMapperTest {

    @Test
    void testConvertStringToTimeStamp() {
        Assertions.assertNotNull(TransactionPaymentProcessorMapper.INSTANCE.convertStringToTimeStamp("2025-02-13T10:00:00.000Z"));
    }

    @Test
    void testConvertStringToTimeStampDate() {
        Assertions.assertNull(TransactionPaymentProcessorMapper.INSTANCE.convertStringToTimeStamp(null));
    }

    @Test
    void testSettlement() {
        Assertions.assertNotNull(Settlement.value("Open"));
    }
}
