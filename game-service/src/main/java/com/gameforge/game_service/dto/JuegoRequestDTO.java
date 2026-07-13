package com.gameforge.game_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JuegoRequestDTO {

    @NotBlank(message = "El titulo es obligatorio")
    private String titulo;

    @NotNull(message = "El anio de lanzamiento es obligatorio")
    private Integer anioLanzamiento;

    @NotNull(message = "El id del director es obligatorio")
    private Long directorId;
}
