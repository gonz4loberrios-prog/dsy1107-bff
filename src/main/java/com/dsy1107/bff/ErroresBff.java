package com.dsy1107.bff;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

@RestControllerAdvice
public class ErroresBff {

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Map<String, Object>> remoto(RestClientResponseException e) {
        HttpStatusCode status = e.getStatusCode().is5xxServerError()
                ? HttpStatus.BAD_GATEWAY : e.getStatusCode();
        return ResponseEntity.status(status).body(Map.of("error", "Error del servicio de ventas"));
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, Object>> noDisponible(ResourceAccessException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Servicio de ventas no disponible"));
    }
}
