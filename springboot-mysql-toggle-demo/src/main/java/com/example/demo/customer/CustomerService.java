package com.example.demo.customer;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CustomerService {

    private final CustomerDao dao;

    public CustomerService(CustomerDao dao) {
        this.dao = dao;
    }

    public List<Customer> listAll() {
        return dao.findAll();
    }

    public Customer getById(Long id) {
        return dao.findById(id).orElseThrow(() -> new NoSuchElementException("Customer not found: " + id));
    }

    public Customer create(String name, String email, String status) {
        Customer c = new Customer(name, email, status);
        return dao.create(c);
    }

    public Customer update(Long id, String name, String email, String status) {
        Customer existing = getById(id);
        existing.setName(name);
        existing.setEmail(email);
        existing.setStatus(status);
        return dao.update(existing);
    }

    public void delete(Long id) {
        getById(id); // ensure exists
        dao.deleteById(id);
    }
}
