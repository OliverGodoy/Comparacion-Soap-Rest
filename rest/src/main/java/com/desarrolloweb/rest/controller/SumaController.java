package com.desarrolloweb.rest.controller;

import com.desarrolloweb.rest.dto.SumaRequest;
import com.desarrolloweb.rest.dto.SumaResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/suma")
public class SumaController {

    // POST /api/suma  con body JSON: { "numero1": 5, "numero2": 3 }
    @PostMapping
    public ResponseEntity<SumaResponse> sumar(@RequestBody SumaRequest request) {
        double resultado = request.getNumero1() + request.getNumero2();
        return ResponseEntity.ok(new SumaResponse(resultado));
    }

    // GET /api/suma/5/3
    @GetMapping("/{numero1}/{numero2}")
    public ResponseEntity<SumaResponse> sumarPorUrl(@PathVariable double numero1,
                                                    @PathVariable double numero2) {
        double resultado = numero1 + numero2;
        return ResponseEntity.ok(new SumaResponse(resultado));
    }
}