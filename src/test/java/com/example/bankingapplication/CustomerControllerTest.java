package com.example.bankingapplication;

import com.example.bankingapplication.controller.CustomerController;
import com.example.bankingapplication.exception.CustomerNotFoundException;
import com.example.bankingapplication.model.Customer;
import com.example.bankingapplication.repository.CustomerRepository;
import com.example.bankingapplication.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CustomerControllerTest {

    @Test
    void customerInputPageShouldReturnHtml() {
        CustomerController controller = new CustomerController();

        ResponseEntity<String> response = controller.customerInputPage();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("Customer Input"));
    }

    @Test
    void customerInputShouldAcceptFormPost() {
        CustomerController controller = new CustomerController();
        CustomerService customerService = mock(CustomerService.class);
        ReflectionTestUtils.setField(controller, "customerService", customerService);

        when(customerService.insertCustomer(any(Customer.class))).thenReturn(1);

        Customer customer = new Customer();
        customer.setCustomerId(101);
        customer.setCustomerName("Alice");
        customer.setEmail("alice@example.com");
        customer.setMobileNumber("1234567890");

        Customer result = controller.insertCustomer(null, customer).getBody();

        assertEquals(customer, result);
        verify(customerService).insertCustomer(customer);
    }

    @Test
    void insertCustomerShouldGenerateCustomerIdWhenMissing() {
        CustomerRepository repository = new CustomerRepository();
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        ReflectionTestUtils.setField(repository, "jdbcTemplate", jdbcTemplate);

        when(jdbcTemplate.queryForObject("SELECT COALESCE(MAX(customer_id), 0) + 1 FROM customer", Integer.class)).thenReturn(12);

        Customer customer = new Customer();
        customer.setCustomerName("Bob");
        customer.setEmail("bob@example.com");
        customer.setMobileNumber("9999999999");

        repository.insertCustomer(customer);

        verify(jdbcTemplate).update(
                eq("INSERT INTO customer (customer_id, customer_name, email, mobile_number) VALUES (?, ?, ?, ?)"),
                eq(12),
                eq("Bob"),
                eq("bob@example.com"),
                eq("9999999999")
        );
    }

    @Test
    void updateCustomerShouldUseValidSql() {
        CustomerRepository repository = new CustomerRepository();
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        ReflectionTestUtils.setField(repository, "jdbcTemplate", jdbcTemplate);

        Customer customer = new Customer();
        customer.setCustomerName("Bob");
        customer.setEmail("bob@example.com");
        customer.setMobileNumber("9999999999");

        repository.updateCustomer(7, customer);

        verify(jdbcTemplate).update(
                eq("UPDATE customer SET customer_name = ?, email = ?, mobile_number = ? WHERE customer_id = ?"),
                eq("Bob"),
                eq("bob@example.com"),
                eq("9999999999"),
                eq(7)
        );
    }

    @Test
    void deleteCustomerShouldDelegateToService() {
        CustomerController controller = new CustomerController();
        CustomerService customerService = mock(CustomerService.class);
        ReflectionTestUtils.setField(controller, "customerService", customerService);

        ResponseEntity<String> response = controller.deleteCustomer(7);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Customer Deleted Successfully", response.getBody());
        verify(customerService).deleteCustomer(7);
    }

    @Test
    void getCustomerByNameShouldThrowWhenMissing() {
        CustomerController controller = new CustomerController();
        CustomerService customerService = mock(CustomerService.class);
        ReflectionTestUtils.setField(controller, "customerService", customerService);

        when(customerService.getCustomerByName("Unknown")).thenReturn(null);

        assertThrows(CustomerNotFoundException.class, () -> controller.getCustomerByName("Unknown"));
    }
}
