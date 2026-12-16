package com.uqai.app.account.repository;

import com.uqai.app.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByCustomerId(Long customerId);

    @Query("SELECT p.account FROM Payment p WHERE p.id = :paymentId")
    Optional<Account> findByPaymentId(@Param("paymentId") Long paymentId);
}
