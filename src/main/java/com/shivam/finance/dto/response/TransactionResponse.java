package com.shivam.finance.dto.response;

import com.shivam.finance.model.Transaction.Category;
import com.shivam.finance.model.Transaction.TransactionType;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TransactionResponse {
    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private Category category;
    private String note;
    private LocalDate date;
    private LocalDateTime createdAt;
}
