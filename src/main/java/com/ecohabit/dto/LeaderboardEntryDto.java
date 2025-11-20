package com.ecohabit.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor // Un constructor simple para facilitar la creación
public class LeaderboardEntryDto {
    private String username;
    private int totalXP;
    private int currentLevel;
}