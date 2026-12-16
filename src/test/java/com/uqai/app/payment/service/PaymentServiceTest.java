package com.uqai.app.payment.service;

import com.uqai.app.account.dto.AccountResponse;
import com.uqai.app.account.entity.Account;
import com.uqai.app.account.service.AccountService;
import com.uqai.app.customer.entity.Customer;
import com.uqai.app.merchant.entity.Merchant;
import com.uqai.app.merchant.service.MerchantService;
import com.uqai.app.movement.entity.Movement;
import com.uqai.app.movement.entity.MovementType;
import com.uqai.app.movement.repository.MovementRepository;
import com.uqai.app.payment.dto.CreatePaymentRequest;
import com.uqai.app.payment.dto.PaymentResponse;
import com.uqai.app.payment.entity.Payment;
import com.uqai.app.payment.repository.PaymentRepository;
import com.uqai.app.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private AccountService accountService;
    @Mock
    private MerchantService merchantService;
    @Mock
    private MovementRepository movementRepository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void createShouldDeductBalanceAndRegisterMovementWhenBalanceIsSufficient() {
        Customer customer = new Customer("Ana García", "1712345678");
        ReflectionTestUtils.setField(customer, "id", 1L);

        Account account = new Account("1001-0001-001", new BigDecimal("500.00"), customer);
        ReflectionTestUtils.setField(account, "id", 10L);

        Merchant merchant = new Merchant("Cafetería Central");
        ReflectionTestUtils.setField(merchant, "id", 20L);

        when(accountService.findById(10L))
                .thenReturn(new AccountResponse(10L, "1001-0001-001", new BigDecimal("500.00"), 1L));
        when(accountService.findEntityById(10L)).thenReturn(account);
        when(accountService.update(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        when(merchantService.findEntityById(20L)).thenReturn(merchant);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment saved = inv.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 100L);
            return saved;
        });
        when(movementRepository.save(any(Movement.class))).thenAnswer(inv -> inv.getArgument(0));

        PaymentResponse response = paymentService.create(new CreatePaymentRequest(10L, 20L, new BigDecimal("125.50")));

        assertEquals(100L, response.id());
        assertEquals(new BigDecimal("374.50"), account.getBalance());
        assertEquals(new BigDecimal("125.50"), response.amount());
        assertNotNull(response.createdAt());

        ArgumentCaptor<Movement> movementCaptor = ArgumentCaptor.forClass(Movement.class);
        verify(movementRepository).save(movementCaptor.capture());
        assertEquals(MovementType.PAGO, movementCaptor.getValue().getType());
        assertEquals(new BigDecimal("125.50"), movementCaptor.getValue().getAmount());
    }

    @Test
    void createShouldThrowBusinessExceptionWhenAmountExceedsBalance() {
        when(accountService.findById(10L))
                .thenReturn(new AccountResponse(10L, "1001-0001-001", new BigDecimal("100.00"), 1L));

        assertThrows(
                BusinessException.class,
                () -> paymentService.create(new CreatePaymentRequest(10L, 20L, new BigDecimal("250.00")))
        );

        verify(paymentRepository, never()).save(any());
        verify(movementRepository, never()).save(any());
    }

    @Test
    void createShouldThrowBusinessExceptionWhenBalanceIsZero() {
        when(accountService.findById(10L))
                .thenReturn(new AccountResponse(10L, "1001-0001-001", BigDecimal.ZERO, 1L));

        assertThrows(
                BusinessException.class,
                () -> paymentService.create(new CreatePaymentRequest(10L, 20L, new BigDecimal("10.00")))
        );

        verify(paymentRepository, never()).save(any());
    }
}
