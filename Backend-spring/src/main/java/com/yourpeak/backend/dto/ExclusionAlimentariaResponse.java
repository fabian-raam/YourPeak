package com.yourpeak.backend.dto;

import java.time.LocalDateTime;

public record ExclusionAlimentariaResponse(Long idExclusion, String nombre, String tipo, LocalDateTime fechaRegistro) { }
