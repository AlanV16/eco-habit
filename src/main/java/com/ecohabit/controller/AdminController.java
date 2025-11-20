package com.ecohabit.controller;

import com.ecohabit.entity.User;
import com.ecohabit.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    /**
     * Panel principal de administración: Lista de usuarios (RF-102)
     */
    @GetMapping("/users")
    public String manageUsers(Model model) {
        List<User> users = userService.findAllUsers();
        model.addAttribute("users", users);
        return "admin/users"; // -> templates/admin/users.html
    }

    /**
     * Acción para Banear/Desbanear usuario
     */
    @PostMapping("/users/{id}/toggle")
    public String toggleUserStatus(@PathVariable("id") Long userId) {
        try {
            userService.toggleUserStatus(userId);
        } catch (Exception e) {
            // Manejo de error simple
        }
        return "redirect:/admin/users";
    }
}