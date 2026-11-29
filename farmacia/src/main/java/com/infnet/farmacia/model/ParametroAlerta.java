package com.infnet.farmacia.model;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ParametroAlerta {
    private int id;
    private int unidadeId;
    private int produtoId;

    @Min(value = 1, message = "Estoque minimo deve ser maior que zero")
    private int estoqueMinimo;

    @Min(value = 0, message = "Dias de alerta de validade nao pode ser negativo")
    private int diasAlertaValidade;

    public boolean validar() {
        return estoqueMinimo > 0 && diasAlertaValidade >= 0;
    }

    public void atualizarParametros(int novoMinimo, int novosDiasValidade) {
        if (novoMinimo <= 0 || novosDiasValidade < 0) {
            throw new IllegalArgumentException("Parametros invalidos: minimo > 0 e dias >= 0.");
        }
        this.estoqueMinimo = novoMinimo;
        this.diasAlertaValidade = novosDiasValidade;
    }
}
