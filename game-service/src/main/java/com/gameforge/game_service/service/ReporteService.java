package com.gameforge.game_service.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gameforge.game_service.dto.ConteoPorPersonaDTO;
import com.gameforge.game_service.repository.JuegoRepository;
import com.gameforge.game_service.repository.NivelDisenadorRepository;
import com.gameforge.game_service.repository.NivelRepository;

@Service
@Transactional(readOnly = true)
public class ReporteService {

    private final JuegoRepository juegoRepository;
    private final NivelRepository nivelRepository;
    private final NivelDisenadorRepository nivelDisenadorRepository;

    public ReporteService(JuegoRepository juegoRepository, NivelRepository nivelRepository,
            NivelDisenadorRepository nivelDisenadorRepository) {
        this.juegoRepository = juegoRepository;
        this.nivelRepository = nivelRepository;
        this.nivelDisenadorRepository = nivelDisenadorRepository;
    }

    /** Reporte 1: cuantos juegos dirigio cada persona en un anio dado */
    public List<ConteoPorPersonaDTO> juegosDirigidos(Integer anio) {
        return juegoRepository.contarJuegosDirigidosPorAnio(anio);
    }

    /** Reporte 2: cuantos desafios reviso cada persona (como tester) en un anio */
    public List<ConteoPorPersonaDTO> desafiosRevisados(Integer anio) {
        return nivelRepository.sumarDesafiosRevisadosPorAnio(anio);
    }

    /** Reporte 3: en cuantos juegos participo cada persona como disenador */
    public List<ConteoPorPersonaDTO> juegosComoDisenador() {
        return nivelDisenadorRepository.contarJuegosPorDisenador();
    }
}
