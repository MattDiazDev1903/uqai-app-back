package com.uqai.app.shared.config;

import com.uqai.app.account.entity.Account;
import com.uqai.app.account.repository.AccountRepository;
import com.uqai.app.customer.entity.Customer;
import com.uqai.app.customer.repository.CustomerRepository;
import com.uqai.app.merchant.entity.Merchant;
import com.uqai.app.merchant.repository.MerchantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Carga datos iniciales de prueba (clientes, cuentas con saldo y comercios)
 * al arrancar la aplicación cuando la base de datos aún no tiene registros.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final MerchantRepository merchantRepository;

    public DataInitializer(
            CustomerRepository customerRepository,
            AccountRepository accountRepository,
            MerchantRepository merchantRepository
    ) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.merchantRepository = merchantRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (customerRepository.count() > 0 || accountRepository.count() > 0 || merchantRepository.count() > 0) {
            log.info("Datos iniciales ya presentes en base de datos; se omite la carga.");
            return;
        }

        Customer ana = customerRepository.save(new Customer("Ana García", "1712345678"));
        Customer carlos = customerRepository.save(new Customer("Carlos Mendoza", "0987654321"));

        accountRepository.saveAll(List.of(
                new Account("1001-0001-001", new BigDecimal("1500.00"), ana),
                new Account("1001-0001-002", new BigDecimal("350.00"), ana),
                new Account("1002-0001-001", new BigDecimal("800.00"), carlos)
        ));

        merchantRepository.saveAll(List.of(
                new Merchant("Supermercado La Favorita"),
                new Merchant("Farmacia Cruz Azul"),
                new Merchant("Cafetería Central")
        ));

        log.info("Datos iniciales cargados: 2 clientes, 3 cuentas y 3 comercios.");
    }
}
