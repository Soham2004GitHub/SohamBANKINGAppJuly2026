package com.example.bankingapplication.service;

import com.example.bankingapplication.model.Customer;
import com.example.bankingapplication.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void shouldReturnCustomer() {
        Customer expectedCustomer = new Customer(2, "Alice Johnson", "alice@email.com", "9753186420");
        when(customerRepository.getCustomer()).thenReturn(expectedCustomer);

        Customer customer = customerService.getCustomer();
        assertNotNull(customer);

        //assertEquals(2, customerService.getCustomer().getCustomerId());
        //assertEquals(1, customerService.getCustomer().getCustomerId());

    }
}
