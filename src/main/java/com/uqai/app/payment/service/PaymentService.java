package com.uqai.app.payment.service;

import com.uqai.app.account.service.AccountService;
import com.uqai.app.merchant.service.MerchantService;
import com.uqai.app.movement.service.MovementService;
import com.uqai.app.payment.dto.CreatePaymentRequest;
import com.uqai.app.payment.dto.PaymentResponse;
import com.uqai.app.payment.entity.Payment;
import com.uqai.app.payment.repository.PaymentRepository;
import com.uqai.app.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AccountService accountService;
    private final MerchantService merchantService;
    private final MovementService movementService;

    public PaymentService(
            PaymentRepository paymentRepository,
            AccountService accountService,
            MerchantService merchantService,
            MovementService movementService
    ) {
        this.paymentRepository = paymentRepository;
        this.accountService = accountService;
        this.merchantService = merchantService;
        this.movementService = movementService;
    }

    public List<PaymentResponse> findByAccountId(Long accountId) {
        return paymentRepository.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    public Payment findEntityById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado con id: " + id));
    }

    @Transactional
    public PaymentResponse create(CreatePaymentRequest request) {
        // TODO: Validar saldo suficiente en cuenta, descontar saldo, guardar Payment y registrar Movement (PAGO)
        throw new UnsupportedOperationException("Implementación de creación de pago pendiente");
    }
}
