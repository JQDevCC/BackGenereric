package com.coffeeandcode.app.features.customers.web;

import com.coffeeandcode.app.features.customers.domain.Customer;
import com.coffeeandcode.app.features.customers.repo.CustomerRepository;
import com.coffeeandcode.app.features.customers.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/customers")
public class CustomersController {
    private final CustomerRepository repo;
    private final CustomerService service;

    public CustomersController(CustomerRepository repo, CustomerService service) {
        this.repo = repo; this.service = service;
    }

    // GET /api/customers?page=&size=&sort=&q=
    @GetMapping
    public Page<CustomerDtos.CustomerResponse> list(@RequestParam(required=false) String q, Pageable pageable) {
        var page = (q==null || q.isBlank())
                ? repo.findAll(pageable)
                : repo.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(q,q,q,pageable);
        return page.map(this::map);
    }

    // GET /api/customers/{id}
    @GetMapping("/{id}")
    public CustomerDtos.CustomerResponse get(@PathVariable Long id) {
        var c = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
        return map(c);
    }

    // POST /api/customers
    @PostMapping
    public CustomerDtos.CustomerResponse create(@RequestBody @Valid CustomerDtos.CreateCustomerRequest req) {
        return map(service.create(req));
    }

    // PUT /api/customers/{id}
    @PutMapping("/{id}")
    public CustomerDtos.CustomerResponse update(@PathVariable Long id, @RequestBody @Valid CustomerDtos.UpdateCustomerRequest req) {
        return map(service.update(id, req));
    }

    // DELETE /api/customers/{id}
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private CustomerDtos.CustomerResponse map(Customer c) {
        return new CustomerDtos.CustomerResponse(
                c.getId(), c.getName(), c.getEmail(), c.getPhone(),
                c.getDocumentNumber(), c.getNotes(), c.getEnabled(),
                c.getCreatedAt(), c.getUpdatedAt()
        );
    }
}