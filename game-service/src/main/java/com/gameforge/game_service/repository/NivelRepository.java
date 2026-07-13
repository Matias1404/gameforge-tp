package com.gameforge.game_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gameforge.game_service.dto.ConteoPorPersonaDTO;
import com.gameforge.game_service.model.Nivel;

@Repository
public interface NivelRepository extends JpaRepository<Nivel, Long> {

    List<Nivel> findByJuegoId(Long juegoId);

    @Query("""
            SELECT new com.gameforge.game_service.dto.ConteoPorPersonaDTO(n.testerId, SUM(n.cantidadDesafios))
            FROM Nivel n
            WHERE n.juego.anioLanzamiento = :anio
            GROUP BY n.testerId
            """)
    List<ConteoPorPersonaDTO> sumarDesafiosRevisadosPorAnio(@Param("anio") Integer anio);
}
