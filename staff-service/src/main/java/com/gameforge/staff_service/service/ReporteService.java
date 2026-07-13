package com.gameforge.staff_service.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gameforge.staff_service.client.JuegoClient;
import com.gameforge.staff_service.client.dto.ConteoPorPersonaDTO;
import com.gameforge.staff_service.dto.LineaReporteDTO;
import com.gameforge.staff_service.model.Persona;
import com.gameforge.staff_service.repository.PersonaRepository;

@Service
@Transactional(readOnly = true)
public class ReporteService {

    private final JuegoClient juegoClient;
    private final PersonaRepository personaRepository;

    public ReporteService(JuegoClient juegoClient, PersonaRepository personaRepository) {
        this.juegoClient = juegoClient;
        this.personaRepository = personaRepository;
    }

    /** Reporte 1: cuantos juegos dirigio cada persona en un anio dado */
    public List<LineaReporteDTO> juegosDirigidos(Integer anio) {
        return armarLineasDeReporte(juegoClient.juegosDirigidos(anio));
    }

    /** Reporte 2: cuantos desafios reviso cada persona en un anio dado */
    public List<LineaReporteDTO> desafiosRevisados(Integer anio) {
        return armarLineasDeReporte(juegoClient.desafiosRevisados(anio));
    }

    /** Reporte 3: en cuantos juegos participo cada persona como disenador */
    public List<LineaReporteDTO> juegosComoDisenador() {
        return armarLineasDeReporte(juegoClient.juegosComoDisenador());
    }

    private List<LineaReporteDTO> armarLineasDeReporte(List<ConteoPorPersonaDTO> conteos) {
        List<Long> ids = conteos.stream()
                .map(ConteoPorPersonaDTO::getPersonaId)
                .toList();

        Map<Long, Persona> personasPorId = personaRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Persona::getId, Function.identity()));

        return conteos.stream()
                .filter(conteo -> personasPorId.containsKey(conteo.getPersonaId()))
                .map(conteo -> {
                    Persona persona = personasPorId.get(conteo.getPersonaId());
                    return new LineaReporteDTO(
                            persona.getId(),
                            persona.getNombre(),
                            persona.getApellido(),
                            persona.getEmail(),
                            conteo.getCantidad());
                })
                .sorted(Comparator.comparing(LineaReporteDTO::getCantidad).reversed())
                .toList();
    }
}
