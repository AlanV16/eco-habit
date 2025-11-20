package com.ecohabit.service;

import com.ecohabit.entity.Habit;
import com.ecohabit.entity.HabitCategory;
import com.ecohabit.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    @Autowired
    private HabitService habitService;

    /**
     * Calcula la distribución de hábitos por categoría (RF-096).
     * Retorna un Mapa: "Nombre Categoría" -> Cantidad
     */
    public Map<String, Integer> getHabitsByCategory(User user) {
        List<Habit> habits = habitService.findHabitsByUser(user);
        Map<String, Integer> distribution = new HashMap<>();

        // Inicializar todas las categorías en 0
        for (HabitCategory cat : HabitCategory.values()) {
            distribution.put(cat.getDisplayName(), 0);
        }

        // Contar
        for (Habit h : habits) {
            String catName = h.getCategory().getDisplayName();
            distribution.put(catName, distribution.get(catName) + 1);
        }
        return distribution;
    }

    /**
     * Calcula el impacto ambiental estimado (RF-093).
     * Estos son valores de ejemplo aproximados para gamificación.
     */
    public Map<String, Double> calculateEnvironmentalImpact(User user) {
        List<Habit> habits = habitService.findHabitsByUser(user);
        
        double co2SavedKg = 0.0;
        double waterSavedLiters = 0.0;
        double plasticSavedItems = 0.0;

        for (Habit h : habits) {
            int completions = h.getTotalCompletions();
            
            // Fórmulas de ejemplo basadas en la categoría
            switch (h.getCategory()) {
                case TRANSPORT: // Bici/Caminar en vez de auto
                    co2SavedKg += (2.5 * completions); 
                    break;
                case ENERGY: // Apagar luces/Desenchufar
                    co2SavedKg += (0.5 * completions);
                    break;
                case RECYCLING:
                    co2SavedKg += (0.2 * completions);
                    break;
                case WATER: // Duchas cortas
                    waterSavedLiters += (50.0 * completions);
                    break;
                case PLASTIC: // Botella reutilizable
                    plasticSavedItems += (1.0 * completions);
                    break;
                case FOOD: // Comida vegetariana
                    co2SavedKg += (1.5 * completions);
                    waterSavedLiters += (100.0 * completions);
                    break;
                default:
                    break;
            }
        }

        Map<String, Double> impact = new HashMap<>();
        impact.put("co2", Math.round(co2SavedKg * 10.0) / 10.0);
        impact.put("water", Math.round(waterSavedLiters * 10.0) / 10.0);
        impact.put("plastic", plasticSavedItems);
        
        return impact;
    }
}