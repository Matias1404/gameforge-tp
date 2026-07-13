package com.gameforge.game_service.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gameforge.game_service.client.PersonaClient;
import com.gameforge.game_service.dto.NivelRequestDTO;
import com.gameforge.game_service.dto.NivelResponseDTO;
import com.gameforge.game_service.exception.RecursoNoEncontradoException;
import com.gameforge.game_service.exception.ReglaDeNegocioException;
import com.gameforge.game_service.mapper.NivelMapper;
import com.gameforge.game_service.model.Juego;
import com.gameforge.game_service.model.Nivel;
import com.gameforge.game_service.repository.NivelRepository;

@Service
@Transactional(readOnly = true)
public class NivelService {

    private final NivelRepository nivelRepository;
    private final JuegoService juegoService;
    private final NivelMapper nivelMapper;
    private final PersonaClient personaClient;

    public NivelService(NivelRepository nivelRepository, JuegoService juegoService, NivelMapper nivelMapper,
            PersonaClient personaClient) {
        this.nivelRepository = nivelRepository;
        this.juegoService = juegoService;
        this.nivelMapper = nivelMapper;
        this.personaClient = personaClient;
    }

    private void validarPersonas(NivelRequestDTO dto) {
        personaClient.obtenerPorId(dto.getTesterId());
        dto.getDisenadorIds().forEach(personaClient::obtenerPorId);
    }

    public List<NivelResponseDTO> listar() {
        return nivelRepository.findAll().stream()
                .map(nivelMapper::toResponse)
                .toList();
    }

    public List<NivelResponseDTO> listarPorJuego(Long juegoId) {
        juegoService.buscarPorId(juegoId);

        return nivelRepository.findByJuegoId(juegoId).stream()
                .map(nivelMapper::toResponse)
                .toList();
    }

    public Nivel buscarPorId(Long id) {
        return nivelRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No existe el nivel con id " + id));
    }

    public NivelResponseDTO obtenerPorId(Long id) {
        return nivelMapper.toResponse(buscarPorId(id));
    }

    @Transactional
    public NivelResponseDTO crear(NivelRequestDTO dto) {
        Juego juego = juegoService.buscarPorId(dto.getJuegoId());

        validarPersonas(dto);

        Nivel nivel = new Nivel(dto.getNombre(), dto.getCantidadDesafios(), dto.getTesterId());
        juego.agregarNivel(nivel);
        dto.getDisenadorIds().forEach(nivel::agregarDisenador);

        return nivelMapper.toResponse(nivelRepository.save(nivel));
    }

    @Transactional
    public NivelResponseDTO actualizar(Long id, NivelRequestDTO dto) {
        Nivel nivel = buscarPorId(id);

        if (!nivel.getJuego().getId().equals(dto.getJuegoId())) {
            throw new ReglaDeNegocioException("Un nivel no puede cambiar de juego");
        }

        validarPersonas(dto);

        nivel.setNombre(dto.getNombre());
        nivel.setCantidadDesafios(dto.getCantidadDesafios());
        nivel.setTesterId(dto.getTesterId());

        List<Long> nuevos = dto.getDisenadorIds();
        nivel.getDisenadores().removeIf(d -> !nuevos.contains(d.getDisenadorId()));
        nuevos.forEach(nivel::agregarDisenador);

        return nivelMapper.toResponse(nivel);
    }

    @Transactional
    public void eliminar(Long id) {
        Nivel nivel = buscarPorId(id);
        nivel.getJuego().getNiveles().remove(nivel);
        nivelRepository.delete(nivel);
    }
}
