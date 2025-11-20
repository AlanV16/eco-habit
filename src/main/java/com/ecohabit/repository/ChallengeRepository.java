package com.ecohabit.repository;

import com.ecohabit.entity.Challenge;
import com.ecohabit.entity.ChallengeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChallengeRepository extends JpaRepository<Challenge, Long> {

    // Método para encontrar todos los retos activos (RF-031)
    List<Challenge> findByStatus(ChallengeStatus status);
}