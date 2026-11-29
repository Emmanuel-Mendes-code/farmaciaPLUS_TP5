package com.infnet.farmacia.controller;

import com.infnet.farmacia.model.ErrorResponse;
import com.infnet.farmacia.service.ParametroAlertaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/parametros")
@RequiredArgsConstructor
public class ParametroAlertaController {

    private final ParametroAlertaService parametroService;

    @GetMapping
    public ResponseEntity<?> listar(@RequestHeader(value = "X-User-Role", required = false) String role) {
        if ("ADMINISTRADOR_UNIDADE".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("Apenas o Administrador Central pode gerenciar parametros de alerta."));
        }
        return ResponseEntity.ok(parametroService.listarTodos());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable("id") int id,
            @RequestParam(value = "adminCentralId", defaultValue = "1") int adminCentralId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestBody Map<String, Object> body) {
        if ("ADMINISTRADOR_UNIDADE".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("Apenas o Administrador Central pode alterar parametros de alerta."));
        }
        try {
            int estoqueMinimo = ((Number) body.get("estoqueMinimo")).intValue();
            int diasAlertaValidade = ((Number) body.get("diasAlertaValidade")).intValue();
            return ResponseEntity.ok(parametroService.atualizar(id, estoqueMinimo, diasAlertaValidade, adminCentralId));
        } catch (IllegalArgumentException | NullPointerException | ClassCastException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
}
