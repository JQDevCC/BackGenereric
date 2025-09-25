package com.coffeeandcode.app.features.customers.service;

import com.coffeeandcode.app.features.customers.domain.Customer;
import com.coffeeandcode.app.features.customers.repo.CustomerRepository;
import com.coffeeandcode.app.features.customers.web.CustomerDtos;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@Service
public class CustomerService {
    private final CustomerRepository repo;

    public CustomerService(CustomerRepository repo) { this.repo = repo; }

    public Customer create(CustomerDtos.CreateCustomerRequest req) {
        var c = new Customer();
        c.setName(req.name().trim());
        c.setEmail(req.email()==null ? null : req.email().trim().toLowerCase());
        c.setPhone(req.phone());
        c.setDocumentNumber(req.documentNumber());
        c.setNotes(req.notes());
        c.setEnabled(req.enabled()==null ? true : req.enabled());
        return repo.save(c);
    }

    public Customer update(Long id, CustomerDtos.UpdateCustomerRequest req) {
        var c = repo.findById(id).orElseThrow(() -> notFound(id));
        if (req.name()!=null) c.setName(req.name().trim());
        if (req.email()!=null) c.setEmail(req.email().trim().toLowerCase());
        if (req.phone()!=null) c.setPhone(req.phone());
        if (req.documentNumber()!=null) c.setDocumentNumber(req.documentNumber());
        if (req.notes()!=null) c.setNotes(req.notes());
        if (Objects.nonNull(req.enabled())) c.setEnabled(req.enabled());
        return repo.save(c);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) throw notFound(id);
        repo.deleteById(id);
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
    }
}