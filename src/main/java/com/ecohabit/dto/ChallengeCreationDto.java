package com.ecohabit.dto;

import com.ecohabit.entity.HabitCategory;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Getter
@Setter
public class ChallengeCreationDto {

    @NotBlank(message = "El título es obligatorio.")
    private String title;

    private String description;

    @NotNull(message = "La categoría es obligatoria.")
    private HabitCategory category;

    @NotNull(message = "La fecha de inicio es obligatoria.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Future(message = "La fecha de inicio debe ser en el futuro.")
    private LocalDateTime startAt;

    @NotNull(message = "La fecha de fin es obligatoria.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Future(message = "La fecha de fin debe ser en el futuro.")
    private LocalDateTime endAt;
}