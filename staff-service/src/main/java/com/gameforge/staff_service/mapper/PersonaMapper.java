package com.gameforge.staff_service.mapper;

import org.springframework.stereotype.Component;

import com.gameforge.staff_service.dto.PersonaRequestDTO;
import com.gameforge.staff_service.dto.PersonaResponseDTO;
import com.gameforge.staff_service.model.Persona;

@Component
public class PersonaMapper {

    public PersonaResponseDTO toResponse(Persona persona) {
        return new PersonaResponseDTO(
                persona.getId(),
                persona.getNombre(),
                persona.getApellido(),
                persona.getEmail());
    }

    public Persona toEntity(PersonaRequestDTO dto) {
        Persona persona = new Persona();
        persona.setNombre(dto.getNombre());
        persona.setApellido(dto.getApellido());
        persona.setEmail(dto.getEmail());
        return persona;
    }

    public void actualizarEntidad(Persona persona, PersonaRequestDTO dto) {
        persona.setNombre(dto.getNombre());
        persona.setApellido(dto.getApellido());
        persona.setEmail(dto.getEmail());
    }
}
