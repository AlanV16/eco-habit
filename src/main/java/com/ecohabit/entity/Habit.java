package com.ecohabit.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "habits")
@Getter
@Setter
@NoArgsConstructor
public class Habit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // Relación con el usuario que lo creó

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT") // Usa el tipo TEXT en lugar de CLOB
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HabitCategory category; // RF-014

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HabitFrequency frequency; // RF-013

    @Column(name = "current_streak", columnDefinition = "INT DEFAULT 0")
    private int currentStreak = 0; // RF-021

    @Column(name = "max_streak", columnDefinition = "INT DEFAULT 0")
    private int maxStreak = 0;

    @Column(name = "total_completions", columnDefinition = "INT DEFAULT 0")
    private int totalCompletions = 0;

    @Column(name = "is_active", columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean isActive = true;

    private LocalDateTime createdAt;

    // Relación con los registros diarios (RF-015)
    @OneToMany(
        mappedBy = "habit",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<HabitLog> logs = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}