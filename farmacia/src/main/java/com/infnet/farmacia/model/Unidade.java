package com.infnet.farmacia.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class Unidade {
    private int id;
    private String codigo;
    private String nome;
    private String natureza;
    private List<ItemEstoque> itensEstoque = new ArrayList<>();

    public Unidade(int id, String codigo, String nome, String natureza) {
        this.id = id;
        this.codigo = codigo;
        this.nome = nome;
        this.natureza = natureza;
    }

    public void adicionarItemEstoque(ItemEstoque item) {
        if (item == null) throw new IllegalArgumentException("Item de estoque obrigatorio.");
        itensEstoque.add(item);
    }
}
