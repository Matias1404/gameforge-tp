package com.gameforge.game_service.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NivelResponseDTO {

    private Long id;
    private String nombre;
    private Integer cantidadDesafios;
    private Long juegoId;
    private Long testerId;

    private List<Long> disenadorIds;
}
