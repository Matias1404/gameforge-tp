package com.gameforge.game_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JuegoResponseDTO {
    private Long id;
    private String titulo;
    private Integer anioLanzamiento;
    private Long directorId;
    private int cantidadNiveles;
}
