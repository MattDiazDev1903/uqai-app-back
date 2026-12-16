package com.uqai.app.refund.service;

import com.uqai.app.movement.service.MovementService;
import com.uqai.app.payment.service.PaymentService;
import com.uqai.app.refund.dto.CreateRefundRequest;
import com.uqai.app.refund.dto.RefundResponse;
import com.uqai.app.refund.repository.RefundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RefundService {

    private final RefundRepository refundRepository;
    private final PaymentService paymentService;
    private final MovementService movementService;

    public RefundService(
            RefundRepository refundRepository,
            PaymentService paymentService,
            MovementService movementService
    ) {
        this.refundRepository = refundRepository;
        this.paymentService = paymentService;
        this.movementService = movementService;
    }

    public List<RefundResponse> findByPaymentId(Long paymentId) {
        return refundRepository.findByPaymentIdOrderByCreatedAtDesc(paymentId).stream()
                .map(RefundResponse::from)
                .toList();
    }

    @Transactional
    public RefundResponse create(CreateRefundRequest request) {
        // TODO: Validar que la suma de devoluciones + monto nuevo no supere el monto del pago,
        // acreditar saldo en cuenta, guardar Refund y registrar Movement (DEVOLUCION)
        throw new UnsupportedOperationException("Implementación de devolución pendiente");
    }
}
