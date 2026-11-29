package com.infnet.farmacia.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ItemEstoque {
    private int id;
    private int unidadeId;
    private Produto produto;
    private int quantidade;
    private String lote;
    private LocalDate dataValidade;

    public boolean estaProximoVencimento(int diasAlertaValidade) {
        if (dataValidade == null) return false;
        return ChronoUnit.DAYS.between(LocalDate.now(), dataValidade) <= diasAlertaValidade;
    }

    public int getQuantidadeValida(int diasAlertaValidade) {
        return estaProximoVencimento(diasAlertaValidade) ? 0 : Math.max(0, quantidade);
    }

    public boolean estaAbaixoDoMinimo(int estoqueMinimo, int diasAlertaValidade) {
        return getQuantidadeValida(diasAlertaValidade) < estoqueMinimo;
    }

    public void atualizarQuantidade(int quantidadeRecebida) {
        if (quantidadeRecebida < 0) {
            throw new IllegalArgumentException("Quantidade recebida nao pode ser negativa.");
        }
        this.quantidade += quantidadeRecebida;
    }

    public long getDiasParaVencer() {
        return dataValidade == null ? Long.MAX_VALUE : ChronoUnit.DAYS.between(LocalDate.now(), dataValidade);
    }
}
