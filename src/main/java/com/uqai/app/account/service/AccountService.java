package com.uqai.app.account.service;

import com.uqai.app.account.dto.AccountResponse;
import com.uqai.app.account.entity.Account;
import com.uqai.app.account.repository.AccountRepository;
import com.uqai.app.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<AccountResponse> findByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId).stream()
                .map(AccountResponse::from)
                .toList();
    }

    public AccountResponse findById(Long id) {
        Account account = findEntityById(id);
        return AccountResponse.from(account);
    }

    public Account findEntityById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + id));
    }
}
