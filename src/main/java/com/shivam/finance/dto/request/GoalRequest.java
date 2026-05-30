package com.shivam.finance.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class GoalRequest {
    @NotBlank
    private String name;

    @NotNull @DecimalMin("1.00")
    private BigDecimal targetAmount;

    private LocalDate deadline;
    private String description;
}
