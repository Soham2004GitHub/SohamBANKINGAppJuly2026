package com.example.bankingapplication.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController // tell spring that this class is rest controller
public class WelcomeController
{
    @GetMapping("/welcome") // this is the endpoint
    public String welcome()
    {
        return "Welcome Soham Chakraborty";
    }
}
