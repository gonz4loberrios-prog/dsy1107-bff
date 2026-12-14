package com.dsy1107.bff;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class BffController {

    private static final ParameterizedTypeReference<Map<String, Object>> MAPA = new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<Map<String, Object>>> LISTA = new ParameterizedTypeReference<>() {};

    private final RestClient crud;
    private final CallerResolver callers;

    public BffController(RestClient crud, CallerResolver callers) {
        this.crud = crud;
        this.callers = callers;
    }

    @GetMapping("/catalogo")
    public List<Map<String, Object>> catalogo(HttpServletRequest req) {
        callers.resolve(req).require("ventas.read");
        List<Map<String, Object>> productos = crud.get().uri("/productos").retrieve().body(LISTA);
        return productos.stream().map(p -> {
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("sku", p.get("sku"));
            o.put("nombre", p.get("name"));
            o.put("precio", p.get("price"));
            return o;
        }).toList();
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> checkout(HttpServletRequest req, @Valid @RequestBody CheckoutRequest body) {
        Caller caller = callers.resolve(req);
        caller.require("ventas.write");

        Map<String, Object> r = crud.post().uri("/ventas")
                .header("X-Customer-Id", caller.userId())     // la identidad la pone el BFF, no el navegador
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(MAPA);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", r.get("id"));
        out.put("status", r.get("status"));
        return out;
    }

    @GetMapping("/ventas/{id}")
    public Map<String, Object> venta(HttpServletRequest req, @PathVariable UUID id) {
        Caller caller = callers.resolve(req);
        caller.require("ventas.read");

        Map<String, Object> v = crud.get().uri("/ventas/{id}", id).retrieve().body(MAPA);

        // Autorización contextual: solo el dueño ve su venta (404 para no revelar existencia)
        if (!caller.userId().equals(v.get("customer_id"))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", v.get("id"));
        out.put("status", v.get("status"));
        out.put("total", v.get("total"));
        out.put("motivoRechazo", v.get("reject_reason"));
        out.put("procesadaEn", v.get("processed_at"));
        return out;
    }

    @GetMapping("/ventas-procesadas")
    public List<Map<String, Object>> procesadas(HttpServletRequest req,
                                                @RequestParam(defaultValue = "propias") String alcance) {
        Caller caller = callers.resolve(req);
        caller.require("ventas.read");

        List<Map<String, Object>> filas;
        if ("todas".equals(alcance)) {
            caller.require("ventas.read.all");
            filas = crud.get().uri("/ventas/procesadas").retrieve().body(LISTA);
        } else {
            filas = crud.get().uri("/ventas/procesadas?customerId={c}", caller.userId())
                    .retrieve().body(LISTA);
        }
        return filas.stream().map(f -> {
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("id", f.get("id"));
            o.put("tienda", f.get("store_id"));
            o.put("total", f.get("total"));
            o.put("fechaVenta", f.get("event_time"));
            o.put("procesadaEn", f.get("processed_at"));
            return o;
        }).toList();
    }
}
