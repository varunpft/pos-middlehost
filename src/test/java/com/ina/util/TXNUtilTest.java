package com.ina.util;

import com.ina.common.response.message.InaPayMessages;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import static com.ina.constants.AppErrorConstants.SUCCESS_CODE;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class TXNUtilTest {

    @Mock
    InaPayMessages messages;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetApiOutContext() {
         assertNotNull(TXNUtil.getApiOutContext("123", "12", "123"));
    }

   // @Test
    void testGetApiOutContextMsg() {
        String message = "Transaction Successful";
        when(messages.get(any())).thenReturn(message);
        assertNotNull(TXNUtil.getApiOutContext("1119", "12", messages.get(SUCCESS_CODE)));
    }
}
