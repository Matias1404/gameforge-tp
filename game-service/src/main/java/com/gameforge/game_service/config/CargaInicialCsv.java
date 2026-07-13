package com.gameforge.game_service.config;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.gameforge.game_service.client.PersonaClient;
import com.gameforge.game_service.model.Juego;
import com.gameforge.game_service.model.Nivel;
import com.gameforge.game_service.repository.JuegoRepository;

@Component
public class CargaInicialCsv implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaInicialCsv.class);

    private final JuegoRepository juegoRepository;
    private final PersonaClient personaClient;

    private final Map<String, Long> idsPorEmail = new HashMap<>();

    public CargaInicialCsv(JuegoRepository juegoRepository, PersonaClient personaClient) {
        this.juegoRepository = juegoRepository;
        this.personaClient = personaClient;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (juegoRepository.count() > 0) {
            log.info("Carga inicial: ya hay juegos en la base, no se carga el CSV");
            return;
        }

        try {
            cargarJuegos();
            cargarNiveles();
        } catch (Exception e) {
            log.error("Carga inicial FALLIDA: {}. ¿Esta levantado staff-service?", e.getMessage());
        }
    }

    private void cargarJuegos() throws Exception {
        List<String> lineas = leer("data/juegos.csv");

        for (String linea : lineas) {
            String[] c = linea.split(",");
            String titulo = c[0].trim();
            Integer anio = Integer.valueOf(c[1].trim());
            Long directorId = resolverEmail(c[2].trim());

            juegoRepository.save(new Juego(titulo, anio, directorId));
        }
        log.info("Carga inicial: {} juegos cargados", lineas.size());
    }

    private void cargarNiveles() throws Exception {
        List<String> lineas = leer("data/niveles.csv");

        for (String linea : lineas) {
            String[] c = linea.split(",");
            String nombre = c[0].trim();
            Integer desafios = Integer.valueOf(c[1].trim());
            String tituloJuego = c[2].trim();
            Long testerId = resolverEmail(c[3].trim());

            Juego juego = juegoRepository.findByTitulo(tituloJuego)
                    .orElseThrow(() -> new IllegalStateException(
                            "niveles.csv referencia un juego que no esta en juegos.csv: " + tituloJuego));

            Nivel nivel = new Nivel(nombre, desafios, testerId);
            juego.agregarNivel(nivel);

            for (String email : c[4].trim().split(";")) {
                nivel.agregarDisenador(resolverEmail(email.trim()));
            }

            juegoRepository.save(juego);
        }
        log.info("Carga inicial: {} niveles cargados", lineas.size());
    }

    private Long resolverEmail(String email) {
        return idsPorEmail.computeIfAbsent(email, e -> personaClient.obtenerPorEmail(e).getId());
    }

    private List<String> leer(String archivo) throws Exception {
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new ClassPathResource(archivo).getInputStream(), StandardCharsets.UTF_8))) {

            return lector.lines()
                    .skip(1)
                    .filter(linea -> !linea.isBlank())
                    .toList();
        }
    }
}
