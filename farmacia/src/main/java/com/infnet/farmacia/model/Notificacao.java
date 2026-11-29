package com.infnet.farmacia.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class Notificacao {
    private int id;
    private String destinatario;
    private String origemTipo;
    private int origemId;
    private LocalDateTime dataEnvio;
    private String status;
    private String mensagem;

    public Notificacao(int id, String destinatario, String origemTipo, int origemId, String mensagem) {
        this.id = id;
        this.destinatario = destinatario;
        this.origemTipo = origemTipo;
        this.origemId = origemId;
        this.mensagem = mensagem;
        this.status = "PENDENTE";
    }

    public void enviar() {
        if (mensagem == null || mensagem.isBlank()) {
            throw new IllegalArgumentException("Mensagem de notificacao obrigatoria.");
        }
        this.dataEnvio = LocalDateTime.now();
        this.status = "ENVIADA";
    }
}
