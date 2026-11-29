package com.infnet.farmacia.model;

import jakarta.validation.constraints.NotBlank;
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
public class Produto {
    private int id;
    @NotBlank(message = "Nome do produto e obrigatorio")
    private String nome;
    private String descricao;
}
