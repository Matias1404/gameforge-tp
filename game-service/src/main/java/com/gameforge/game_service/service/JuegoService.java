package com.gameforge.game_service.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gameforge.game_service.client.PersonaClient;
import com.gameforge.game_service.dto.JuegoRequestDTO;
import com.gameforge.game_service.dto.JuegoResponseDTO;
import com.gameforge.game_service.exception.RecursoNoEncontradoException;
import com.gameforge.game_service.mapper.JuegoMapper;
import com.gameforge.game_service.model.Juego;
import com.gameforge.game_service.repository.JuegoRepository;

@Service
@Transactional(readOnly = true)
public class JuegoService {

    private final JuegoRepository juegoRepository;
    private final JuegoMapper juegoMapper;
    private final PersonaClient personaClient;

    public JuegoService(JuegoRepository juegoRepository, JuegoMapper juegoMapper, PersonaClient personaClient) {
        this.juegoRepository = juegoRepository;
        this.juegoMapper = juegoMapper;
        this.personaClient = personaClient;
    }

    public List<JuegoResponseDTO> listar() {
        return juegoRepository.findAll().stream()
                .map(juegoMapper::toResponse)
                .toList();
    }

    public Juego buscarPorId(Long id) {
        return juegoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No existe el juego con id " + id));
    }

    public JuegoResponseDTO obtenerPorId(Long id) {
        return juegoMapper.toResponse(buscarPorId(id));
    }

    @Transactional
    public JuegoResponseDTO crear(JuegoRequestDTO dto) {
        personaClient.obtenerPorId(dto.getDirectorId());

        Juego juego = juegoMapper.toEntity(dto);
        return juegoMapper.toResponse(juegoRepository.save(juego));
    }

    @Transactional
    public JuegoResponseDTO actualizar(Long id, JuegoRequestDTO dto) {
        Juego juego = buscarPorId(id);
        personaClient.obtenerPorId(dto.getDirectorId());
        juegoMapper.actualizarEntidad(juego, dto);
        return juegoMapper.toResponse(juego);
    }

    @Transactional
    public void eliminar(Long id) {
        Juego juego = buscarPorId(id);
        juegoRepository.delete(juego);
    }
}
