package com.yourpeak.backend.dto;

import java.util.List;

/** Ideas de comida que respetan las exclusiones del cliente. fuente: IA o REGLAS. */
public record SugerenciaComidaResponse(
        String fuente,
        String momento,
        String mensaje,
        List<Opcion> opciones,
        int kcalRestantes,
        int proteinaRestanteG
) {
    public record Opcion(String titulo, String descripcion, List<String> alimentos, Integer kcalAprox) { }
}
