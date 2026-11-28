package com.yourpeak.backend.service;

import com.yourpeak.backend.dto.SugerenciaComidaResponse;
import com.yourpeak.backend.model.Alimento;
import com.yourpeak.backend.model.Cliente;
import com.yourpeak.backend.model.ExclusionAlimentaria;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/** Las sugerencias nunca deben incluir lo que el cliente marcó como alergia o preferencia. */
class ExclusionSugerenciaTests {

    private final Cliente cliente = mock(Cliente.class);

    private static Alimento alimento(String nombre, int kcal, int proteina, int carbo) {
        return new Alimento(nombre, new BigDecimal("100"), BigDecimal.valueOf(kcal), BigDecimal.valueOf(proteina),
                BigDecimal.valueOf(carbo), BigDecimal.ONE);
    }

    @Test
    void reconoceTildesMayusculasYPlurales() {
        assertTrue(ExclusionAlimentariaService.menciona("Mantequilla de maní", "mani"));
        assertTrue(ExclusionAlimentariaService.menciona("Huevo sancochado", "huevos"));
        assertTrue(ExclusionAlimentariaService.menciona("Mix de nueces", "nuez"));
        assertTrue(ExclusionAlimentariaService.menciona("Nuez pecana", "nueces"));
        assertFalse(ExclusionAlimentariaService.menciona("Pechuga de pollo", "pollos al horno"));
        assertFalse(ExclusionAlimentariaService.menciona("Camote", "té"));
    }

    @Test
    void laRedDeSeguridadDescartaOpcionesConAlergenos() {
        var opciones = List.of(
                new SugerenciaComidaResponse.Opcion("Tostadas con mantequilla de maní", "Pan integral", List.of("Pan", "Maní"), 350),
                new SugerenciaComidaResponse.Opcion("Pollo con arroz", "Plato completo", List.of("Pollo", "Arroz"), 520));

        var filtradas = SugerenciaComidaService.sinExcluidos(opciones,
                List.of(new ExclusionAlimentaria(cliente, "Maní", ExclusionAlimentaria.ALERGIA)));

        assertEquals(1, filtradas.size());
        assertEquals("Pollo con arroz", filtradas.get(0).titulo());
    }

    @Test
    void sinIaCombinaProteinaYCarbohidratoDelCatalogo() {
        var opciones = SugerenciaComidaService.porReglas(List.of(
                alimento("Pechuga de pollo", 165, 31, 0),
                alimento("Atún en agua", 116, 26, 0),
                alimento("Arroz blanco", 130, 3, 28),
                alimento("Palta", 160, 2, 9)));

        assertEquals(2, opciones.size());
        assertEquals("Pechuga de pollo con arroz blanco", opciones.get(0).titulo());
        assertEquals(295, opciones.get(0).kcalAprox());
    }

    @Test
    void elPromptMarcaLasAlergiasComoProhibidas() {
        String prompt = SugerenciaComidaService.prompt("CENA", "Perder grasa", 600, 40,
                List.of(new ExclusionAlimentaria(cliente, "Mariscos", ExclusionAlimentaria.ALERGIA),
                        new ExclusionAlimentaria(cliente, "Cerdo", ExclusionAlimentaria.PREFERENCIA)),
                List.of(alimento("Pechuga de pollo", 165, 31, 0)));

        assertTrue(prompt.contains("PROHIBIDO por ALERGIA (no los incluyas ni como ingrediente ni como derivado): Mariscos"));
        assertTrue(prompt.contains("No le gustan o no consume: Cerdo"));
        assertTrue(prompt.contains("Pechuga de pollo: 100 g = 165 kcal"));
    }

    @Test
    void eligeElMomentoSegunLaHora() {
        assertEquals("DESAYUNO", SugerenciaComidaService.momentoSegunHora(LocalTime.of(8, 0)));
        assertEquals("ALMUERZO", SugerenciaComidaService.momentoSegunHora(LocalTime.of(13, 0)));
        assertEquals("SNACK", SugerenciaComidaService.momentoSegunHora(LocalTime.of(16, 30)));
        assertEquals("CENA", SugerenciaComidaService.momentoSegunHora(LocalTime.of(20, 0)));
    }
}
