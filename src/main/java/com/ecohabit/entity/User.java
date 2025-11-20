package com.ecohabit.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users") 
@Getter
@Setter
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 50, unique = true, nullable = false)
    private String username;
    @Column(length = 100, unique = true, nullable = false)
    private String email;
    @Column(name = "password_hash", length = 255, nullable = false)
    private String password; 
    @Column(length = 100)
    private String firstName;
    @Column(length = 100)
    private String lastName;
    private LocalDate dateOfBirth;
    @Column(name = "total_xp", columnDefinition = "INT DEFAULT 0")
    private int totalXP = 0;
    @Column(name = "current_level", columnDefinition = "INT DEFAULT 1")
    private int currentLevel = 1;
    @Enumerated(EnumType.STRING)
    private Role role; 
    @Column(name = "is_email_verified", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean isEmailVerified = false;
    @Column(name = "is_active", columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean isActive = true;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}