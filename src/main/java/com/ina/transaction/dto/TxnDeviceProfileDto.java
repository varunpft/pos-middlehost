package com.ina.transaction.dto;

import com.ina.common.model.CommonRequest;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TxnDeviceProfileDto extends CommonRequest {

    @NotBlank(message = "mid should not be null or empty")
    private String mid;
    @NotBlank(message = "tid should not be null or empty")
    private String tid;
    @NotBlank(message = "serialId should not be null or empty")
    private String serialId;
    private String storeId;
    @NotBlank(message = "status should not be null or empty")
    private String status;
    @NotBlank(message = "enteredBy should not be null or empty")
    private String enteredBy;
    @NotBlank(message = "entryDate should not be null or empty")
    private String entryDate;
    private String updatedBy;
    private String updatedDate;

}
