package com.ecohabit.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "challenge_participations", uniqueConstraints = {
    // Un usuario solo puede unirse una vez a un reto
    @UniqueConstraint(columnNames = {"challenge_id", "user_id"}) // [cite: 913]
})
@Getter
@Setter
@NoArgsConstructor
public class ChallengeParticipation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "challenge_id", nullable = false)
    private Challenge challenge; // [cite: 888]

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // [cite: 889]

    @Column(name = "progress_value", columnDefinition = "INT DEFAULT 0")
    private int progressValue = 0; // [cite: 890]

    private LocalDateTime joinedAt; // [cite: 893]

    @PrePersist
    protected void onCreate() {
        this.joinedAt = LocalDateTime.now();
    }
}