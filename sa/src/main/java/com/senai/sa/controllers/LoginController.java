package com.senai.sa.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {
    @GetMapping("/")
    public String inicio() {
        return "redirect:/recursos";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
