package com.gameforge.game_service.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.gameforge.game_service.dto.NivelResponseDTO;
import com.gameforge.game_service.model.Nivel;
import com.gameforge.game_service.model.NivelDisenador;

@Component
public class NivelMapper {

    public NivelResponseDTO toResponse(Nivel nivel) {
        List<Long> disenadorIds = nivel.getDisenadores().stream()
                .map(NivelDisenador::getDisenadorId)
                .toList();

        return new NivelResponseDTO(
                nivel.getId(),
                nivel.getNombre(),
                nivel.getCantidadDesafios(),
                nivel.getJuego().getId(),
                nivel.getTesterId(),
                disenadorIds);
    }
}
