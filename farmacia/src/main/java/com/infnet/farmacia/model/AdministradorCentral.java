package com.infnet.farmacia.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = "senha")
public class AdministradorCentral {
    private int id;
    private String nome;
    private String email;
    private String senha;

    public boolean configurarParametro(ParametroAlerta parametro, int novoMinimo, int novosDiasValidade) {
        if (parametro == null || novoMinimo <= 0 || novosDiasValidade < 0) return false;
        parametro.atualizarParametros(novoMinimo, novosDiasValidade);
        return parametro.validar();
    }

    public Alocacao criarAlocacao(int idAlocacao, Alerta alerta, String codigoRastreio, LocalDate previsaoEntrega) {
        if (alerta == null || previsaoEntrega == null) {
            throw new IllegalArgumentException("Alerta e previsao de entrega sao obrigatorios.");
        }
        return new Alocacao(idAlocacao, alerta.getId(), alerta.getUnidadeId(), codigoRastreio, previsaoEntrega);
    }

    public AjusteAlerta ajustarAlertaManualmente(int idAjuste, Alerta alerta, String acao, String justificativa) {
        AjusteAlerta ajuste = new AjusteAlerta(idAjuste, alerta, this.id, acao, justificativa);
        ajuste.aplicarAjuste();
        return ajuste;
    }
}
