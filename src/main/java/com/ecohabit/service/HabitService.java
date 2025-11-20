package com.ecohabit.service;

import com.ecohabit.dto.HabitCreationDto;
import com.ecohabit.entity.Habit;
import com.ecohabit.entity.HabitFrequency;
import com.ecohabit.entity.User;
import com.ecohabit.repository.HabitRepository;
import com.ecohabit.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.ecohabit.entity.HabitLog; // Asegúrate de importar HabitLog
import com.ecohabit.repository.HabitLogRepository; // Y el repo
import org.springframework.transaction.annotation.Transactional; // Importante para la transacción
import java.time.LocalDate; // Importar
import java.util.Optional;

import java.util.List;

@Service
public class HabitService {

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private HabitLogRepository habitLogRepository;
    
    /**
     * Obtiene la entidad User completa a partir del UserDetails de Spring Security.
     */
    public User getUserFromPrincipal(UserDetails userDetails) {
        String username = userDetails.getUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
    }

    /**
     * Obtiene todos los hábitos de un usuario.
     */
    public List<Habit> findHabitsByUser(User user) {
        return habitRepository.findByUserIdAndIsActiveTrue(user.getId());
    }

    /**
     * Crea un nuevo hábito para un usuario (RF-013).
     */
    public Habit createHabit(HabitCreationDto dto, User user) {
        Habit habit = new Habit();
        habit.setName(dto.getName());
        habit.setDescription(dto.getDescription());
        habit.setCategory(dto.getCategory());
        habit.setFrequency(dto.getFrequency());
        habit.setUser(user); // Asigna el hábito al usuario logueado
        habit.setActive(true);

        return habitRepository.save(habit);
    }
    @Transactional
    public void logHabitCompletion(Long habitId, UserDetails userDetails, LocalDate date) throws Exception {
        
        // ===== 1. CAMBIO IMPORTANTE =====
        // Obtenemos el usuario DENTRO de la transacción para que sea una entidad gestionada.
        User user = getUserFromPrincipal(userDetails);
        // ================================

        // 2. Validar que el hábito existe y pertenece al usuario
        Habit habit = habitRepository.findById(habitId)
            .orElseThrow(() -> new Exception("Hábito no encontrado."));

        if (!habit.getUser().getId().equals(user.getId())) {
            throw new Exception("No tienes permiso para modificar este hábito.");
        }

        // 3. RF-015: Evitar registros duplicados
        if (habitLogRepository.existsByHabitIdAndCompletionDate(habitId, date)) {
            return;
        }

        // 4. Crear el nuevo registro (RF-015)
        HabitLog newLog = new HabitLog();
        newLog.setHabit(habit);
        newLog.setCompletionDate(date);
        habitLogRepository.save(newLog);

        // 5. Actualizar estadísticas (RF-020)
        habit.setTotalCompletions(habit.getTotalCompletions() + 1);

        // 6. Calcular Racha (RF-021)
        updateStreak(habit, date);
        habitRepository.save(habit); // Guardar cambios en el hábito
        
        // ===== 7. SPRINT 4: GAMIFICACIÓN (RF-043) =====
        int pointsToAward = 10;
        user.setTotalXP(user.getTotalXP() + pointsToAward); // Modificamos la entidad gestionada
        
        // 8. Comprobar si sube de nivel (RF-044)
        int xpParaSiguienteNivel = (int) (Math.pow(user.getCurrentLevel(), 1.5) * 100);
        
        if (user.getTotalXP() >= xpParaSiguienteNivel) {
            user.setCurrentLevel(user.getCurrentLevel() + 1);
        }
        
        // 9. ¡YA NO ES NECESARIO!
        // No necesitamos llamar a userRepository.save(user).
        // Como 'user' está gestionado y estamos en @Transactional,
        // JPA detecta el cambio (dirty checking) y lo guarda solo.
        
        // ===== FIN SPRINT 4 =====
    }
    private void updateStreak(Habit habit, LocalDate completionDate) {
        // (Nota: Esta lógica asume hábitos DIARIOS. RF-013 menciona semanal/mensual,
        // pero la lógica de racha para eso es mucho más compleja.
        // Nos enfocaremos en la racha diaria por ahora).
        
        if (habit.getFrequency() != HabitFrequency.DAILY) {
            // Por ahora, solo calculamos rachas para hábitos diarios
            return; 
        }

        // Obtener el último log para este hábito
        Optional<HabitLog> lastLogOpt = habitLogRepository.findTopByHabitIdOrderByCompletionDateDesc(habit.getId());
        
        if (lastLogOpt.isPresent()) {
            LocalDate lastLogDate = lastLogOpt.get().getCompletionDate();
            
            // Si el último log fue ayer, continuamos la racha
            if (lastLogDate.equals(completionDate.minusDays(1))) {
                habit.setCurrentStreak(habit.getCurrentStreak() + 1);
            } 
            // Si el log es de hoy (ya manejado por el chequeo de duplicados)
            // o de antes de ayer, la racha se rompe y se reinicia a 1.
            else if (!lastLogDate.equals(completionDate)) { 
                habit.setCurrentStreak(1);
            }
            // Si es igual a hoy, no hacemos nada (ya se logueó).
            
        } else {
            // Es el primer log para este hábito
            habit.setCurrentStreak(1);
        }

        // Actualizar la racha máxima si la actual es mayor (RF-020)
        if (habit.getCurrentStreak() > habit.getMaxStreak()) {
            habit.setMaxStreak(habit.getCurrentStreak());
        }
    }
}