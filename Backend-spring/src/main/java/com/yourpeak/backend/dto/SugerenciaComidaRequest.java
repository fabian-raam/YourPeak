package com.yourpeak.backend.dto;

import jakarta.validation.constraints.Pattern;

/** Momento del día para el que se piden ideas; si falta, se elige según la hora. */
public record SugerenciaComidaRequest(
        @Pattern(regexp = "DESAYUNO|ALMUERZO|CENA|SNACK", message = "Momento no válido.") String momento
) { }
