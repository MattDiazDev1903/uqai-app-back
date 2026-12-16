package com.uqai.app.payment.dto;

import com.uqai.app.payment.entity.Payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long accountId,
        Long merchantId,
        String merchantName,
        BigDecimal amount,
        LocalDateTime createdAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getAccount().getId(),
                payment.getMerchant().getId(),
                payment.getMerchant().getName(),
                payment.getAmount(),
                payment.getCreatedAt()
        );
    }
}
