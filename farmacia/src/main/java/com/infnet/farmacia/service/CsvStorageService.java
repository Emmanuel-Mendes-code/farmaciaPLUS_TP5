package com.infnet.farmacia.service;

import com.infnet.farmacia.model.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CsvStorageService {

    private final Path pasta;
    private final Map<Integer, Unidade> unidades = new LinkedHashMap<>();
    private final Map<Integer, Produto> produtos = new LinkedHashMap<>();
    private final Map<Integer, ItemEstoque> itensEstoque = new LinkedHashMap<>();
    private final Map<Integer, ParametroAlerta> parametros = new LinkedHashMap<>();
    private final Map<Integer, Alerta> alertas = new LinkedHashMap<>();
    private final Map<Integer, AjusteAlerta> ajustes = new LinkedHashMap<>();
    private final Map<Integer, Alocacao> alocacoes = new LinkedHashMap<>();
    private final Map<Integer, Notificacao> notificacoes = new LinkedHashMap<>();
    private final Map<Integer, AdministradorCentral> adminsCentrais = new LinkedHashMap<>();
    private final Map<Integer, AdministradorUnidade> adminsUnidade = new LinkedHashMap<>();

    public CsvStorageService(@Value("${farmacia.data.dir:data}") String dir) {
        this.pasta = Paths.get(dir);
    }

    @PostConstruct
    public synchronized void iniciar() {
        try {
            Files.createDirectories(pasta);
            if (!Files.exists(pasta.resolve("unidades.csv"))) {
                seedInicial();
                salvarTudo();
            } else {
                carregarTudo();
            }
        } catch (IOException e) {
            throw new RuntimeException("Falha ao inicializar CSV em " + pasta, e);
        }
    }

    private void seedInicial() {
        adminsCentrais.put(1, new AdministradorCentral(1, "Roberto Almeida", "central@farmacyplus.com.br", "central123"));
        adminsUnidade.put(2, new AdministradorUnidade(2, "Mariana Costa", "filial.centro@farmacyplus.com.br", "filial123", 2));
        adminsUnidade.put(3, new AdministradorUnidade(3, "Lucas Ferreira", "filial.barra@farmacyplus.com.br", "filial123", 3));

        unidades.put(1, new Unidade(1, "CD-001", "Central de Distribuicao farmacyPLUS", "CENTRAL"));
        unidades.put(2, new Unidade(2, "FIL-002", "farmacyPLUS Filial Centro", "FILIAL"));
        unidades.put(3, new Unidade(3, "FIL-003", "farmacyPLUS Filial Barra", "FILIAL"));

        Produto p1 = new Produto(1, "Dipirona 500mg", "Analgesico caixa c/ 20 comprimidos");
        Produto p2 = new Produto(2, "Amoxicilina 500mg", "Antibiotico caixa c/ 21 capsulas");
        Produto p3 = new Produto(3, "Insulina NPH", "Frasco 10mL 100UI/mL");
        produtos.put(1, p1);
        produtos.put(2, p2);
        produtos.put(3, p3);

        LocalDate hoje = LocalDate.now();
        addItem(new ItemEstoque(1, 1, p1, 500, "LOTE-CD-101", hoje.plusDays(365)));
        addItem(new ItemEstoque(2, 1, p2, 300, "LOTE-CD-202", hoje.plusDays(240)));
        addItem(new ItemEstoque(3, 1, p3, 200, "LOTE-CD-303", hoje.plusDays(180)));

        addItem(new ItemEstoque(4, 2, p1, 80, "LOTE-FC-01", hoje.plusDays(5)));
        addItem(new ItemEstoque(5, 2, p2, 15, "LOTE-FC-02", hoje.plusDays(150)));
        addItem(new ItemEstoque(6, 2, p3, 60, "LOTE-FC-03", hoje.plusDays(120)));

        addItem(new ItemEstoque(7, 3, p1, 90, "LOTE-FB-01", hoje.plusDays(200)));
        addItem(new ItemEstoque(8, 3, p3, 25, "LOTE-FB-02", hoje.minusDays(2)));

        parametros.put(1, new ParametroAlerta(1, 2, 1, 50, 30));
        parametros.put(2, new ParametroAlerta(2, 2, 2, 40, 30));
        parametros.put(3, new ParametroAlerta(3, 2, 3, 30, 20));
        parametros.put(4, new ParametroAlerta(4, 3, 1, 50, 30));
        parametros.put(5, new ParametroAlerta(5, 3, 3, 20, 15));
    }

    private void addItem(ItemEstoque item) {
        itensEstoque.put(item.getId(), item);
        Unidade u = unidades.get(item.getUnidadeId());
        if (u != null) u.adicionarItemEstoque(item);
    }

    public synchronized void carregarTudo() throws IOException {
        unidades.clear(); produtos.clear(); itensEstoque.clear(); parametros.clear();
        alertas.clear(); ajustes.clear(); alocacoes.clear(); notificacoes.clear();
        adminsCentrais.clear(); adminsUnidade.clear();

        for (String[] r : ler("usuarios.csv")) {
            int id = Integer.parseInt(r[0]);
            if ("CENTRAL".equalsIgnoreCase(r[1])) {
                adminsCentrais.put(id, new AdministradorCentral(id, r[2], r[3], r[4]));
            } else {
                adminsUnidade.put(id, new AdministradorUnidade(id, r[2], r[3], r[4], Integer.parseInt(r[5])));
            }
        }
        for (String[] r : ler("unidades.csv")) {
            unidades.put(Integer.parseInt(r[0]), new Unidade(Integer.parseInt(r[0]), r[1], r[2], r[3]));
        }
        for (String[] r : ler("produtos.csv")) {
            produtos.put(Integer.parseInt(r[0]), new Produto(Integer.parseInt(r[0]), r[1], r[2]));
        }
        for (String[] r : ler("itens_estoque.csv")) {
            addItem(new ItemEstoque(
                    Integer.parseInt(r[0]), Integer.parseInt(r[1]),
                    produtos.get(Integer.parseInt(r[2])), Integer.parseInt(r[3]),
                    r[4], r[5].isEmpty() ? null : LocalDate.parse(r[5])));
        }
        for (String[] r : ler("parametros_alerta.csv")) {
            int id = Integer.parseInt(r[0]);
            parametros.put(id, new ParametroAlerta(id, Integer.parseInt(r[1]),
                    Integer.parseInt(r[2]), Integer.parseInt(r[3]), Integer.parseInt(r[4])));
        }
        for (String[] r : ler("alertas.csv")) {
            int id = Integer.parseInt(r[0]);
            alertas.put(id, new Alerta(id, Integer.parseInt(r[1]), r[2],
                    Integer.parseInt(r[3]), r[4], r[5],
                    r[6].isEmpty() ? null : LocalDate.parse(r[6]),
                    Integer.parseInt(r[7]), Integer.parseInt(r[8]),
                    r[9].isEmpty() ? null : LocalDateTime.parse(r[9]),
                    StatusAlerta.valueOf(r[10]), r[11], r[12]));
        }
        for (String[] r : ler("ajustes_alerta.csv")) {
            int id = Integer.parseInt(r[0]);
            AjusteAlerta aj = new AjusteAlerta();
            aj.setId(id);
            aj.setAlertaId(Integer.parseInt(r[1]));
            aj.setAlerta(alertas.get(aj.getAlertaId()));
            aj.setAdministradorCentralId(Integer.parseInt(r[2]));
            aj.setDataAjuste(r[3].isEmpty() ? null : LocalDateTime.parse(r[3]));
            aj.setAcaoRealizada(r[4]);
            aj.setJustificativa(r[5]);
            ajustes.put(id, aj);
        }
        for (String[] r : ler("alocacoes.csv")) {
            int id = Integer.parseInt(r[0]);
            Alocacao al = new Alocacao();
            al.setId(id);
            al.setAlertaId(Integer.parseInt(r[1]));
            al.setUnidadeDestinoId(Integer.parseInt(r[2]));
            al.setDataCriacao(r[3].isEmpty() ? null : LocalDateTime.parse(r[3]));
            al.setStatus(StatusAlocacao.valueOf(r[4]));
            al.setCodigoRastreio(r[5]);
            al.setDataPrevisaoEntrega(r[6].isEmpty() ? null : LocalDate.parse(r[6]));
            al.setObservacaoDivergencia(r.length > 7 ? r[7] : "");
            alocacoes.put(id, al);
        }
        for (String[] r : ler("itens_alocacao.csv")) {
            Alocacao al = alocacoes.get(Integer.parseInt(r[0]));
            Produto prod = produtos.get(Integer.parseInt(r[1]));
            if (al != null && prod != null) al.getItens().add(new ItemAlocacao(prod, Integer.parseInt(r[2])));
        }
        for (String[] r : ler("notificacoes.csv")) {
            int id = Integer.parseInt(r[0]);
            Notificacao n = new Notificacao(id, r[1], r[2], Integer.parseInt(r[3]), r[6]);
            n.setDataEnvio(r[4].isEmpty() ? null : LocalDateTime.parse(r[4]));
            n.setStatus(r[5]);
            notificacoes.put(id, n);
        }
    }

    public synchronized void salvarTudo() {
        try {
            List<String> uRows = new ArrayList<>(List.of("id;tipo;nome;email;senha;unidade_id"));
            adminsCentrais.values().forEach(a -> uRows.add(csv(a.getId(), "CENTRAL", a.getNome(), a.getEmail(), a.getSenha(), 1)));
            adminsUnidade.values().forEach(a -> uRows.add(csv(a.getId(), "UNIDADE", a.getNome(), a.getEmail(), a.getSenha(), a.getUnidadeId())));
            escrever("usuarios.csv", uRows);

            List<String> un = new ArrayList<>(List.of("id;codigo;nome;natureza"));
            unidades.values().forEach(u -> un.add(csv(u.getId(), u.getCodigo(), u.getNome(), u.getNatureza())));
            escrever("unidades.csv", un);

            List<String> pr = new ArrayList<>(List.of("id;nome;descricao"));
            produtos.values().forEach(p -> pr.add(csv(p.getId(), p.getNome(), p.getDescricao())));
            escrever("produtos.csv", pr);

            List<String> ie = new ArrayList<>(List.of("id;unidade_id;produto_id;quantidade;lote;data_validade"));
            itensEstoque.values().forEach(i -> ie.add(csv(i.getId(), i.getUnidadeId(), i.getProduto().getId(),
                    i.getQuantidade(), i.getLote(), i.getDataValidade() != null ? i.getDataValidade() : "")));
            escrever("itens_estoque.csv", ie);

            List<String> pa = new ArrayList<>(List.of("id;unidade_id;produto_id;estoque_minimo;dias_alerta_validade"));
            parametros.values().forEach(p -> pa.add(csv(p.getId(), p.getUnidadeId(), p.getProdutoId(), p.getEstoqueMinimo(), p.getDiasAlertaValidade())));
            escrever("parametros_alerta.csv", pa);

            List<String> al = new ArrayList<>(List.of("id;unidade_id;unidade_nome;produto_id;produto_nome;lote;data_validade;quantidade_atual;limite_configurado;data_geracao;status;tipo_alerta;criticidade"));
            alertas.values().forEach(a -> al.add(csv(a.getId(), a.getUnidadeId(), a.getUnidadeNome(), a.getProdutoId(),
                    a.getProdutoNome(), a.getLote(), a.getDataValidade() != null ? a.getDataValidade() : "",
                    a.getQuantidadeAtual(), a.getLimiteConfigurado(), a.getDataGeracao() != null ? a.getDataGeracao() : "",
                    a.getStatus().name(), a.getTipoAlerta(), a.getCriticidade())));
            escrever("alertas.csv", al);

            List<String> aj = new ArrayList<>(List.of("id;alerta_id;administrador_central_id;data_ajuste;acao_realizada;justificativa"));
            ajustes.values().forEach(x -> aj.add(csv(x.getId(), x.getAlertaId(), x.getAdministradorCentralId(),
                    x.getDataAjuste() != null ? x.getDataAjuste() : "", x.getAcaoRealizada(), x.getJustificativa())));
            escrever("ajustes_alerta.csv", aj);

            List<String> aloc = new ArrayList<>(List.of("id;alerta_id;unidade_destino_id;data_criacao;status;codigo_rastreio;data_previsao_entrega;observacao_divergencia"));
            List<String> ia = new ArrayList<>(List.of("alocacao_id;produto_id;quantidade"));
            for (Alocacao a : alocacoes.values()) {
                aloc.add(csv(a.getId(), a.getAlertaId(), a.getUnidadeDestinoId(),
                        a.getDataCriacao() != null ? a.getDataCriacao() : "", a.getStatus().name(),
                        a.getCodigoRastreio(), a.getDataPrevisaoEntrega() != null ? a.getDataPrevisaoEntrega() : "",
                        a.getObservacaoDivergencia()));
                for (ItemAlocacao item : a.getItens()) {
                    ia.add(csv(a.getId(), item.getProduto().getId(), item.getQuantidade()));
                }
            }
            escrever("alocacoes.csv", aloc);
            escrever("itens_alocacao.csv", ia);

            List<String> no = new ArrayList<>(List.of("id;destinatario;origem_tipo;origem_id;data_envio;status;mensagem"));
            notificacoes.values().forEach(n -> no.add(csv(n.getId(), n.getDestinatario(), n.getOrigemTipo(),
                    n.getOrigemId(), n.getDataEnvio() != null ? n.getDataEnvio() : "", n.getStatus(), n.getMensagem())));
            escrever("notificacoes.csv", no);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao gravar CSV em " + pasta, e);
        }
    }

    public void registrarNotificacao(String dest, String origem, int origemId, String msg) {
        int id = nextNotificacaoId();
        Notificacao n = new Notificacao(id, dest, origem, origemId, msg);
        n.enviar();
        notificacoes.put(id, n);
    }

    private List<String[]> ler(String arq) throws IOException {
        Path f = pasta.resolve(arq);
        List<String[]> out = new ArrayList<>();
        if (!Files.exists(f)) return out;
        List<String> lines = Files.readAllLines(f, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String l = lines.get(i).trim();
            if (!l.isEmpty()) out.add(l.split(";", -1));
        }
        return out;
    }

    private void escrever(String arq, List<String> lines) throws IOException {
        Files.write(pasta.resolve(arq), lines, StandardCharsets.UTF_8);
    }

    private String csv(Object... vals) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vals.length; i++) {
            if (i > 0) sb.append(';');
            String s = vals[i] == null ? "" : vals[i].toString();
            sb.append(s.replace(";", ",").replace("\n", " ").replace("\r", " "));
        }
        return sb.toString();
    }

    public int nextAlertaId() { return alertas.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1; }
    public int nextAjusteId() { return ajustes.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1; }
    public int nextAlocacaoId() { return alocacoes.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1; }
    public int nextNotificacaoId() { return notificacoes.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1; }

    public Map<Integer, Unidade> getUnidades() { return unidades; }
    public Map<Integer, Produto> getProdutos() { return produtos; }
    public Map<Integer, ItemEstoque> getItensEstoque() { return itensEstoque; }
    public Map<Integer, ParametroAlerta> getParametros() { return parametros; }
    public Map<Integer, Alerta> getAlertas() { return alertas; }
    public Map<Integer, AjusteAlerta> getAjustes() { return ajustes; }
    public Map<Integer, Alocacao> getAlocacoes() { return alocacoes; }
    public Map<Integer, Notificacao> getNotificacoes() { return notificacoes; }
    public Map<Integer, AdministradorCentral> getAdminsCentrais() { return adminsCentrais; }
    public Map<Integer, AdministradorUnidade> getAdminsUnidade() { return adminsUnidade; }

    public Optional<ItemEstoque> estoquePorUnidadeEProduto(int unidadeId, int produtoId) {
        return itensEstoque.values().stream()
                .filter(i -> i.getUnidadeId() == unidadeId && i.getProduto().getId() == produtoId)
                .findFirst();
    }
}
