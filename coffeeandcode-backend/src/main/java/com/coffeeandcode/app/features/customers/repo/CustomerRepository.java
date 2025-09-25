package com.coffeeandcode.app.features.customers.repo;

import com.coffeeandcode.app.features.customers.domain.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Page<Customer> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(
            String name, String email, String phone, Pageable pageable);
    boolean existsByEmail(String email);              // si activás unique
    boolean existsByDocumentNumber(String documentNumber); // si activás unique
}
