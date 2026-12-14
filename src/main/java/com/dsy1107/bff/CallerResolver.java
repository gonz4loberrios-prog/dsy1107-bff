package com.dsy1107.bff;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class CallerResolver {

    public Caller resolve(HttpServletRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken token)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        Jwt jwt = token.getToken();

        String usuario = jwt.getClaimAsString("oid");      // id estable del usuario en el tenant
        if (usuario == null) {
            usuario = jwt.getSubject();
        }
        String scp = jwt.getClaimAsString("scp");           // scopes delegados, separados por espacio
        Set<String> scopes = (scp == null || scp.isBlank())
                ? Set.of()
                : new HashSet<>(Arrays.asList(scp.trim().split("\\s+")));

        return new Caller(usuario, scopes);
    }
}
