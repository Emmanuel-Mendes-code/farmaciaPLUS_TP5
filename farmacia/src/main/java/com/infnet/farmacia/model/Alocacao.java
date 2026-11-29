package com.infnet.farmacia.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class Alocacao {
    private int id;
    private int alertaId;
    private int unidadeDestinoId;
    private LocalDateTime dataCriacao;
    private StatusAlocacao status;
    private String codigoRastreio;
    private LocalDate dataPrevisaoEntrega;
    private String observacaoDivergencia;
    private List<ItemAlocacao> itens = new ArrayList<>();

    public Alocacao(int id, int alertaId, int unidadeDestinoId, String codigoRastreio, LocalDate dataPrevisaoEntrega) {
        this.id = id;
        this.alertaId = alertaId;
        this.unidadeDestinoId = unidadeDestinoId;
        this.dataCriacao = LocalDateTime.now();
        this.status = StatusAlocacao.EM_TRANSITO;
        this.codigoRastreio = (codigoRastreio == null || codigoRastreio.isBlank())
                ? gerarCodigoRastreioAutomatico(id)
                : codigoRastreio.trim().toUpperCase();
        this.dataPrevisaoEntrega = dataPrevisaoEntrega;
        this.observacaoDivergencia = "";
    }

    public static String gerarCodigoRastreioAutomatico(int idAlocacao) {
        int numero = ThreadLocalRandom.current().nextInt(1_000_000_000);
        return String.format("AA%09dBR", numero);
    }

    public void adicionarItem(Produto produto, int quantidade, int estoqueCentralDisponivel) {
        if (produto == null) throw new IllegalArgumentException("Produto obrigatorio.");
        ItemAlocacao item = new ItemAlocacao(produto, quantidade);
        if (!item.validarQuantidade(estoqueCentralDisponivel)) {
            throw new IllegalArgumentException("Quantidade invalida para o estoque central disponivel.");
        }
        itens.add(item);
    }

    public void concluirReestoque(int quantidadeRecebida, String observacaoDivergencia) {
        if (status != StatusAlocacao.EM_TRANSITO) {
            throw new IllegalStateException("Alocacao precisa estar EM_TRANSITO.");
        }
        if (quantidadeRecebida < 0) throw new IllegalArgumentException("Quantidade recebida invalida.");
        this.status = StatusAlocacao.CONCLUIDA;
        this.observacaoDivergencia = observacaoDivergencia == null ? "" : observacaoDivergencia.trim();
    }
}
