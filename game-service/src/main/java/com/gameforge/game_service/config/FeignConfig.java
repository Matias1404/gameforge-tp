package com.gameforge.game_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gameforge.game_service.exception.ReglaDeNegocioException;
import com.gameforge.game_service.exception.ServicioNoDisponibleException;

import feign.Response;
import feign.codec.ErrorDecoder;

@Configuration
public class FeignConfig {

    @Bean
    public ErrorDecoder errorDecoder() {
        return (metodo, respuesta) -> traducir(respuesta);
    }

    private RuntimeException traducir(Response respuesta) {
        if (respuesta.status() == 404) {
            return new ReglaDeNegocioException("No existe la persona con id " + idPedido(respuesta));
        }
        return new ServicioNoDisponibleException("staff-service respondio con un error inesperado (HTTP " + respuesta.status() + ")");
    }

    private String idPedido(Response respuesta) {
        String url = respuesta.request().url();
        return url.substring(url.lastIndexOf('/') + 1);
    }
}
