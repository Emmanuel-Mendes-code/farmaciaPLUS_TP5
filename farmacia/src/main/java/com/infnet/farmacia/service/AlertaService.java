package com.infnet.farmacia.service;

import com.infnet.farmacia.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AlertaService {

    private final CsvStorageService storage;

    @Scheduled(fixedDelayString = "${farmacia.monitoramento.intervalo-ms:300000}")
    public void monitoramentoPeriodico() {
        executarMonitoramento();
    }

    public synchronized List<Alerta> executarMonitoramento() {
        List<Alerta> gerados = new ArrayList<>();
        for (ParametroAlerta p : storage.getParametros().values()) {
            Unidade u = storage.getUnidades().get(p.getUnidadeId());
            Optional<ItemEstoque> opt = storage.estoquePorUnidadeEProduto(p.getUnidadeId(), p.getProdutoId());
            if (u == null || opt.isEmpty()) continue;

            ItemEstoque item = opt.get();
            boolean proxVenc = item.estaProximoVencimento(p.getDiasAlertaValidade());
            int qtdValida = item.getQuantidadeValida(p.getDiasAlertaValidade());
            boolean abaixoMin = item.estaAbaixoDoMinimo(p.getEstoqueMinimo(), p.getDiasAlertaValidade());

            Optional<Alerta> ativo = storage.getAlertas().values().stream()
                    .filter(a -> a.getUnidadeId() == u.getId()
                            && a.getProdutoId() == item.getProduto().getId()
                            && (a.getStatus() == StatusAlerta.ABERTO || a.getStatus() == StatusAlerta.EM_ANDAMENTO))
                    .findFirst();

            if (!proxVenc && !abaixoMin) {
                ativo.ifPresent(a -> a.atualizarStatus("ENCERRADO"));
                continue;
            }
            if (ativo.isPresent()) continue;

            String tipo = proxVenc
                    ? (item.getQuantidade() > 0 ? "VALIDADE_E_ESTOQUE_BAIXO" : "PROXIMO_VENCIMENTO")
                    : "ESTOQUE_MINIMO";
            int novoId = storage.nextAlertaId();
            Alerta alerta = new Alerta(novoId, u.getId(), u.getNome(), item.getProduto().getId(),
                    item.getProduto().getNome(), item.getLote(), item.getDataValidade(),
                    qtdValida, p.getEstoqueMinimo(), LocalDateTime.now(), StatusAlerta.ABERTO, tipo, "MEDIA");
            alerta.calcularCriticidade(qtdValida, p.getEstoqueMinimo(), item.getDiasParaVencer());
            storage.getAlertas().put(novoId, alerta);
            gerados.add(alerta);

            storage.registrarNotificacao("Central e " + u.getNome(), "ALERTA", novoId, alerta.gerarResumoDetalhado());
        }
        storage.salvarTudo();
        return gerados;
    }

    public List<Alerta> listar(Integer unidadeId, boolean apenasAtivos) {
        List<Alerta> base = storage.getAlertas().values().stream()
                .filter(a -> !apenasAtivos || a.getStatus() == StatusAlerta.ABERTO
                        || a.getStatus() == StatusAlerta.EM_ANDAMENTO
                        || a.getStatus() == StatusAlerta.ADIADO)
                .toList();
        if (unidadeId != null && unidadeId > 1) {
            return new AdministradorUnidade(0, "Filtro", "", "", unidadeId).visualizarAlertasUnidade(base);
        }
        return base.stream()
                .sorted(Comparator.comparingInt(Alerta::prioridade).thenComparingInt(Alerta::getId))
                .toList();
    }

    public Map<String, Object> detalhar(int id) {
        Alerta a = storage.getAlertas().get(id);
        if (a == null) throw new IllegalArgumentException("Alerta nao encontrado: " + id);
        Map<String, Object> out = new HashMap<>();
        out.put("alerta", a);
        out.put("resumo", a.gerarResumoDetalhado());
        storage.estoquePorUnidadeEProduto(1, a.getProdutoId())
                .ifPresent(est -> out.put("estoqueCentralDisponivel", est.getQuantidade()));
        return out;
    }

    public synchronized AjusteAlerta ajustarManualmente(int alertaId, String acao, String justificativa, int adminCentralId) {
        Alerta alerta = storage.getAlertas().get(alertaId);
        if (alerta == null) throw new IllegalArgumentException("Alerta nao encontrado: " + alertaId);
        AdministradorCentral admin = storage.getAdminsCentrais().getOrDefault(
                adminCentralId, storage.getAdminsCentrais().values().iterator().next());

        int id = storage.nextAjusteId();
        AjusteAlerta ajuste = admin.ajustarAlertaManualmente(id, alerta, acao, justificativa);
        storage.getAjustes().put(id, ajuste);
        storage.registrarNotificacao(alerta.getUnidadeNome(), "AJUSTE_ALERTA", id,
                "Alerta #" + alertaId + " alterado manualmente para " + alerta.getStatus() + " | Motivo: " + ajuste.getJustificativa());
        storage.salvarTudo();
        return ajuste;
    }

    public List<AjusteAlerta> listarAjustes() {
        return new ArrayList<>(storage.getAjustes().values());
    }
}
