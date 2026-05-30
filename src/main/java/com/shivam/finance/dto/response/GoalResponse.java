package com.shivam.finance.dto.response;

import com.shivam.finance.model.Goal.GoalStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GoalResponse {
    private Long id;
    private String name;
    private BigDecimal targetAmount;
    private BigDecimal savedAmount;
    private double progressPercent;
    private LocalDate deadline;
    private String description;
    private GoalStatus status;
}
