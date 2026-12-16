package com.uqai.app.movement.service;

import com.uqai.app.account.entity.Account;
import com.uqai.app.movement.dto.MovementResponse;
import com.uqai.app.movement.entity.Movement;
import com.uqai.app.movement.entity.MovementType;
import com.uqai.app.movement.repository.MovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MovementService {

    private final MovementRepository movementRepository;

    public MovementService(MovementRepository movementRepository) {
        this.movementRepository = movementRepository;
    }

    public List<MovementResponse> findByAccountId(Long accountId) {
        return movementRepository.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(MovementResponse::from)
                .toList();
    }

    @Transactional
    public Movement register(Account account, MovementType type, BigDecimal amount) {
        Movement movement = new Movement(account, type, amount, LocalDateTime.now());
        return movementRepository.save(movement);
    }
}
