package com.infnet.farmacia.controller;

import com.infnet.farmacia.model.Alerta;
import com.infnet.farmacia.model.ErrorResponse;
import com.infnet.farmacia.service.AlertaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AlertaController {

    private final AlertaService alertaService;

    @PostMapping("/monitoramento/executar")
    public ResponseEntity<?> executarMonitoramento(@RequestHeader(value = "X-User-Role", required = false) String role) {
        if ("ADMINISTRADOR_UNIDADE".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("Apenas o Administrador Central pode disparar o monitoramento global."));
        }
        return ResponseEntity.ok(alertaService.executarMonitoramento());
    }

    @GetMapping("/alertas")
    public ResponseEntity<List<Alerta>> listar(
            @RequestParam(value = "unidadeId", required = false) Integer unidadeId,
            @RequestParam(value = "apenasAtivos", defaultValue = "false") boolean apenasAtivos,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Unidade-Id", required = false) Integer headerUnidadeId) {
        Integer filtro = "ADMINISTRADOR_UNIDADE".equals(role) ? headerUnidadeId : unidadeId;
        return ResponseEntity.ok(alertaService.listar(filtro, apenasAtivos));
    }

    @GetMapping("/alertas/{id}")
    public ResponseEntity<?> detalhar(@PathVariable("id") int id) {
        try {
            return ResponseEntity.ok(alertaService.detalhar(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(e.getMessage()));
        }
    }

    @PostMapping("/alertas/{id}/ajustar")
    public ResponseEntity<?> ajustar(
            @PathVariable("id") int id,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestBody Map<String, Object> body) {
        if ("ADMINISTRADOR_UNIDADE".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("Apenas o Administrador Central pode adiar ou encerrar alertas manualmente."));
        }
        try {
            String acao = body.get("acaoRealizada") != null ? body.get("acaoRealizada").toString() : null;
            String justificativa = body.get("justificativa") != null ? body.get("justificativa").toString() : null;
            int adminId = body.get("administradorCentralId") != null
                    ? ((Number) body.get("administradorCentralId")).intValue() : 1;
            return ResponseEntity.ok(alertaService.ajustarManualmente(id, acao, justificativa, adminId));
        } catch (IllegalArgumentException | NullPointerException | ClassCastException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/alertas/ajustes")
    public ResponseEntity<?> listarAjustes(@RequestHeader(value = "X-User-Role", required = false) String role) {
        if ("ADMINISTRADOR_UNIDADE".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("Historico de auditoria disponivel apenas para a Central."));
        }
        return ResponseEntity.ok(alertaService.listarAjustes());
    }
}
