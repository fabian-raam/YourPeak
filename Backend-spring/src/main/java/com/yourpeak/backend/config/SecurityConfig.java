package com.yourpeak.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import jakarta.servlet.DispatcherType;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) {

        var registro = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/auth/registro");
        var login = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/auth/login");
        var usuarioInterno = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/auth/usuarios/{idUsuario}");
        var listarPendientes = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/clientes/pendientes");
        var obtenerPendiente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/clientes/pendientes/{idCliente}");
        var listarClientesActivos = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/clientes/activos");
        var listarClientesInactivos = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/clientes/inactivos");
        var consultarResumenAdministrador = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/resumen");
        var listarEntrenamientosAdministrador = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/entrenamientos");
        var consultarEntrenamientoAdministrador = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/entrenamientos/{idCliente}");
        var listarPlanes = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/planes-membresia");
        var obtenerPlan = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/planes-membresia/{idPlan}");
        var crearPlan = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/admin/planes-membresia");
        var actualizarPlan = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.PUT, "/api/admin/planes-membresia/{idPlan}");
        var cambiarEstadoPlan = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.PATCH, "/api/admin/planes-membresia/{idPlan}/estado");
        var listarEjercicios = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/ejercicios");
        var listarCatalogosEjercicio = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/ejercicios/catalogos");
        var obtenerEjercicio = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/ejercicios/{idEjercicio}");
        var crearEjercicio = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/admin/ejercicios");
        var actualizarEjercicio = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.PUT, "/api/admin/ejercicios/{idEjercicio}");
        var cambiarEstadoEjercicio = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.PATCH, "/api/admin/ejercicios/{idEjercicio}/estado");
        var listarAlimentos = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/alimentos");
        var obtenerAlimento = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/alimentos/{idAlimento}");
        var crearAlimento = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/admin/alimentos");
        var actualizarAlimento = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.PUT, "/api/admin/alimentos/{idAlimento}");
        var listarMembresiasCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/admin/clientes/{idCliente}/membresias");
        var renovarMembresiaCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/admin/clientes/{idCliente}/membresias");
        var consultarDisponibilidadCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/cliente/disponibilidad");
        var actualizarDisponibilidadCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.PUT, "/api/cliente/disponibilidad");
        var consultarPerfilCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/cliente/perfil");
        var actualizarPerfilCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.PUT, "/api/cliente/perfil");
        var consultarRutinaCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/cliente/rutina");
        var actualizarRutinaCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.PUT, "/api/cliente/rutina");
        var listarEjerciciosRutinaCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/cliente/rutina/ejercicios");
        var generarRutinaCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/cliente/rutina/generar");
        var completarEjercicioCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/cliente/rutina/ejercicios/{idPlanEjercicio}/completar");
        var consultarNutricionCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/cliente/nutricion");
        var listarAlimentosCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/cliente/nutricion/alimentos");
        var registrarIngestaCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/cliente/nutricion/ingestas");
        var actualizarIngestaCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.PUT, "/api/cliente/nutricion/ingestas/{idIngesta}");
        var eliminarIngestaCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.DELETE, "/api/cliente/nutricion/ingestas/{idIngesta}");
        var consultarProgresoCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, "/api/cliente/progreso");
        var registrarProgresoCliente = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/cliente/progreso/peso");

        http
                // Esta API no usa cookies ni sesión para autenticar solicitudes.
                // Las operaciones internas se protegen con la API key y la validación
                // del administrador en sus servicios.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .requestCache(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // Permite que Spring complete el despacho interno de errores
                        // y conserve el código HTTP real (por ejemplo, 409 Conflict).
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(
                                registro,
                                login,
                                usuarioInterno,
                                PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/auth/google"),
                                PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/auth/google/mobile/challenge"),
                                PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/auth/google/mobile/login"),
                                PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/auth/google/mobile/complete"),
                                listarPendientes,
                                obtenerPendiente,
                                listarClientesActivos,
                                listarClientesInactivos,
                                consultarResumenAdministrador,
                                listarEntrenamientosAdministrador,
                                consultarEntrenamientoAdministrador,
                                listarPlanes,
                                obtenerPlan,
                                crearPlan,
                                actualizarPlan,
                                cambiarEstadoPlan,
                                listarEjercicios,
                                listarCatalogosEjercicio,
                                obtenerEjercicio,
                                crearEjercicio,
                                actualizarEjercicio,
                                cambiarEstadoEjercicio,
                                listarAlimentos,
                                obtenerAlimento,
                                crearAlimento,
                                actualizarAlimento,
                                listarMembresiasCliente,
                                renovarMembresiaCliente,
                                consultarDisponibilidadCliente,
                                actualizarDisponibilidadCliente,
                                consultarPerfilCliente,
                                PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/api/cliente/perfil/membresias"),
                                actualizarPerfilCliente,
                                consultarRutinaCliente,
                                actualizarRutinaCliente,
                                listarEjerciciosRutinaCliente,
                                generarRutinaCliente,
                                completarEjercicioCliente,
                                consultarNutricionCliente,
                                listarAlimentosCliente,
                                registrarIngestaCliente,
                                actualizarIngestaCliente,
                                eliminarIngestaCliente,
                                consultarProgresoCliente,
                                registrarProgresoCliente
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/admin/clientes/*/aprobar").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/admin/clientes/*/rechazar").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/admin/actividad").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/ejercicios/imagenes/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/cliente/solicitud").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/cliente/solicitud").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/cliente/asistente").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/cliente/nutricion/exclusiones").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/cliente/nutricion/exclusiones").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/cliente/nutricion/exclusiones/*").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/cliente/nutricion/sugerencias").permitAll()
                        .anyRequest().denyAll()
                );

        return http.build();
    }
}
