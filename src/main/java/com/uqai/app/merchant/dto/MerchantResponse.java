package com.uqai.app.merchant.dto;

import com.uqai.app.merchant.entity.Merchant;

public record MerchantResponse(
        Long id,
        String name
) {
    public static MerchantResponse from(Merchant merchant) {
        return new MerchantResponse(merchant.getId(), merchant.getName());
    }
}
