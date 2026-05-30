package com.shivam.finance.dto.request;

import com.shivam.finance.model.Transaction.Category;
import com.shivam.finance.model.Transaction.TransactionType;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionRequest {
    @NotNull @DecimalMin("0.01")
    private BigDecimal amount;

    @NotNull
    private TransactionType type;

    @NotNull
    private Category category;

    private String note;

    @NotNull
    private LocalDate date;
}
