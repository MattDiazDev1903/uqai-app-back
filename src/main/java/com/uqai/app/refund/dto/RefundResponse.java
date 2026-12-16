package com.uqai.app.refund.dto;

import com.uqai.app.refund.entity.Refund;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RefundResponse(
        Long id,
        Long paymentId,
        BigDecimal amount,
        LocalDateTime createdAt
) {
    public static RefundResponse from(Refund refund) {
        return new RefundResponse(
                refund.getId(),
                refund.getPayment().getId(),
                refund.getAmount(),
                refund.getCreatedAt()
        );
    }
}
