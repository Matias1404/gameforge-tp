package com.gameforge.game_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gameforge.game_service.dto.ConteoPorPersonaDTO;
import com.gameforge.game_service.model.Juego;

@Repository
public interface JuegoRepository extends JpaRepository<Juego, Long> {

    Optional<Juego> findByTitulo(String titulo);

    @Query("""
            SELECT new com.gameforge.game_service.dto.ConteoPorPersonaDTO(j.directorId, COUNT(j))
            FROM Juego j
            WHERE j.anioLanzamiento = :anio
            GROUP BY j.directorId
            """)
    List<ConteoPorPersonaDTO> contarJuegosDirigidosPorAnio(@Param("anio") Integer anio);
}
