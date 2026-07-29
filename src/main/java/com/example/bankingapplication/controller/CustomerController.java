package com.example.bankingapplication.controller;

import com.example.bankingapplication.exception.CustomerNotFoundException;
import com.example.bankingapplication.model.Customer;
import com.example.bankingapplication.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping("/customer")
    public Customer getCustomer() {
        return customerService.getCustomer();
    }

    @GetMapping("/customers")
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/customerinput")
    public ResponseEntity<String> customerInputPage() {
        String html = """
                <!DOCTYPE html>
                <html lang=\"en\">
                <head>
                    <meta charset=\"UTF-8\">
                    <title>Customer Input</title>
                </head>
                <body>
                    <h2>Customer Input</h2>
                    <form method=\"post\" action=\"/customerinput\">
                        <input name=\"customerId\" placeholder=\"customerId\" />
                        <input name=\"customerName\" placeholder=\"customerName\" />
                        <input name=\"email\" placeholder=\"email\" />
                        <input name=\"mobileNumber\" placeholder=\"mobileNumber\" />
                        <button type=\"submit\">Submit</button>
                    </form>
                </body>
                </html>
                """;
        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(html);
    }

    @PostMapping(value = "/customerinput", consumes = {MediaType.APPLICATION_FORM_URLENCODED_VALUE, MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<Customer> insertCustomer(HttpServletRequest request, @RequestBody(required = false) Customer requestBody) {
        Customer customer = requestBody;
        if (customer == null) {
            customer = new Customer();
            customer.setCustomerId(parseInt(request.getParameter("customerId")));
            customer.setCustomerName(request.getParameter("customerName"));
            customer.setEmail(request.getParameter("email"));
            customer.setMobileNumber(request.getParameter("mobileNumber"));
        }

        if (customer.getCustomerId() <= 0) {
            customer.setCustomerId(0);
        }

        customerService.insertCustomer(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(customer);
    }

    @PutMapping(value = "/customers/{id}", consumes = {MediaType.APPLICATION_FORM_URLENCODED_VALUE, MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<String> updateCustomer(@PathVariable int id, HttpServletRequest request, @RequestBody(required = false) Customer requestBody) {
        Customer customer = requestBody;
        if (customer == null) {
            customer = new Customer();
            customer.setCustomerName(request.getParameter("customerName"));
            customer.setEmail(request.getParameter("email"));
            customer.setMobileNumber(request.getParameter("mobileNumber"));
        }

        customerService.updateCustomer(id, customer);
        return ResponseEntity.ok("Customer Updated Successfully");
    }

    @DeleteMapping("/customers/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable int id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.ok("Customer Deleted Successfully");
    }

    @GetMapping("/customers/{name}")
    public Customer getCustomerByName(@PathVariable String name) {
        Customer customer = customerService.getCustomerByName(name);
        if (customer == null) {
            throw new CustomerNotFoundException("Customer not found with name: " + name);
        }
        return customer;
    }

    private int parseInt(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}