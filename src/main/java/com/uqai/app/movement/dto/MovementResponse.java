package com.uqai.app.movement.dto;

import com.uqai.app.movement.entity.Movement;
import com.uqai.app.movement.entity.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovementResponse(
        Long id,
        Long accountId,
        MovementType type,
        BigDecimal amount,
        LocalDateTime createdAt
) {
    public static MovementResponse from(Movement movement) {
        return new MovementResponse(
                movement.getId(),
                movement.getAccount().getId(),
                movement.getType(),
                movement.getAmount(),
                movement.getCreatedAt()
        );
    }
}
