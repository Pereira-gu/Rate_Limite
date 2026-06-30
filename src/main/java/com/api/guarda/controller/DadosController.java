package com.api.guarda.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class DadosController {

    @GetMapping("/dados-pesados")
    public ResponseEntity<Map<String, String>> buscarDadosPesados() {
        return ResponseEntity.ok(Map.of(
                "status", "Sucesso",
                "mensagem", "Dados processados e retornados com segurança!"
        ));
    }
}