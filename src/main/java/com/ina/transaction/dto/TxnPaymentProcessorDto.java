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
public class TxnPaymentProcessorDto extends CommonRequest {
    @NotBlank(message = "ppName should not be null or empty")
    private String ppName;
}
