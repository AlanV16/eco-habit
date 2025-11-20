package com.ecohabit.controller;

import com.ecohabit.dto.HabitCreationDto;
import com.ecohabit.entity.Habit;
import com.ecohabit.entity.HabitCategory;
import com.ecohabit.entity.HabitFrequency;
import com.ecohabit.entity.User;
import com.ecohabit.service.HabitService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PathVariable;
import java.time.LocalDate;

import java.util.List;

@Controller
public class HabitController {

    @Autowired
    private HabitService habitService;

    /**
     * Muestra la página principal de hábitos del usuario.
     */
    @GetMapping("/habits")
    public String showHabitsPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = habitService.getUserFromPrincipal(userDetails);
        List<Habit> habits = habitService.findHabitsByUser(currentUser);
        
        model.addAttribute("habits", habits);
        model.addAttribute("username", currentUser.getUsername());
        
        // ----- DATOS DE GAMIFICACIÓN AÑADIDOS -----
        model.addAttribute("userLevel", currentUser.getCurrentLevel()); // RF-044
        model.addAttribute("userXP", currentUser.getTotalXP()); // RF-043
        // ----------------------------------------
        
        return "habits"; // -> templates/habits.html
    }

    /**
     * Muestra el formulario para crear un nuevo hábito (RF-013).
     */
    @GetMapping("/habits/new")
    public String showCreateHabitForm(Model model) {
        model.addAttribute("habitDto", new HabitCreationDto());
        model.addAttribute("categories", HabitCategory.values()); // Envía las categorías (RF-014)
        model.addAttribute("frequencies", HabitFrequency.values());
        return "habits-form"; // -> templates/habits-form.html
    }

    /**
     * Procesa el formulario de creación de hábito.
     */
    @PostMapping("/habits/new")
    public String createHabit(
            @Valid @ModelAttribute("habitDto") HabitCreationDto habitDto,
            BindingResult result,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            // Recarga los datos para el formulario si hay un error
            model.addAttribute("categories", HabitCategory.values());
            model.addAttribute("frequencies", HabitFrequency.values());
            return "habits-form";
        }

        User currentUser = habitService.getUserFromPrincipal(userDetails);
        habitService.createHabit(habitDto, currentUser);

        redirectAttributes.addFlashAttribute("successMessage", "¡Hábito creado exitosamente!");
        return "redirect:/habits";
    }
    @PostMapping("/habits/{habitId}/log")
    public String logHabit(
            @PathVariable("habitId") Long habitId,
            @AuthenticationPrincipal UserDetails userDetails, // <-- Pasamos UserDetails
            RedirectAttributes redirectAttributes) {

        // Ya NO necesitamos obtener el 'currentUser' aquí
        
        try {
            // Pasamos userDetails directamente al servicio
            habitService.logHabitCompletion(habitId, userDetails, LocalDate.now());
            redirectAttributes.addFlashAttribute("successMessage", "¡Hábito completado!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }

        return "redirect:/habits";
    }
}