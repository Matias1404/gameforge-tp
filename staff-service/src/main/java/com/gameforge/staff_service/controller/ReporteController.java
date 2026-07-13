package com.gameforge.staff_service.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gameforge.staff_service.dto.LineaReporteDTO;
import com.gameforge.staff_service.service.ReporteService;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/juegos-dirigidos")
    public ResponseEntity<List<LineaReporteDTO>> juegosDirigidos(@RequestParam Integer anio) {
        return ResponseEntity.ok(reporteService.juegosDirigidos(anio));
    }

    @GetMapping("/desafios-revisados")
    public ResponseEntity<List<LineaReporteDTO>> desafiosRevisados(@RequestParam Integer anio) {
        return ResponseEntity.ok(reporteService.desafiosRevisados(anio));
    }

    @GetMapping("/juegos-como-disenador")
    public ResponseEntity<List<LineaReporteDTO>> juegosComoDisenador() {
        return ResponseEntity.ok(reporteService.juegosComoDisenador());
    }
}
