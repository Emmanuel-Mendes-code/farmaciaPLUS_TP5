package com.infnet.farmacia.controller;

import com.infnet.farmacia.model.ErrorResponse;
import com.infnet.farmacia.model.Notificacao;
import com.infnet.farmacia.model.Produto;
import com.infnet.farmacia.model.Unidade;
import com.infnet.farmacia.service.UnidadeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UnidadeController {

    private final UnidadeService unidadeService;

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(unidadeService.autenticar(body.get("email"), body.get("senha")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/unidades")
    public ResponseEntity<List<Unidade>> listarUnidades(
            @RequestParam(value = "unidadeId", required = false) Integer unidadeId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Unidade-Id", required = false) Integer headerUnidadeId) {
        Integer filtro = "ADMINISTRADOR_UNIDADE".equals(role) ? headerUnidadeId : unidadeId;
        return ResponseEntity.ok(unidadeService.listarUnidades(filtro));
    }

    @GetMapping("/produtos")
    public ResponseEntity<List<Produto>> listarProdutos() {
        return ResponseEntity.ok(unidadeService.listarProdutos());
    }

    @GetMapping("/notificacoes")
    public ResponseEntity<List<Notificacao>> listarNotificacoes(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Unidade-Id", required = false) Integer headerUnidadeId) {
        Integer filtro = "ADMINISTRADOR_UNIDADE".equals(role) ? headerUnidadeId : null;
        return ResponseEntity.ok(unidadeService.listarNotificacoes(filtro));
    }
}
