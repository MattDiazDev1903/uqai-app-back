package com.uqai.app.refund.service;

import com.uqai.app.account.entity.Account;
import com.uqai.app.account.service.AccountService;
import com.uqai.app.movement.entity.MovementType;
import com.uqai.app.movement.service.MovementService;
import com.uqai.app.payment.entity.Payment;
import com.uqai.app.payment.service.PaymentService;
import com.uqai.app.refund.dto.CreateRefundRequest;
import com.uqai.app.refund.dto.RefundResponse;
import com.uqai.app.refund.entity.Refund;
import com.uqai.app.refund.repository.RefundRepository;
import com.uqai.app.shared.exception.BusinessException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RefundService {

    private final RefundRepository refundRepository;
    private final PaymentService paymentService;
    private final MovementService movementService;
    private final AccountService accountService;

    public RefundService(
            RefundRepository refundRepository,
            PaymentService paymentService,
            MovementService movementService,
            AccountService accountService
    ) {
        this.refundRepository = refundRepository;
        this.paymentService = paymentService;
        this.movementService = movementService;
        this.accountService = accountService;
    }

    public List<RefundResponse> findByPaymentId(Long paymentId) {
        return refundRepository.findByPaymentIdOrderByCreatedAtDesc(paymentId).stream()
                .map(RefundResponse::from)
                .toList();
    }

    @Transactional
    public RefundResponse create(CreateRefundRequest request) {
        // Validar que la suma de devoluciones + monto nuevo no supere el monto del pago,
        // acreditar saldo en cuenta, guardar Refund y registrar Movement (DEVOLUCION)
        
        // Objetos iniciales
        Payment paymentResponse = paymentService.findEntityById(request.paymentId());
        BigDecimal sumAmountRefund = this.getSumAmountRefundByPayment(request.paymentId());

        // Monto mayor a 0 (CERO)
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El monto debe ser mayor a cero.");
        }

        // Monto devolucion mayor a monto original pago
        if(request.amount().compareTo(paymentResponse.getAmount()) > 0){
            throw new BusinessException("El monto de la devolución no puede ser mayor que el monto original del pago.");
        }

        // Acumulado de devoluciones + monto devolucion nuevo no supere el monto del pago

        if(request.amount().add(sumAmountRefund).compareTo(paymentResponse.getAmount()) > 0 ){
            throw new BusinessException("No se puede realizar la devolución del pago, porque el monto de este ha sido superado.");
        }

        // Acreditar monto a la cuenta
        Account account = this.accountService.findEntityById(paymentResponse.getAccount().getId());
        account.setBalance(account.getBalance().add(request.amount()));

        Account accountUpdated = accountService.update(account);

        //Registrar devolucion

        Refund refundCreated = refundRepository.save(new Refund(paymentResponse, request.amount(), LocalDateTime.now()));

        //Registrar movimiento de tipo DEVOLUCION

        movementService.register(accountUpdated, MovementType.DEVOLUCION, request.amount());

        return new RefundResponse(refundCreated.getId(), paymentResponse.getId(), request.amount(), refundCreated.getCreatedAt());
    }

    private BigDecimal getSumAmountRefundByPayment(Long paymentId) {
        return refundRepository.sumAmountByPaymentId(paymentId);
    }
}
