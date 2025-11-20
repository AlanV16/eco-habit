package com.ecohabit.repository;

import com.ecohabit.entity.Habit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HabitRepository extends JpaRepository<Habit, Long> {

    // Método para encontrar todos los hábitos de un usuario específico
    List<Habit> findByUserId(Long userId);
    
    // Método para encontrar hábitos activos de un usuario
    List<Habit> findByUserIdAndIsActiveTrue(Long userId);
}