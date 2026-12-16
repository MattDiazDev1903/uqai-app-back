package com.uqai.app.movement.repository;

import com.uqai.app.movement.entity.Movement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovementRepository extends JpaRepository<Movement, Long> {

    List<Movement> findByAccountIdOrderByCreatedAtDesc(Long accountId);
}
