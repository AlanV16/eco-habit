package com.ecohabit.controller;

import com.ecohabit.dto.ChallengeCreationDto;
import com.ecohabit.entity.Challenge;
import com.ecohabit.entity.HabitCategory;
import com.ecohabit.entity.User;
import com.ecohabit.service.ChallengeService;
import com.ecohabit.service.HabitService; // Reutilizamos el servicio de hábitos
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ChallengeController {

    @Autowired
    private ChallengeService challengeService;

    @Autowired
    private HabitService habitService; // Para obtener el User logueado

    /**
     * Muestra la lista de retos disponibles (RF-031)
     */
    @GetMapping("/challenges")
    public String showChallengeList(Model model) {
        List<Challenge> activeChallenges = challengeService.getActiveChallenges();
        model.addAttribute("challenges", activeChallenges);
        return "challenges-list"; // -> templates/challenges-list.html
    }

    /**
     * Muestra el formulario para crear un nuevo reto (RF-028)
     */
    @GetMapping("/challenges/new")
    public String showCreateChallengeForm(Model model) {
        model.addAttribute("challengeDto", new ChallengeCreationDto());
        model.addAttribute("categories", HabitCategory.values());
        return "challenges-form"; // -> templates/challenges-form.html
    }
    
    /**
     * Procesa el formulario de creación de reto (RF-028)
     */
    @PostMapping("/challenges/new")
    public String createChallenge(
            @Valid @ModelAttribute("challengeDto") ChallengeCreationDto challengeDto,
            BindingResult result,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("categories", HabitCategory.values());
            return "challenges-form";
        }

        User currentUser = habitService.getUserFromPrincipal(userDetails);
        challengeService.createChallenge(challengeDto, currentUser);

        redirectAttributes.addFlashAttribute("successMessage", "¡Reto creado exitosamente!");
        return "redirect:/challenges";
    }

    /**
     * Procesa la solicitud para unirse a un reto (RF-030)
     */
    @PostMapping("/challenges/{challengeId}/join")
    public String joinChallenge(
            @PathVariable("challengeId") Long challengeId,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        User currentUser = habitService.getUserFromPrincipal(userDetails);
        try {
            Challenge challenge = challengeService.findChallengeById(challengeId);
            challengeService.joinChallenge(challenge, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "¡Te has unido al reto!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        
        return "redirect:/challenges";
    }
}