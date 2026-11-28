package com.yourpeak.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Alimento o ingrediente que el cliente quiere evitar. */
public record ExclusionAlimentariaRequest(
        @NotBlank(message = "Escribe el alimento o ingrediente.")
        @Size(min = 2, max = 80, message = "Usa entre 2 y 80 caracteres.")
        String nombre,
        @NotBlank(message = "Indica si es alergia o preferencia.")
        @Pattern(regexp = "ALERGIA|PREFERENCIA", message = "El tipo debe ser ALERGIA o PREFERENCIA.")
        String tipo
) { }
