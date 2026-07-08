package com.library.loan.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class FineRateUpdateRequest {
    @NotNull(message = "Daily fine rate is mandatory")
    private BigDecimal dailyFineRate;
}
