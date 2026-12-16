package com.uqai.app.customer.dto;

import com.uqai.app.customer.entity.Customer;

public record CustomerResponse(
        Long id,
        String name,
        String identityDocument
) {
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getName(), customer.getIdentityDocument());
    }
}
