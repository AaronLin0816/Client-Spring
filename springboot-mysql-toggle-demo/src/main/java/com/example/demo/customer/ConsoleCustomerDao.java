package com.example.demo.customer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("!mysql")
public class ConsoleCustomerDao implements CustomerDao {

    private static final Logger log = LoggerFactory.getLogger(ConsoleCustomerDao.class);

    private final Map<Long, Customer> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1000L);

    @Override
    public Customer create(Customer customer) {
        long id = idSeq.incrementAndGet();
        customer._setId(id);
        log.info("DRY-RUN: INSERT INTO customers(name,email,status) VALUES ('{}','{}','{}')  -- would assign id={}",
                customer.getName(), customer.getEmail(), customer.getStatus(), id);
        store.put(id, cloneWithoutTimestamps(customer));
        return cloneWithoutTimestamps(customer);
    }

    @Override
    public Customer update(Customer customer) {
        Objects.requireNonNull(customer.getId(), "id required for update in console mode");
        log.info("DRY-RUN: UPDATE customers SET name='{}', email='{}', status='{}' WHERE id={}",
                customer.getName(), customer.getEmail(), customer.getStatus(), customer.getId());
        store.put(customer.getId(), cloneWithoutTimestamps(customer));
        return cloneWithoutTimestamps(customer);
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return Optional.ofNullable(store.get(id)).map(ConsoleCustomerDao::cloneWithoutTimestamps);
    }

    @Override
    public List<Customer> findAll() {
        return store.values().stream().map(ConsoleCustomerDao::cloneWithoutTimestamps).toList();
    }

    @Override
    public void deleteById(Long id) {
        log.info("DRY-RUN: DELETE FROM customers WHERE id={}", id);
        store.remove(id);
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        return store.values().stream()
                .filter(c -> Objects.equals(c.getEmail(), email))
                .findFirst()
                .map(ConsoleCustomerDao::cloneWithoutTimestamps);
    }

    private static Customer cloneWithoutTimestamps(Customer c) {
        Customer copy = new Customer(c.getName(), c.getEmail(), c.getStatus());
        copy._setId(c.getId());
        return copy;
    }
}
