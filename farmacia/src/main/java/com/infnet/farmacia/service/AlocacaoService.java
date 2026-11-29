package com.infnet.farmacia.service;

import com.infnet.farmacia.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlocacaoService {

    private final CsvStorageService storage;
    private final AlertaService alertaService;

    public List<Alocacao> listar(Integer unidadeId) {
        return storage.getAlocacoes().values().stream()
                .filter(a -> unidadeId == null || unidadeId <= 1 || a.getUnidadeDestinoId() == unidadeId)
                .toList();
    }

    public synchronized Alocacao criar(int alertaId, int quantidade, String codigoRastreio,
                                       LocalDate dataPrevisaoEntrega, int adminCentralId) {
        Alerta alerta = storage.getAlertas().get(alertaId);
        if (alerta == null) throw new IllegalArgumentException("Alerta nao encontrado: " + alertaId);
        if (alerta.getStatus() != StatusAlerta.ABERTO && alerta.getStatus() != StatusAlerta.ADIADO) {
            throw new IllegalStateException("Alerta indisponivel para alocacao: " + alerta.getStatus());
        }
        ItemEstoque estCentral = storage.estoquePorUnidadeEProduto(1, alerta.getProdutoId())
                .orElseThrow(() -> new IllegalStateException("Produto sem estoque na central."));
        Produto prod = storage.getProdutos().get(alerta.getProdutoId());
        AdministradorCentral admin = storage.getAdminsCentrais().getOrDefault(
                adminCentralId, storage.getAdminsCentrais().values().iterator().next());

        int id = storage.nextAlocacaoId();
        Alocacao aloc = admin.criarAlocacao(id, alerta, codigoRastreio, dataPrevisaoEntrega);
        aloc.adicionarItem(prod, quantidade, estCentral.getQuantidade());
        estCentral.setQuantidade(estCentral.getQuantidade() - quantidade);
        alerta.atualizarStatus("EM_ANDAMENTO");
        storage.getAlocacoes().put(id, aloc);

        storage.registrarNotificacao(alerta.getUnidadeNome(), "ALOCACAO", id,
                "Remessa #" + id + " enviada (" + quantidade + "x " + prod.getNome() +
                ") | Rastreio: " + aloc.getCodigoRastreio() + " | Previsao: " + aloc.getDataPrevisaoEntrega());
        storage.salvarTudo();
        return aloc;
    }

    public synchronized Alocacao concluir(int alocacaoId, int quantidadeRecebida,
                                          String observacaoDivergencia, int adminUnidadeId,
                                          Integer unidadeSolicitanteId) {
        Alocacao aloc = storage.getAlocacoes().get(alocacaoId);
        if (aloc == null) throw new IllegalArgumentException("Alocacao nao encontrada: " + alocacaoId);
        if (unidadeSolicitanteId != null && unidadeSolicitanteId > 1 && aloc.getUnidadeDestinoId() != unidadeSolicitanteId) {
            throw new SecurityException("Voce so pode confirmar reestoque de alocacoes da sua propria filial.");
        }
        ItemAlocacao itemAloc = aloc.getItens().get(0);
        ItemEstoque itemUnidade = storage.estoquePorUnidadeEProduto(aloc.getUnidadeDestinoId(), itemAloc.getProduto().getId())
                .orElseThrow(() -> new IllegalStateException("Item de estoque da filial nao encontrado."));

        ParametroAlerta param = storage.getParametros().values().stream()
                .filter(p -> p.getUnidadeId() == aloc.getUnidadeDestinoId() && p.getProdutoId() == itemAloc.getProduto().getId())
                .findFirst().orElse(null);

        if (param != null && itemUnidade.estaProximoVencimento(param.getDiasAlertaValidade())) {
            itemUnidade.setQuantidade(0);
            itemUnidade.setLote("LOTE-REP-" + aloc.getId());
            storage.estoquePorUnidadeEProduto(1, itemAloc.getProduto().getId())
                    .ifPresent(c -> itemUnidade.setDataValidade(c.getDataValidade()));
        }

        AdministradorUnidade adminU = storage.getAdminsUnidade().getOrDefault(
                adminUnidadeId, new AdministradorUnidade(adminUnidadeId, "Gerente Filial", "", "", aloc.getUnidadeDestinoId()));
        adminU.confirmarReestoque(aloc, itemUnidade, quantidadeRecebida, observacaoDivergencia);

        storage.registrarNotificacao("Central de Distribuicao farmacyPLUS", "ALOCACAO", aloc.getId(),
                "Reestoque concluido na alocacao #" + aloc.getId() + " | Recebido: " + quantidadeRecebida);
        alertaService.executarMonitoramento();
        storage.salvarTudo();
        return aloc;
    }
}
