package com.dsy1107.bff;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class CallerResolver {

    private final boolean devAuth;

    public CallerResolver(@Value("${app.security.dev-auth:false}") boolean devAuth) {
        this.devAuth = devAuth;
    }

    public Caller resolve(HttpServletRequest req) {
        if (!devAuth) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Autenticación no configurada: falta validar el JWT (paso Entra ID)");
        }
        String user = req.getHeader("X-Dev-User");
        if (user == null || user.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Falta identidad");
        }
        String scopes = req.getHeader("X-Dev-Scopes");
        Set<String> set = (scopes == null || scopes.isBlank())
                ? Set.of()
                : new HashSet<>(Arrays.asList(scopes.trim().split("\\s+")));
        return new Caller(user.trim(), set);
    }
}
