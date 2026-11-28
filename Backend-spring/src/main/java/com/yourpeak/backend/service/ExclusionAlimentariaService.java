package com.yourpeak.backend.service;

import com.yourpeak.backend.dto.ExclusionAlimentariaRequest;
import com.yourpeak.backend.dto.ExclusionAlimentariaResponse;
import com.yourpeak.backend.model.Cliente;
import com.yourpeak.backend.model.ExclusionAlimentaria;
import com.yourpeak.backend.repository.ExclusionAlimentariaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/** Alergias y preferencias alimentarias del cliente. */
@Service
public class ExclusionAlimentariaService {

    static final int MAXIMO = 30;

    private final NutricionService nutricionService;
    private final ExclusionAlimentariaRepository repository;

    public ExclusionAlimentariaService(NutricionService nutricionService, ExclusionAlimentariaRepository repository) {
        this.nutricionService = nutricionService;
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ExclusionAlimentariaResponse> listar(Long idUsuario) {
        Cliente cliente = nutricionService.validarClienteActivo(idUsuario);
        return delCliente(cliente.getIdCliente()).stream().map(ExclusionAlimentariaService::respuesta).toList();
    }

    @Transactional
    public ExclusionAlimentariaResponse agregar(Long idUsuario, ExclusionAlimentariaRequest request) {
        Cliente cliente = nutricionService.validarClienteActivo(idUsuario);
        String nombre = request.nombre().strip().replaceAll("\\s+", " ");
        List<ExclusionAlimentaria> actuales = delCliente(cliente.getIdCliente());
        if (actuales.size() >= MAXIMO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Puedes registrar hasta " + MAXIMO + " exclusiones.");
        }
        if (actuales.stream().anyMatch(e -> normalizar(e.getNombre()).equals(normalizar(nombre)))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "«" + nombre + "» ya está en tu lista.");
        }
        return respuesta(repository.save(new ExclusionAlimentaria(cliente, nombre, request.tipo())));
    }

    @Transactional
    public void eliminar(Long idUsuario, Long idExclusion) {
        Cliente cliente = nutricionService.validarClienteActivo(idUsuario);
        ExclusionAlimentaria exclusion = repository.findByIdExclusionAndCliente_IdCliente(idExclusion, cliente.getIdCliente())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró ese alimento en tu lista."));
        repository.delete(exclusion);
    }

    List<ExclusionAlimentaria> delCliente(Long idCliente) {
        return repository.findAllByCliente_IdClienteOrderByTipoAscNombreAsc(idCliente);
    }

    /** Minúsculas y sin tildes para comparar nombres de alimentos. */
    static String normalizar(String texto) {
        return Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).strip();
    }

    /**
     * Indica si un texto (nombre de alimento o sugerencia) menciona lo excluido.
     * Tolera el plural simple: «nueces» coincide con «nuez» y «huevos» con «huevo».
     */
    static boolean menciona(String texto, String exclusion) {
        String t = " " + normalizar(texto).replaceAll("[^a-z0-9]+", " ") + " ";
        String e = normalizar(exclusion).replaceAll("[^a-z0-9]+", " ").strip();
        if (e.isEmpty()) return false;
        String raiz = e.endsWith("ces") ? e.substring(0, e.length() - 3) + "z"
                : e.endsWith("es") && e.length() > 4 ? e.substring(0, e.length() - 2)
                : e.endsWith("s") && e.length() > 3 ? e.substring(0, e.length() - 1) : e;
        return t.contains(" " + e) || t.contains(" " + raiz)
                || (raiz.endsWith("z") && t.contains(" " + raiz.substring(0, raiz.length() - 1) + "ces"));
    }

    private static ExclusionAlimentariaResponse respuesta(ExclusionAlimentaria e) {
        return new ExclusionAlimentariaResponse(e.getIdExclusion(), e.getNombre(), e.getTipo(), e.getFechaRegistro());
    }
}
