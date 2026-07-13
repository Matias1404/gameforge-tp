package com.gameforge.game_service.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gameforge.game_service.dto.NivelRequestDTO;
import com.gameforge.game_service.dto.NivelResponseDTO;
import com.gameforge.game_service.service.NivelService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/niveles")
public class NivelController {

    private final NivelService nivelService;

    public NivelController(NivelService nivelService) {
        this.nivelService = nivelService;
    }

    @GetMapping
    public ResponseEntity<List<NivelResponseDTO>> listar(@RequestParam(required = false) Long juegoId) {
        List<NivelResponseDTO> niveles = (juegoId == null)
                ? nivelService.listar()
                : nivelService.listarPorJuego(juegoId);
        return ResponseEntity.ok(niveles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NivelResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(nivelService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<NivelResponseDTO> crear(@Valid @RequestBody NivelRequestDTO dto) {
        NivelResponseDTO creado = nivelService.crear(dto);
        return ResponseEntity.created(URI.create("/api/niveles/" + creado.getId())).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NivelResponseDTO> actualizar(@PathVariable Long id, @Valid @RequestBody NivelRequestDTO dto) {
        return ResponseEntity.ok(nivelService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        nivelService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
