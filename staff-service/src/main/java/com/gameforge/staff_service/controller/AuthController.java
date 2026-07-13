package com.gameforge.staff_service.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gameforge.staff_service.dto.LoginRequestDTO;
import com.gameforge.staff_service.dto.TokenResponseDTO;
import com.gameforge.staff_service.exception.CredencialesInvalidasException;
import com.gameforge.staff_service.security.JwtService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwtService;
    private final String usuarioValido;
    private final String passwordValida;

    public AuthController(JwtService jwtService, @Value("${app.usuario}") String usuarioValido, @Value("${app.password}") String passwordValida) {
        this.jwtService = jwtService;
        this.usuarioValido = usuarioValido;
        this.passwordValida = passwordValida;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        boolean credencialesOk = usuarioValido.equals(dto.getUsuario())
                && passwordValida.equals(dto.getPassword());

        if (!credencialesOk) {
            throw new CredencialesInvalidasException("Usuario o contraseña incorrectos");
        }

        String token = jwtService.generarToken(dto.getUsuario());
        return ResponseEntity.ok(new TokenResponseDTO(token, "Bearer", dto.getUsuario()));
    }
}
