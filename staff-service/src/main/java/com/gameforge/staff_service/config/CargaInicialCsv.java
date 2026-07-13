package com.gameforge.staff_service.config;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.gameforge.staff_service.model.Persona;
import com.gameforge.staff_service.repository.PersonaRepository;

@Component
public class CargaInicialCsv implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaInicialCsv.class);
    private static final String ARCHIVO = "data/personas.csv";

    private final PersonaRepository personaRepository;

    public CargaInicialCsv(PersonaRepository personaRepository) {
        this.personaRepository = personaRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (personaRepository.count() > 0) {
            log.info("Carga inicial: ya hay personas en la base, no se carga el CSV");
            return;
        }

        List<Persona> personas = leerCsv();
        personaRepository.saveAll(personas);
        log.info("Carga inicial: {} personas cargadas desde {}", personas.size(), ARCHIVO);
    }

    private List<Persona> leerCsv() throws Exception {
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new ClassPathResource(ARCHIVO).getInputStream(), StandardCharsets.UTF_8))) {

            return lector.lines()
                    .skip(1)                       // el encabezado
                    .filter(linea -> !linea.isBlank())
                    .map(this::aPersona)
                    .toList();
        }
    }

    private Persona aPersona(String linea) {
        String[] campos = linea.split(",");
        Persona persona = new Persona();
        persona.setNombre(campos[0].trim());
        persona.setApellido(campos[1].trim());
        persona.setEmail(campos[2].trim());
        return persona;
    }
}
