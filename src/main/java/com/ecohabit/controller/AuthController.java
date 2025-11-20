package com.ecohabit.controller;

import com.ecohabit.dto.UserRegistrationDto; 
import com.ecohabit.service.UserService;
import jakarta.validation.Valid; 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult; 
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; 

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    @Autowired 
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("userDto", new UserRegistrationDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("userDto") UserRegistrationDto registrationDto,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "auth/register";
        }
        try {
            userService.registerUser(registrationDto);
        } catch (Exception e) {
            result.rejectValue("email", "error.userDto", e.getMessage());
            return "auth/register";
        }
        redirectAttributes.addFlashAttribute("successMessage", "¡Registro exitoso! Por favor, inicia sesión.");
        return "redirect:/auth/login";
    }
}