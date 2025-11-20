package com.ecohabit.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String showDashboard() {
        return "habits";
    }
    
    @GetMapping("/")
    public String home() {
        return "redirect:/habits";
    }
}