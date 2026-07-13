package com.gameforge.staff_service.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gameforge.staff_service.dto.PersonaRequestDTO;
import com.gameforge.staff_service.dto.PersonaResponseDTO;
import com.gameforge.staff_service.exception.RecursoNoEncontradoException;
import com.gameforge.staff_service.exception.ReglaDeNegocioException;
import com.gameforge.staff_service.mapper.PersonaMapper;
import com.gameforge.staff_service.model.Persona;
import com.gameforge.staff_service.repository.PersonaRepository;

@Service
@Transactional(readOnly = true)
public class PersonaService {

    private final PersonaRepository personaRepository;
    private final PersonaMapper personaMapper;

    public PersonaService(PersonaRepository personaRepository, PersonaMapper personaMapper) {
        this.personaRepository = personaRepository;
        this.personaMapper = personaMapper;
    }

    public List<PersonaResponseDTO> listar() {
        return personaRepository.findAll().stream()
                .map(personaMapper::toResponse)
                .toList();
    }

    public Persona buscarPorId(Long id) {
        return personaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la persona con id " + id));
    }

    public PersonaResponseDTO obtenerPorId(Long id) {
        return personaMapper.toResponse(buscarPorId(id));
    }

    public PersonaResponseDTO obtenerPorEmail(String email) {
        Persona persona = personaRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la persona con email " + email));
        return personaMapper.toResponse(persona);
    }

    @Transactional
    public PersonaResponseDTO crear(PersonaRequestDTO dto) {
        if (personaRepository.existsByEmail(dto.getEmail())) {
            throw new ReglaDeNegocioException("Ya existe una persona con el email " + dto.getEmail());
        }
        Persona persona = personaMapper.toEntity(dto);
        return personaMapper.toResponse(personaRepository.save(persona));
    }

    @Transactional
    public PersonaResponseDTO actualizar(Long id, PersonaRequestDTO dto) {
        Persona persona = buscarPorId(id);

        boolean emailTomadoPorOtra = personaRepository.findByEmail(dto.getEmail())
                .filter(otra -> !otra.getId().equals(id))
                .isPresent();

        if (emailTomadoPorOtra) {
            throw new ReglaDeNegocioException("El email " + dto.getEmail() + " ya pertenece a otra persona");
        }

        personaMapper.actualizarEntidad(persona, dto);
        return personaMapper.toResponse(persona);
    }

    @Transactional
    public void eliminar(Long id) {
        Persona persona = buscarPorId(id);
        personaRepository.delete(persona);
    }
}
