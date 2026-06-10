package com.ina.iso;

import com.ina.iso.model.TransactionData;
import lombok.extern.slf4j.Slf4j;
import org.jpos.iso.ISOException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.core.io.Resource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.io.FileInputStream;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
@TestPropertySource(properties = {
        "ina.iso.sale.mandatory.fields=3,4,11,12,22,37,41,42,48,49,53,55,64"
})
@Slf4j
class ISO8583PackagerTest {

    @InjectMocks
    private ISO8583Packager iso8583Packager;

    @Mock
    private ISOValidator isoValidator;

    @Mock
    private Resource resourceFile;

    @BeforeEach
    void setUp() throws Exception {
        File file = new File("src/main/resources/iso-packer/inapay-iso8583.xml");
        FileInputStream inputStream = new FileInputStream(file);
        Mockito.when(resourceFile.getInputStream()).thenReturn(inputStream);

        ReflectionTestUtils.setField(iso8583Packager, "resourceFile", resourceFile);

        iso8583Packager.loadISO8583Packager();
    }

    @Test
    void testISOPackNUnpack() {
        try {
            String isoMsg = "02003234070828C18A0100000000000000200001301911180000112501201203322512A1010150414C1040032000000000013712345678901234567D99999999999999999990120000000115100001251000005100002418751000012000011777700210User-Agent233APAY/0.0.3 EMV/v650_01_2017.01.0113PSI11C13UTI23665D8D897191D-430D-9D71-BCB0037C689819MerchName221Pravesh Test Merchant15UsrId14777717UsrName18Engineer710003999EFB7600016260FF207F9F02060000000020009F03004F07A0000000041010820230009F36009F26009F27008E1200000000000000004201410342031E031F009F34033F00008407A00000000410109F10009F55009F3303E0F8C89F1A0207109F350122950508000000005F2A0207109A032501209F4104000000009C01009F3704581E6E039F6E00D02739DF";
            TransactionData transactionData =  iso8583Packager.unPack(isoMsg, "10");
            String isoMsgStr = iso8583Packager.pack(transactionData, "10");
            Assertions.assertEquals(isoMsg, isoMsgStr);
        } catch (ISOException e) {
            e.printStackTrace();
        }
    }
}