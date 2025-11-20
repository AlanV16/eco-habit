package com.ecohabit.controller;

import com.ecohabit.entity.User;
import com.ecohabit.service.HabitService;
import com.ecohabit.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class StatsController {

    @Autowired
    private StatisticsService statsService;

    @Autowired
    private HabitService habitService;

    @GetMapping("/stats")
    public String showStatsPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = habitService.getUserFromPrincipal(userDetails);

        // 1. Datos de Impacto (RF-093)
        Map<String, Double> impact = statsService.calculateEnvironmentalImpact(currentUser);
        model.addAttribute("impact", impact);

        // 2. Datos para el Gráfico de Categorías (RF-096)
        Map<String, Integer> categoryData = statsService.getHabitsByCategory(currentUser);
        // Pasamos las claves (labels) y valores (data) por separado para JS
        model.addAttribute("catLabels", categoryData.keySet());
        model.addAttribute("catValues", categoryData.values());

        return "stats"; // -> templates/stats.html
    }
}