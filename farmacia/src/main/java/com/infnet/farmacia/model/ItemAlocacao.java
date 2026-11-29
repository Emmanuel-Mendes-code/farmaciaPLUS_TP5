package com.infnet.farmacia.model;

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
public class ItemAlocacao {
    private Produto produto;
    private int quantidade;

    public boolean validarQuantidade(int estoqueDisponivel) {
        return quantidade > 0 && quantidade <= estoqueDisponivel;
    }
}
