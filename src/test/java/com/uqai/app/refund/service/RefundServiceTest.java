package com.uqai.app.refund.service;

import com.uqai.app.account.entity.Account;
import com.uqai.app.account.service.AccountService;
import com.uqai.app.customer.entity.Customer;
import com.uqai.app.merchant.entity.Merchant;
import com.uqai.app.movement.entity.MovementType;
import com.uqai.app.movement.service.MovementService;
import com.uqai.app.payment.entity.Payment;
import com.uqai.app.payment.service.PaymentService;
import com.uqai.app.refund.dto.CreateRefundRequest;
import com.uqai.app.refund.dto.RefundResponse;
import com.uqai.app.refund.entity.Refund;
import com.uqai.app.refund.repository.RefundRepository;
import com.uqai.app.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefundServiceTest {

    @Mock
    private RefundRepository refundRepository;
    @Mock
    private PaymentService paymentService;
    @Mock
    private MovementService movementService;
    @Mock
    private AccountService accountService;

    @InjectMocks
    private RefundService refundService;

    @Test
    void createShouldCreditAccountAndRegisterMovementWhenWithinPaymentAmount() {
        Customer customer = new Customer("Ana García", "1712345678");
        Account account = new Account("1001-0001-001", new BigDecimal("300.00"), customer);
        ReflectionTestUtils.setField(account, "id", 10L);

        Payment payment = new Payment(account, new Merchant("Tienda Tech"), new BigDecimal("200.00"), LocalDateTime.now());
        ReflectionTestUtils.setField(payment, "id", 50L);

        when(paymentService.findEntityById(50L)).thenReturn(payment);
        when(refundRepository.sumAmountByPaymentId(50L)).thenReturn(new BigDecimal("50.00"));
        when(accountService.findEntityById(10L)).thenReturn(account);
        when(accountService.update(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        when(refundRepository.save(any(Refund.class))).thenAnswer(inv -> {
            Refund saved = inv.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 77L);
            return saved;
        });

        RefundResponse response = refundService.create(new CreateRefundRequest(50L, new BigDecimal("100.00")));

        assertEquals(77L, response.id());
        assertEquals(new BigDecimal("400.00"), account.getBalance());
        verify(movementService).register(account, MovementType.DEVOLUCION, new BigDecimal("100.00"));
    }

    @Test
    void createShouldThrowBusinessExceptionWhenAccumulatedRefundsExceedPayment() {
        Account account = new Account("1001-0001-001", new BigDecimal("300.00"), new Customer("Ana", "171"));
        Payment payment = new Payment(account, new Merchant("Tienda Tech"), new BigDecimal("200.00"), LocalDateTime.now());
        ReflectionTestUtils.setField(payment, "id", 50L);

        when(paymentService.findEntityById(50L)).thenReturn(payment);
        when(refundRepository.sumAmountByPaymentId(50L)).thenReturn(new BigDecimal("150.00"));

        assertThrows(
                BusinessException.class,
                () -> refundService.create(new CreateRefundRequest(50L, new BigDecimal("60.00")))
        );

        verify(refundRepository, never()).save(any());
        verify(movementService, never()).register(any(), any(), any());
    }

    @Test
    void createShouldThrowBusinessExceptionWhenAmountIsZeroOrNegative() {
        Account account = new Account("1001-0001-001", new BigDecimal("300.00"), new Customer("Ana", "171"));
        Payment payment = new Payment(account, new Merchant("Tienda Tech"), new BigDecimal("200.00"), LocalDateTime.now());
        ReflectionTestUtils.setField(payment, "id", 50L);

        when(paymentService.findEntityById(50L)).thenReturn(payment);
        when(refundRepository.sumAmountByPaymentId(50L)).thenReturn(BigDecimal.ZERO);

        assertThrows(
                BusinessException.class,
                () -> refundService.create(new CreateRefundRequest(50L, BigDecimal.ZERO))
        );

        verify(refundRepository, never()).save(any());
    }
}
