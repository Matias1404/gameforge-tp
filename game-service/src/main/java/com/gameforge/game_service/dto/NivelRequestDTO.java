package com.gameforge.game_service.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NivelRequestDTO {

    @NotBlank(message = "El nombre del nivel es obligatorio")
    private String nombre;

    @NotNull(message = "La cantidad de desafios es obligatoria")
    private Integer cantidadDesafios;

    @NotNull(message = "El id del juego es obligatorio")
    private Long juegoId;

    @NotNull(message = "El id del tester es obligatorio")
    private Long testerId;

    @NotEmpty(message = "El nivel debe tener al menos un disenador")
    private List<Long> disenadorIds;
}
