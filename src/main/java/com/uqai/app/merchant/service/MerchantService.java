package com.uqai.app.merchant.service;

import com.uqai.app.merchant.dto.MerchantResponse;
import com.uqai.app.merchant.entity.Merchant;
import com.uqai.app.merchant.repository.MerchantRepository;
import com.uqai.app.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MerchantService {

    private final MerchantRepository merchantRepository;

    public MerchantService(MerchantRepository merchantRepository) {
        this.merchantRepository = merchantRepository;
    }

    public List<MerchantResponse> findAll() {
        return merchantRepository.findAll().stream()
                .map(MerchantResponse::from)
                .toList();
    }

    public Merchant findEntityById(Long id) {
        return merchantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comercio no encontrado con id: " + id));
    }
}
