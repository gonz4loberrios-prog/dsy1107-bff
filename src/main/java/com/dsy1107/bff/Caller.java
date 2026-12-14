package com.dsy1107.bff;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public record Caller(String userId, Set<String> scopes) {

    public void require(String scope) {
        if (!scopes.contains(scope)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Falta el scope " + scope);
        }
    }
}
