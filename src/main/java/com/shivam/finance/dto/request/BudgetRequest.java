package com.shivam.finance.dto.request;

import com.shivam.finance.model.Transaction.Category;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class BudgetRequest {
    @NotNull
    private Category category;

    @NotNull @DecimalMin("1.00")
    private BigDecimal limitAmount;

    @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}", message = "Month must be yyyy-MM format")
    private String month;
}
