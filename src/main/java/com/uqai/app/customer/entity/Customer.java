package com.uqai.app.customer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "identity_document", nullable = false, unique = true)
    private String identityDocument;

    protected Customer() {
    }

    public Customer(String name, String identityDocument) {
        this.name = name;
        this.identityDocument = identityDocument;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getIdentityDocument() {
        return identityDocument;
    }
}
