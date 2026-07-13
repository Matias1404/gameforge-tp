package com.gameforge.game_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.gameforge.game_service.client.dto.PersonaDTO;

@FeignClient(name = "staff-service", url = "${services.staff.url}")
public interface PersonaClient {

    @GetMapping("/api/personas/{id}")
    PersonaDTO obtenerPorId(@PathVariable("id") Long id);

    @GetMapping("/api/personas/buscar")
    PersonaDTO obtenerPorEmail(@RequestParam("email") String email);
}
