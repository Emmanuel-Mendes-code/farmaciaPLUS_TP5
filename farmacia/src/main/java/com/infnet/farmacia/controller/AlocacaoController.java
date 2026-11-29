package com.infnet.farmacia.controller;

import com.infnet.farmacia.model.Alocacao;
import com.infnet.farmacia.model.ErrorResponse;
import com.infnet.farmacia.service.AlocacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/alocacoes")
@RequiredArgsConstructor
public class AlocacaoController {

    private final AlocacaoService alocacaoService;

    @GetMapping
    public ResponseEntity<List<Alocacao>> listar(
            @RequestParam(value = "unidadeId", required = false) Integer unidadeId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Unidade-Id", required = false) Integer headerUnidadeId) {
        Integer filtro = "ADMINISTRADOR_UNIDADE".equals(role) ? headerUnidadeId : unidadeId;
        return ResponseEntity.ok(alocacaoService.listar(filtro));
    }

    @PostMapping
    public ResponseEntity<?> criar(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestBody Map<String, Object> body) {
        if ("ADMINISTRADOR_UNIDADE".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("Apenas o Administrador Central pode criar alocacoes."));
        }
        try {
            int alertaId = ((Number) body.get("alertaId")).intValue();
            int quantidade = ((Number) body.get("quantidade")).intValue();
            String rastreio = body.get("codigoRastreio") != null ? body.get("codigoRastreio").toString() : "";
            LocalDate previsao = LocalDate.parse(body.get("dataPrevisaoEntrega").toString());
            int adminId = body.get("adminCentralId") != null ? ((Number) body.get("adminCentralId")).intValue() : 1;
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(alocacaoService.criar(alertaId, quantidade, rastreio, previsao, adminId));
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/concluir")
    public ResponseEntity<?> concluir(
            @PathVariable("id") int id,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Unidade-Id", required = false) Integer headerUnidadeId,
            @RequestBody Map<String, Object> body) {
        if ("ADMINISTRADOR_CENTRAL".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("A confirmacao de recebimento deve ser feita pelo gerente da filial."));
        }
        try {
            int qtdRecebida = ((Number) body.get("quantidadeRecebida")).intValue();
            String obs = body.get("observacaoDivergencia") != null ? body.get("observacaoDivergencia").toString() : "";
            int adminId = body.get("adminUnidadeId") != null ? ((Number) body.get("adminUnidadeId")).intValue() : 2;
            return ResponseEntity.ok(alocacaoService.concluir(id, qtdRecebida, obs, adminId, headerUnidadeId));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(e.getMessage()));
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(e.getMessage()));
        }
    }
}
