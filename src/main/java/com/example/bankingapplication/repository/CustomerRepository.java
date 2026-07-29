package com.example.bankingapplication.repository;

import com.example.bankingapplication.model.Customer;
import com.example.bankingapplication.rowmapper.CustomerRowMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CustomerRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Customer getCustomer() {
        Customer customer = new Customer(
                1,
                "John Smith",
                "john@gmail.com",
                "9876543210"
        );
        return customer;
    }

    public List<Customer> getAllCustomers() {
        String sql = "SELECT * FROM customer";
        return jdbcTemplate.query(sql, new CustomerRowMapper());
    }

    public int insertCustomer(Customer customer) {
        int nextCustomerId = customer.getCustomerId() > 0 ? customer.getCustomerId() : getNextCustomerId();
        String sql = "INSERT INTO customer (customer_id, customer_name, email, mobile_number) VALUES (?, ?, ?, ?)";
        return jdbcTemplate.update(
                sql,
                nextCustomerId,
                customer.getCustomerName(),
                customer.getEmail(),
                customer.getMobileNumber()
        );
    }

    private int getNextCustomerId() {
        Integer nextId = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(customer_id), 0) + 1 FROM customer",
                Integer.class
        );
        return nextId != null ? nextId : 1;
    }
    public void updateCustomer(int id, Customer customer) {
        String sql = "UPDATE customer SET customer_name = ?, email = ?, mobile_number = ? WHERE customer_id = ?";
        jdbcTemplate.update(sql,
                customer.getCustomerName(),
                customer.getEmail(),
                customer.getMobileNumber(),
                id);
    }

    public void deleteCustomer(int id) {
        String sql = "DELETE FROM customer WHERE customer_id = ?";
        jdbcTemplate.update(sql, id);
    }

    public Customer getCustomerByName(String customerName) {
        String sql = "SELECT * FROM customer WHERE customer_name = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new CustomerRowMapper(), customerName);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }
}