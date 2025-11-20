package com.ecohabit.repository;

import com.ecohabit.entity.ChallengeParticipation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChallengeParticipationRepository extends JpaRepository<ChallengeParticipation, Long> {
    
    // Método para saber si un usuario ya participa en un reto
    boolean existsByChallengeIdAndUserId(Long challengeId, Long userId);
}