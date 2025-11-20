package com.ecohabit.service;

import com.ecohabit.dto.ChallengeCreationDto;
import com.ecohabit.entity.Challenge;
import com.ecohabit.entity.ChallengeParticipation;
import com.ecohabit.entity.ChallengeStatus;
import com.ecohabit.entity.ChallengeType;
import com.ecohabit.entity.User;
import com.ecohabit.repository.ChallengeParticipationRepository;
import com.ecohabit.repository.ChallengeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChallengeService {

    @Autowired
    private ChallengeRepository challengeRepository;
    
    @Autowired
    private ChallengeParticipationRepository participationRepository;

    /**
     * Lista todos los retos activos (RF-031)
     */
    public List<Challenge> getActiveChallenges() {
        return challengeRepository.findByStatus(ChallengeStatus.ACTIVE);
    }
    
    /**
     * Busca un reto por su ID.
     */
    public Challenge findChallengeById(Long id) throws Exception {
        return challengeRepository.findById(id)
                .orElseThrow(() -> new Exception("Reto no encontrado."));
    }

    /**
     * Crea un nuevo reto (RF-028)
     */
    public Challenge createChallenge(ChallengeCreationDto dto, User creator) {
        Challenge challenge = new Challenge();
        challenge.setTitle(dto.getTitle());
        challenge.setDescription(dto.getDescription());
        challenge.setCategory(dto.getCategory());
        challenge.setStartAt(dto.getStartAt());
        challenge.setEndAt(dto.getEndAt());
        
        challenge.setCreatedByUser(creator); // Asigna al creador
        challenge.setOfficial(false); // Retos de usuario no son oficiales
        challenge.setStatus(ChallengeStatus.ACTIVE); // Por ahora, lo activamos de inmediato
        challenge.setType(ChallengeType.INDIVIDUAL); // Por ahora, solo individuales

        return challengeRepository.save(challenge);
    }
    
    /**
     * Permite a un usuario unirse a un reto (RF-030)
     */
    public void joinChallenge(Challenge challenge, User user) throws Exception {
        // Validar que el usuario no esté ya en el reto
        if (participationRepository.existsByChallengeIdAndUserId(challenge.getId(), user.getId())) {
            throw new Exception("Ya estás participando en este reto.");
        }
        
        // Validar que el reto esté activo
        if (challenge.getStatus() != ChallengeStatus.ACTIVE) {
            throw new Exception("Este reto no está activo.");
        }

        ChallengeParticipation participation = new ChallengeParticipation();
        participation.setChallenge(challenge);
        participation.setUser(user);
        
        participationRepository.save(participation);
    }
}