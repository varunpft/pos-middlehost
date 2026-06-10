package com.ina.transaction.dto;

import com.ina.common.model.CommonRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionPaymentProcessorDto extends CommonRequest {
    @NotBlank(message = "ppName should not be null or empty")
    private String ppName;
    @NotBlank(message = "ppBaseUrl should not be null or empty")
    private String ppBaseUrl;
    private Integer ppId;
    private String ppMwRequesterId;
    @NotBlank(message = "serviceDataProtocol should not be null or empty")
    private String serviceDataProtocol;
    @NotBlank(message = "serviceAuthType should not be null or empty")
    private String serviceAuthType;
    private String serviceAuthEnabled;
    @NotBlank(message = "connectivityType should not be null or empty")
    private String connectivityType;
    @NotNull(message = "pinTransRequired should not be null or empty")
    private int pinTransRequired;
    @NotNull(message = "dataEncRequired should not be null or empty")
    private int dataEncRequired;
    @NotNull(message = "macCheckRequired should not be null or empty")
    private int macCheckRequired;
    private String address;
    private String city;
    private String state;
    private String country;
    private String pinCode;
    @NotBlank(message = "status should not be null or empty")
    private String status;
    @NotBlank(message = "enteredBy should not be null or empty")
    private String enteredBy;
    @NotBlank(message = "entryDate should not be null or empty")
    private String entryDate;
    private String updatedBy;
    private String updatedDate;
}