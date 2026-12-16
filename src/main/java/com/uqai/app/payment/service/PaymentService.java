package com.uqai.app.payment.service;

import com.uqai.app.account.entity.Account;
import com.uqai.app.account.service.AccountService;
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
import com.uqai.app.shared.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AccountService accountService;
    private final MerchantService merchantService;
    private final MovementRepository movementRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            AccountService accountService,
            MerchantService merchantService,
            MovementRepository movementRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.accountService = accountService;
        this.merchantService = merchantService;
        this.movementRepository = movementRepository;
    }

    public List<PaymentResponse> findByAccountId(Long accountId) {
        return paymentRepository.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    public PaymentResponse findById(Long id) {
        return PaymentResponse.from(findEntityById(id));
    }

    public Payment findEntityById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado con id: " + id));
    }

    @Transactional
    public PaymentResponse create(CreatePaymentRequest request) {

        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El monto del pago debe ser mayor a cero.");
        }

        BigDecimal balanceAccount = this.getBalanceAccount(request.accountId());
        //Validar saldo

        if (balanceAccount.compareTo(BigDecimal.ZERO) <= 0 ) {
            throw new BusinessException("Saldo insuficiente.");    
        }

        if (balanceAccount.compareTo(request.amount()) < 0 ) {
            throw new BusinessException("El monto del pago excede el saldo de la cuenta.");    
        }

        Account account = accountService.findEntityById(request.accountId());

        if(account == null){
            throw new BusinessException("Cuenta no encontrada");
        }

        BigDecimal newAccountBalance = balanceAccount.subtract(request.amount());
        account.setBalance(newAccountBalance);
        Account accountUpdated = accountService.update(account);

        // Consultar comercio

        Merchant merchant = merchantService.findEntityById(request.merchantId());

        if (merchant == null) {
            throw new BusinessException("Comercio no encontrado");
        }

        // Guardar pago

        Payment paymentSave = new Payment(account, merchant, request.amount(), LocalDateTime.now());
        Payment paymentResponse = paymentRepository.save(paymentSave);

        if(paymentResponse == null){
            throw new BusinessException("Hubo un error al intentar registrar el pago.");
        }

        // Registrar movimiento de la cuenta

        Movement movement = new Movement(account, MovementType.PAGO, request.amount(), paymentResponse.getCreatedAt());
        Movement movementResponse = movementRepository.save(movement);

        if(movementResponse == null){
            throw new BusinessException("Hubo un error al intentar registrar el movimiento de la cuenta");
        }
        
        return new PaymentResponse(paymentResponse.getId(), accountUpdated.getId(), merchant.getId(), merchant.getName(), paymentResponse.getAmount(), paymentResponse.getCreatedAt());
    }

    private BigDecimal getBalanceAccount(Long accountId){
        if(accountId == null || accountId <= 0){
            throw new BusinessException("Id de la cuenta no válido");
        }
        return accountService.findById(accountId).balance();
    }
}
