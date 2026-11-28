package com.yourpeak.backend.service;

import com.yourpeak.backend.dto.ResumenNutricionalResponse;
import com.yourpeak.backend.dto.SugerenciaComidaResponse;
import com.yourpeak.backend.model.Alimento;
import com.yourpeak.backend.model.Cliente;
import com.yourpeak.backend.model.ExclusionAlimentaria;
import com.yourpeak.backend.repository.AlimentoRepository;
import com.yourpeak.backend.service.ia.ClienteGemini;
import com.yourpeak.backend.service.ia.LimiteChatIa;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Sugiere qué comer según lo que le falta al cliente hoy, su objetivo y el catálogo del gimnasio,
 * sin incluir nunca sus alergias ni sus preferencias. Usa Gemini y, si no está disponible, reglas.
 */
@Service
public class SugerenciaComidaService {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    private static final int MAXIMO_CATALOGO = 80;

    private final NutricionService nutricionService;
    private final ExclusionAlimentariaService exclusionService;
    private final PerfilClienteService perfilService;
    private final AlimentoRepository alimentoRepository;
    private final ClienteGemini gemini;
    private final LimiteChatIa limite;
    private final ObjectMapper json = JsonMapper.builder().build();

    public SugerenciaComidaService(NutricionService nutricionService, ExclusionAlimentariaService exclusionService,
                                   PerfilClienteService perfilService, AlimentoRepository alimentoRepository,
                                   ClienteGemini gemini, LimiteChatIa limite) {
        this.nutricionService = nutricionService;
        this.exclusionService = exclusionService;
        this.perfilService = perfilService;
        this.alimentoRepository = alimentoRepository;
        this.gemini = gemini;
        this.limite = limite;
    }

    public SugerenciaComidaResponse sugerir(Long idUsuario, String momentoPedido) {
        Cliente cliente = nutricionService.validarClienteActivo(idUsuario);
        ResumenNutricionalResponse dia = nutricionService.consultarDia(idUsuario, null);
        List<ExclusionAlimentaria> exclusiones = exclusionService.delCliente(cliente.getIdCliente());
        List<Alimento> permitidos = alimentoRepository.findAllByOrderByNombreAsc().stream()
                .filter(alimento -> exclusiones.stream().noneMatch(e -> ExclusionAlimentariaService.menciona(alimento.getNombre(), e.getNombre())))
                .toList();
        String momento = momentoPedido != null ? momentoPedido : momentoSegunHora(LocalTime.now(ZONA_LIMA));
        int kcalRestantes = restante(dia.meta() == null ? null : dia.meta().kcal(), dia.kcal());
        int proteinaRestante = restante(dia.meta() == null ? null : dia.meta().proteinaG(), dia.proteinaG());

        if (gemini.configurado() && limite.intentar(idUsuario)) {
            String objetivo = perfilService.consultar(idUsuario).objetivo();
            Optional<List<SugerenciaComidaResponse.Opcion>> opciones = gemini
                    .generarJson(prompt(momento, objetivo, kcalRestantes, proteinaRestante, exclusiones, permitidos))
                    .flatMap(this::leer)
                    .map(lista -> sinExcluidos(lista, exclusiones).stream().limit(3).toList())
                    .filter(lista -> !lista.isEmpty());
            if (opciones.isPresent()) {
                return new SugerenciaComidaResponse("IA", momento, mensaje(exclusiones), opciones.get(), kcalRestantes, proteinaRestante);
            }
            limite.devolver(idUsuario);
        }

        List<SugerenciaComidaResponse.Opcion> reglas = porReglas(permitidos);
        String mensaje = reglas.isEmpty()
                ? "No encontramos alimentos del catálogo que respeten tu lista."
                : "Combinaciones del catálogo del gimnasio que respetan tu lista.";
        return new SugerenciaComidaResponse("REGLAS", momento, mensaje, reglas, kcalRestantes, proteinaRestante);
    }

    static String momentoSegunHora(LocalTime hora) {
        if (hora.isBefore(LocalTime.of(10, 30))) return "DESAYUNO";
        if (hora.isBefore(LocalTime.of(15, 0))) return "ALMUERZO";
        if (hora.isBefore(LocalTime.of(18, 0))) return "SNACK";
        return "CENA";
    }

    private static int restante(BigDecimal meta, BigDecimal consumido) {
        if (meta == null) return 0;
        return Math.max(0, meta.subtract(consumido == null ? BigDecimal.ZERO : consumido).intValue());
    }

    private static String mensaje(List<ExclusionAlimentaria> exclusiones) {
        return exclusiones.isEmpty() ? "Ideas pensadas para lo que te falta hoy."
                : "Ideas pensadas para lo que te falta hoy, sin los alimentos de tu lista.";
    }

    static String prompt(String momento, String objetivo, int kcal, int proteina,
                         List<ExclusionAlimentaria> exclusiones, List<Alimento> permitidos) {
        String alergias = exclusiones.stream().filter(ExclusionAlimentaria::esAlergia)
                .map(ExclusionAlimentaria::getNombre).collect(Collectors.joining(", "));
        String preferencias = exclusiones.stream().filter(e -> !e.esAlergia())
                .map(ExclusionAlimentaria::getNombre).collect(Collectors.joining(", "));
        String catalogo = permitidos.stream().limit(MAXIMO_CATALOGO)
                .map(a -> "- %s: %s g = %s kcal, P %s g, C %s g, G %s g".formatted(a.getNombre(),
                        plano(a.getPorcionBaseG()), plano(a.getKcal()), plano(a.getProteinaG()),
                        plano(a.getCarbohidratoG()), plano(a.getGrasaG())))
                .collect(Collectors.joining("\n"));
        return """
                Eres nutricionista deportivo de un gimnasio en Perú. Propón 4 opciones de %s en español,
                sencillas y con ingredientes comunes en Perú.

                Objetivo del cliente: %s.
                Le faltan hoy aproximadamente %d kcal y %d g de proteína (0 significa sin meta registrada).

                PROHIBIDO por ALERGIA (no los incluyas ni como ingrediente ni como derivado): %s.
                No le gustan o no consume: %s.

                Prioriza alimentos de este catálogo del gimnasio (porción base y macros):
                %s

                Responde SOLO con JSON con esta forma:
                {"opciones":[{"titulo":"...","descripcion":"una o dos oraciones con porciones","alimentos":["..."],"kcalAprox":0}]}
                """.formatted(momento.toLowerCase(), objetivo == null ? "no indicado" : objetivo, kcal, proteina,
                alergias.isEmpty() ? "ninguna" : alergias, preferencias.isEmpty() ? "ninguna" : preferencias,
                catalogo.isEmpty() ? "- (catálogo vacío)" : catalogo);
    }

    private static String plano(BigDecimal valor) {
        return valor == null ? "0" : valor.stripTrailingZeros().toPlainString();
    }

    Optional<List<SugerenciaComidaResponse.Opcion>> leer(String texto) {
        try {
            JsonNode opciones = json.readTree(texto).path("opciones");
            if (!opciones.isArray()) return Optional.empty();
            List<SugerenciaComidaResponse.Opcion> lista = new ArrayList<>();
            for (JsonNode opcion : opciones) {
                String titulo = opcion.path("titulo").asString("").strip();
                if (titulo.isEmpty()) continue;
                List<String> alimentos = new ArrayList<>();
                opcion.path("alimentos").forEach(a -> { if (!a.asString("").isBlank()) alimentos.add(a.asString("").strip()); });
                int kcal = opcion.path("kcalAprox").asInt(0);
                lista.add(new SugerenciaComidaResponse.Opcion(recortar(titulo, 80),
                        recortar(opcion.path("descripcion").asString("").strip(), 400),
                        alimentos.stream().limit(8).map(a -> recortar(a, 60)).toList(), kcal > 0 ? kcal : null));
            }
            // Se piden 3 pero se aceptan hasta 6 por si alguna se descarta por la lista de exclusiones.
            return Optional.of(lista.stream().limit(6).toList());
        } catch (JacksonException e) {
            return Optional.empty();
        }
    }

    private static String recortar(String texto, int maximo) {
        return texto.length() > maximo ? texto.substring(0, maximo) + "…" : texto;
    }

    /** Red de seguridad: descarta cualquier opción que mencione algo de la lista, aunque lo haya escrito la IA. */
    static List<SugerenciaComidaResponse.Opcion> sinExcluidos(List<SugerenciaComidaResponse.Opcion> opciones,
                                                              List<ExclusionAlimentaria> exclusiones) {
        return opciones.stream().filter(opcion -> {
            String texto = opcion.titulo() + " " + opcion.descripcion() + " " + String.join(" ", opcion.alimentos());
            return exclusiones.stream().noneMatch(e -> ExclusionAlimentariaService.menciona(texto, e.getNombre()));
        }).toList();
    }

    /** Sin IA: combina una fuente de proteína con una de carbohidrato del catálogo permitido. */
    static List<SugerenciaComidaResponse.Opcion> porReglas(List<Alimento> permitidos) {
        List<Alimento> proteicos = permitidos.stream()
                .filter(a -> proporcion(a.getProteinaG(), 4, a.getKcal()) >= 0.3)
                .sorted(Comparator.comparing(Alimento::getProteinaG).reversed()).toList();
        List<Alimento> energeticos = permitidos.stream()
                .filter(a -> proporcion(a.getCarbohidratoG(), 4, a.getKcal()) >= 0.5)
                .sorted(Comparator.comparing(Alimento::getCarbohidratoG).reversed()).toList();
        List<SugerenciaComidaResponse.Opcion> opciones = new ArrayList<>();
        for (int i = 0; i < Math.min(3, proteicos.size()); i++) {
            Alimento proteina = proteicos.get(i);
            Alimento carbo = energeticos.isEmpty() ? null : energeticos.get(i % energeticos.size());
            List<String> alimentos = new ArrayList<>(List.of(proteina.getNombre()));
            int kcal = proteina.getKcal().intValue();
            String descripcion = "Una porción de " + proteina.getNombre().toLowerCase() + " (" + plano(proteina.getPorcionBaseG()) + " g)";
            if (carbo != null) {
                alimentos.add(carbo.getNombre());
                kcal += carbo.getKcal().intValue();
                descripcion += " con " + carbo.getNombre().toLowerCase() + " (" + plano(carbo.getPorcionBaseG()) + " g)";
            }
            opciones.add(new SugerenciaComidaResponse.Opcion(
                    carbo == null ? proteina.getNombre() : proteina.getNombre() + " con " + carbo.getNombre().toLowerCase(),
                    descripcion + ".", alimentos, kcal));
        }
        return opciones;
    }

    private static double proporcion(BigDecimal gramos, int kcalPorGramo, BigDecimal kcal) {
        if (gramos == null || kcal == null || kcal.signum() <= 0) return 0;
        return gramos.doubleValue() * kcalPorGramo / kcal.doubleValue();
    }
}
