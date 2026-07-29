package com.example.bankingapplication.service;

import com.example.bankingapplication.exception.CustomerNotFoundException;
import com.example.bankingapplication.model.Customer;
import com.example.bankingapplication.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public Customer getCustomer() {
        return customerRepository.getCustomer();
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.getAllCustomers();
    }

    public int insertCustomer(Customer customer) {
        return customerRepository.insertCustomer(customer);
    }

    public void updateCustomer(int id, Customer customer) {
        customerRepository.updateCustomer(id, customer);
    }

    public void deleteCustomer(int id) {
        customerRepository.deleteCustomer(id);
    }

    public Customer getCustomerByName(String customerName) {
        Customer customer = customerRepository.getCustomerByName(customerName);
        if (customer == null) {
            throw new CustomerNotFoundException("Customer not found with name: " + customerName);
        }
        return customer;
    }
}