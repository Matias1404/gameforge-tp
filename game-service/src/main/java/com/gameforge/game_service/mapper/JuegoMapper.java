package com.gameforge.game_service.mapper;

import org.springframework.stereotype.Component;

import com.gameforge.game_service.dto.JuegoRequestDTO;
import com.gameforge.game_service.dto.JuegoResponseDTO;
import com.gameforge.game_service.model.Juego;

@Component
public class JuegoMapper {

    public JuegoResponseDTO toResponse(Juego juego) {
        return new JuegoResponseDTO(
                juego.getId(),
                juego.getTitulo(),
                juego.getAnioLanzamiento(),
                juego.getDirectorId(),
                juego.getNiveles().size());
    }

    public Juego toEntity(JuegoRequestDTO dto) {
        return new Juego(dto.getTitulo(), dto.getAnioLanzamiento(), dto.getDirectorId());
    }

    public void actualizarEntidad(Juego juego, JuegoRequestDTO dto) {
        juego.setTitulo(dto.getTitulo());
        juego.setAnioLanzamiento(dto.getAnioLanzamiento());
        juego.setDirectorId(dto.getDirectorId());
    }
}
