package com.ecohabit.repository;

import com.ecohabit.entity.HabitLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate; // Importar
import java.util.Optional;

@Repository
public interface HabitLogRepository extends JpaRepository<HabitLog, Long> {
    
    // Nuevo método para RF-015:
    // Revisa si ya existe un log para un hábito en una fecha específica.
    boolean existsByHabitIdAndCompletionDate(Long habitId, LocalDate completionDate);
    
    // Nuevo método para RF-021:
    // Encuentra el log más reciente para un hábito
    Optional<HabitLog> findTopByHabitIdOrderByCompletionDateDesc(Long habitId);
}