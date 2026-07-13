package com.gameforge.staff_service.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.gameforge.staff_service.client.dto.ConteoPorPersonaDTO;

@FeignClient(name = "game-service", url = "${services.game.url}")
public interface JuegoClient {

    @GetMapping("/api/reportes/juegos-dirigidos")
    List<ConteoPorPersonaDTO> juegosDirigidos(@RequestParam("anio") Integer anio);

    @GetMapping("/api/reportes/desafios-revisados")
    List<ConteoPorPersonaDTO> desafiosRevisados(@RequestParam("anio") Integer anio);

    @GetMapping("/api/reportes/juegos-como-disenador")
    List<ConteoPorPersonaDTO> juegosComoDisenador();
}
