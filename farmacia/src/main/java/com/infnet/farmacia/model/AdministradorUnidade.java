package com.infnet.farmacia.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Comparator;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = "senha")
public class AdministradorUnidade {
    private int id;
    private String nome;
    private String email;
    private String senha;
    private int unidadeId;

    public List<Alerta> visualizarAlertasUnidade(List<Alerta> todosAlertas) {
        return todosAlertas.stream()
                .filter(a -> a.getUnidadeId() == this.unidadeId)
                .sorted(Comparator.comparingInt(Alerta::prioridade))
                .toList();
    }

    public void confirmarReestoque(Alocacao alocacao, ItemEstoque itemEstoque,
                                   int quantidadeRecebida, String observacaoDivergencia) {
        if (alocacao == null || itemEstoque == null) {
            throw new IllegalArgumentException("Alocacao e item de estoque sao obrigatorios.");
        }
        alocacao.concluirReestoque(quantidadeRecebida, observacaoDivergencia);
        itemEstoque.atualizarQuantidade(quantidadeRecebida);
    }
}
