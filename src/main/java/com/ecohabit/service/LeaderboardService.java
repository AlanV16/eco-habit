package com.ecohabit.service;

import com.ecohabit.dto.LeaderboardEntryDto;
import com.ecohabit.entity.User;
import com.ecohabit.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaderboardService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Obtiene el ranking global (RF-058), limitado a los 50 mejores (RF-063).
     */
    public List<LeaderboardEntryDto> getGlobalLeaderboard() {
        
        // RF-063: Paginación de leaderboard (mostramos los 50 primeros)
        Pageable top50 = PageRequest.of(0, 50);
        
        List<User> topUsers = userRepository.findTopByOrderByTotalXPDesc(top50);
        
        // Convertimos las entidades User a DTOs
        return topUsers.stream()
                .map(user -> new LeaderboardEntryDto(
                        user.getUsername(),
                        user.getTotalXP(),
                        user.getCurrentLevel()
                ))
                .collect(Collectors.toList());
    }
}