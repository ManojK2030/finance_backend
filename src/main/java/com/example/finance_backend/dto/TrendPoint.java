package com.example.finance_backend.dto;

import java.math.BigDecimal;
import lombok.*;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrendPoint {
    private String period;
    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal net;
}
