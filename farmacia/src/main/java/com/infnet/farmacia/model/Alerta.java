package com.infnet.farmacia.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Alerta {
    private int id;
    private int unidadeId;
    private String unidadeNome;
    private int produtoId;
    private String produtoNome;
    private String lote;
    private LocalDate dataValidade;
    private int quantidadeAtual;
    private int limiteConfigurado;
    private LocalDateTime dataGeracao;
    private StatusAlerta status;
    private String tipoAlerta;
    private String criticidade;

    public String calcularCriticidade(int quantidadeValida, int estoqueMinimo, long diasParaVencer) {
        if (quantidadeValida == 0 || diasParaVencer <= 7) {
            this.criticidade = "CRITICA";
        } else if (quantidadeValida < estoqueMinimo * 0.5 || diasParaVencer <= 15) {
            this.criticidade = "ALTA";
        } else if (quantidadeValida < estoqueMinimo || diasParaVencer <= 30) {
            this.criticidade = "MEDIA";
        } else {
            this.criticidade = "BAIXA";
        }
        return this.criticidade;
    }

    public void atualizarStatus(String novoStatus) {
        if (novoStatus == null) throw new IllegalArgumentException("Status obrigatorio.");
        this.status = StatusAlerta.valueOf(novoStatus.trim().toUpperCase());
    }

    public String gerarResumoDetalhado() {
        return "Alerta #" + id + " | " + unidadeNome + " | " + produtoNome + " (Lote " + lote +
                ", Validade " + dataValidade + ") | Qtd Valida: " + quantidadeAtual + "/" + limiteConfigurado +
                " | " + tipoAlerta + " | " + criticidade + " | " + status;
    }

    public int prioridade() {
        if (criticidade == null) return 4;
        return switch (criticidade.toUpperCase()) {
            case "CRITICA" -> 1;
            case "ALTA" -> 2;
            case "MEDIA" -> 3;
            default -> 4;
        };
    }
}
