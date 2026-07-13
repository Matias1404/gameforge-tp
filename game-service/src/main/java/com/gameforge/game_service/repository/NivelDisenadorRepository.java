package com.gameforge.game_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.gameforge.game_service.dto.ConteoPorPersonaDTO;
import com.gameforge.game_service.model.NivelDisenador;

@Repository
public interface NivelDisenadorRepository extends JpaRepository<NivelDisenador, Long> {

    @Query("""
            SELECT new com.gameforge.game_service.dto.ConteoPorPersonaDTO(nd.disenadorId, COUNT(DISTINCT nd.nivel.juego.id))
            FROM NivelDisenador nd
            GROUP BY nd.disenadorId
            """)
    List<ConteoPorPersonaDTO> contarJuegosPorDisenador();
}
