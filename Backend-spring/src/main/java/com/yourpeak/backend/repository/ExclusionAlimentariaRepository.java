package com.yourpeak.backend.repository;

import com.yourpeak.backend.model.ExclusionAlimentaria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExclusionAlimentariaRepository extends JpaRepository<ExclusionAlimentaria, Long> {

    List<ExclusionAlimentaria> findAllByCliente_IdClienteOrderByTipoAscNombreAsc(Long idCliente);

    Optional<ExclusionAlimentaria> findByIdExclusionAndCliente_IdCliente(Long idExclusion, Long idCliente);
}
