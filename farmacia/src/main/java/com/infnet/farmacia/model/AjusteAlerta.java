package com.infnet.farmacia.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "alerta")
public class AjusteAlerta {
    private int id;
    private int alertaId;
    private transient Alerta alerta;
    private int administradorCentralId;
    private LocalDateTime dataAjuste;

    @NotBlank(message = "Acao obrigatoria (ADIAR ou ENCERRAR_MANUALMENTE)")
    private String acaoRealizada;

    @NotBlank(message = "Justificativa e obrigatoria")
    private String justificativa;

    public AjusteAlerta(int id, Alerta alerta, int administradorCentralId, String acaoRealizada, String justificativa) {
        this.id = id;
        this.alerta = alerta;
        this.alertaId = alerta != null ? alerta.getId() : 0;
        this.administradorCentralId = administradorCentralId;
        this.dataAjuste = LocalDateTime.now();
        this.acaoRealizada = acaoRealizada != null ? acaoRealizada.trim().toUpperCase() : null;
        this.justificativa = justificativa;
    }

    public boolean validarJustificativa() {
        return justificativa != null && justificativa.trim().length() >= 5;
    }

    public void aplicarAjuste() {
        if (!validarJustificativa()) {
            throw new IllegalArgumentException("Justificativa obrigatoria (min. 5 caracteres).");
        }
        if (alerta == null) throw new IllegalStateException("Alerta nao associado.");
        if (alerta.getStatus() != StatusAlerta.ABERTO && alerta.getStatus() != StatusAlerta.ADIADO) {
            throw new IllegalStateException("Somente alertas ABERTO ou ADIADO podem ser ajustados.");
        }
        if ("ENCERRAR_MANUALMENTE".equalsIgnoreCase(acaoRealizada)) {
            alerta.atualizarStatus("ENCERRADO_MANUALMENTE");
        } else if ("ADIAR".equalsIgnoreCase(acaoRealizada)) {
            alerta.atualizarStatus("ADIADO");
        } else {
            throw new IllegalArgumentException("Acao invalida: use ENCERRAR_MANUALMENTE ou ADIAR.");
        }
        this.dataAjuste = LocalDateTime.now();
    }
}
