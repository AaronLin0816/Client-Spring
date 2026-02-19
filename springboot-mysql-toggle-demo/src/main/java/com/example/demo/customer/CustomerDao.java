package com.example.demo.customer;

import java.util.List;
import java.util.Optional;

public interface CustomerDao {
    Customer create(Customer customer);
    Customer update(Customer customer);
    Optional<Customer> findById(Long id);
    List<Customer> findAll();
    void deleteById(Long id);
    Optional<Customer> findByEmail(String email);
}
