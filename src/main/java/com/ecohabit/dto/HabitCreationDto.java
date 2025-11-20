package com.ecohabit.dto;

import com.ecohabit.entity.HabitCategory;
import com.ecohabit.entity.HabitFrequency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HabitCreationDto {

    @NotBlank(message = "El nombre del hábito no puede estar vacío.")
    private String name;

    private String description;

    @NotNull(message = "Debes seleccionar una categoría.")
    private HabitCategory category; // RF-014

    @NotNull(message = "Debes seleccionar una frecuencia.")
    private HabitFrequency frequency; // RF-013
}