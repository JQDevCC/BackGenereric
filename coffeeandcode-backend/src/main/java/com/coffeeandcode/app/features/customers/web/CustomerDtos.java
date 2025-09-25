package com.coffeeandcode.app.features.customers.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class CustomerDtos {

    public record CustomerResponse(
            Long id, String name, String email, String phone,
            String documentNumber, String notes, Boolean enabled,
            Instant createdAt, Instant updatedAt) {}

    public record CreateCustomerRequest(
            @NotBlank @Size(max=150) String name,
            @Size(max=150) String email,
            @Size(max=40)  String phone,
            @Size(max=50)  String documentNumber,
            @Size(max=500) String notes,
            Boolean enabled // opcional; si null, queda true
    ) {}

    public record UpdateCustomerRequest(
            @Size(max=150) String name,
            @Size(max=150) String email,
            @Size(max=40)  String phone,
            @Size(max=50)  String documentNumber,
            @Size(max=500) String notes,
            Boolean enabled
    ) {}
}