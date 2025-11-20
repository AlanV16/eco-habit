package com.ecohabit.entity;

public enum HabitCategory {
    RECYCLING("Reciclaje"),
    ENERGY("Ahorro de Energía"),
    TRANSPORT("Transporte Sostenible"),
    FOOD("Alimentación Consciente"),
    PLASTIC("Reducción de Plástico"),
    WATER("Ahorro de Agua"),
    CONSUMPTION("Consumo Responsable"),
    OTHER("Otros");

    private final String displayName;

    HabitCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}