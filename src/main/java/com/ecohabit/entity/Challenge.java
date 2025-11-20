package com.ecohabit.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "challenges")
@Getter
@Setter
@NoArgsConstructor
public class Challenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title; // [cite: 848]

    @Column(columnDefinition = "TEXT")
    private String description; // [cite: 849]

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HabitCategory category; // [cite: 850, 863]

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChallengeType type; // [cite: 852, 854]

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChallengeStatus status; // [cite: 846, 853]

    @Column(nullable = false)
    private LocalDateTime startAt; // [cite: 860]

    @Column(nullable = false)
    private LocalDateTime endAt; // [cite: 861]

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdByUser; // [cite: 862]

    @Column(name = "is_official", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean isOfficial = false; // [cite: 864]
    
    // Relación con los participantes
    @OneToMany(mappedBy = "challenge", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ChallengeParticipation> participants = new HashSet<>(); // [cite: 882]

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}