package com.shivam.finance.dto.response;

import com.shivam.finance.model.Transaction.Category;
import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BudgetResponse {
    private Long id;
    private Category category;
    private BigDecimal limitAmount;
    private BigDecimal spentAmount;
    private BigDecimal remainingAmount;
    private String month;
    private boolean overBudget;
}
