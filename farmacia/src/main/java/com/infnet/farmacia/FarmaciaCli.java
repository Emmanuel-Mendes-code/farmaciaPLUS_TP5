package com.infnet.farmacia;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Scanner;

public class FarmaciaCli {

    private static final String BASE_URL = System.getProperty("farmacia.api.url", "http://localhost:8080");
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper mapper = new ObjectMapper();
    private final Scanner sc = new Scanner(System.in);

    private int userId = 1;
    private int unidadeId = 1;
    private String usuarioNome = "";
    private String perfil = "";

    public static void main(String[] args) {
        new FarmaciaCli().executar();
    }

    public void executar() {
        System.out.println("============================================================");
        System.out.println("  farmacyPLUS - SISTEMA DE REESTOQUE CLI");
        System.out.println("  API: " + BASE_URL);
        System.out.println("============================================================");
        if (!login()) return;

        if ("ADMINISTRADOR_CENTRAL".equals(perfil)) {
            menuCentral();
        } else {
            menuFilial();
        }
        System.out.println("Sessao encerrada.");
    }

    private boolean login() {
        System.out.println("\nContas de demonstracao:");
        System.out.println("  Central:       central@farmacyplus.com.br       / central123");
        System.out.println("  Filial Centro: filial.centro@farmacyplus.com.br / filial123");
        System.out.println("  Filial Barra:  filial.barra@farmacyplus.com.br  / filial123");
        System.out.print("\nEmail: ");
        String email = sc.nextLine().trim();
        System.out.print("Senha: ");
        String senha = sc.nextLine().trim();
        try {
            JsonNode dados = reqJson("POST", "/auth/login",
                    "{\"email\":\"" + esc(email) + "\",\"senha\":\"" + esc(senha) + "\"}");
            if (dados == null) return false;
            this.userId = dados.path("id").asInt(1);
            this.usuarioNome = dados.path("nome").asString("");
            this.perfil = dados.path("perfil").asString("");
            this.unidadeId = dados.path("unidadeId").asInt(1);
            System.out.printf("%nBem-vindo(a), %s [%s]%n", usuarioNome, perfil);
            return true;
        } catch (Exception e) {
            System.out.println("[ERRO DE CONEXAO] " + e.getClass().getSimpleName()
                    + " - Verifique se FarmaciaApplication esta rodando em " + BASE_URL);
            return false;
        }
    }

    private void menuCentral() {
        while (true) {
            System.out.println("\n------------------------------------------------------------");
            System.out.printf("farmacyPLUS [CENTRAL] | %s%n", usuarioNome);
            System.out.println("1. Listar Todas as Unidades e Estoques");
            System.out.println("2. [UC01] Configurar Parametros de Alerta");
            System.out.println("3. [UC02] Executar Monitoramento de Estoque e Validade");
            System.out.println("4. [UC03] Visualizar Alertas de Todas as Filiais");
            System.out.println("5. [UC04] Criar Alocacao com Codigo de Rastreio");
            System.out.println("6. [UC06] Adiar ou Encerrar Alerta Manualmente");
            System.out.println("7. Listar Todas as Alocacoes");
            System.out.println("8. Logs de Notificacoes e Auditoria de Ajustes");
            System.out.println("0. Sair");
            System.out.print("Opcao: ");
            String op = sc.nextLine().trim();
            if ("0".equals(op)) break;

            try {
                switch (op) {
                    case "1" -> listarUnidades();
                    case "2" -> uc01();
                    case "3" -> uc02();
                    case "4" -> uc03();
                    case "5" -> uc04();
                    case "6" -> uc06();
                    case "7" -> listarAlocacoes();
                    case "8" -> listarLogsCentral();
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (Exception e) {
                System.out.println("[ERRO] " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }

    private void menuFilial() {
        while (true) {
            System.out.println("\n------------------------------------------------------------");
            System.out.printf("farmacyPLUS [FILIAL #%d] | %s%n", unidadeId, usuarioNome);
            System.out.println("1. Consultar Estoque da Minha Filial");
            System.out.println("2. [UC03] Visualizar Alertas da Minha Filial");
            System.out.println("3. Consultar Remessas / Alocacoes da Minha Filial");
            System.out.println("4. [UC05] Confirmar Recebimento de Reestoque");
            System.out.println("5. Ver Notificacoes da Minha Filial");
            System.out.println("0. Sair");
            System.out.print("Opcao: ");
            String op = sc.nextLine().trim();
            if ("0".equals(op)) break;

            try {
                switch (op) {
                    case "1" -> listarUnidades();
                    case "2" -> uc03();
                    case "3" -> listarAlocacoes();
                    case "4" -> uc05();
                    case "5" -> listarNotificacoes();
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (Exception e) {
                System.out.println("[ERRO] " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }

    private void listarUnidades() throws Exception {
        JsonNode unidades = reqJson("GET", "/unidades", null);
        if (unidades == null) return;

        System.out.println("\n=== ESTOQUE farmacyPLUS ===");
        for (JsonNode u : unidades) {
            System.out.printf("%n[%s] %s (%s)%n",
                    u.path("codigo").asString(""),
                    u.path("nome").asString(""),
                    u.path("natureza").asString(""));

            for (JsonNode item : u.path("itensEstoque")) {
                int dias = item.path("diasParaVencer").asInt();
                String statusVal = dias < 0 ? "VENCIDO" : (dias <= 30 ? "PROX. VENC." : "OK");
                System.out.printf("  - %-18s | Lote: %-11s | Qtd: %3d | Val: %s (%3d dias - %s)%n",
                        item.path("produto").path("nome").asString(""),
                        item.path("lote").asString(""),
                        item.path("quantidade").asInt(),
                        item.path("dataValidade").asString(""),
                        dias, statusVal);
            }
        }
    }

    private void uc01() throws Exception {
        JsonNode lista = reqJson("GET", "/parametros", null);
        if (lista == null) return;

        System.out.println("\n=== PARAMETROS DE ALERTA (UC01) ===");
        for (JsonNode p : lista) {
            System.out.printf("ID #%d | Filial: %d | Produto: %d | Estoque Min: %3d | Dias Validade: %2d%n",
                    p.path("id").asInt(), p.path("unidadeId").asInt(), p.path("produtoId").asInt(),
                    p.path("estoqueMinimo").asInt(), p.path("diasAlertaValidade").asInt());
        }

        System.out.print("\nID do parametro a alterar (0 para voltar): ");
        int id = Integer.parseInt(sc.nextLine().trim());
        if (id == 0) return;
        System.out.print("Novo estoque minimo: ");
        int min = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Novos dias de alerta de validade: ");
        int dias = Integer.parseInt(sc.nextLine().trim());

        String json = String.format("{\"estoqueMinimo\":%d,\"diasAlertaValidade\":%d}", min, dias);
        JsonNode atualizado = reqJson("PUT", "/parametros/" + id + "?adminCentralId=" + userId, json);
        if (atualizado != null) {
            System.out.printf("[OK] Parametro #%d atualizado -> Estoque Min: %d | Dias Validade: %d%n",
                    atualizado.path("id").asInt(),
                    atualizado.path("estoqueMinimo").asInt(),
                    atualizado.path("diasAlertaValidade").asInt());
        }
    }

    private void uc02() throws Exception {
        JsonNode novos = reqJson("POST", "/monitoramento/executar", "{}");
        if (novos == null) return;

        System.out.println("\n=== MONITORAMENTO EXECUTADO (UC02) ===");
        if (novos.isEmpty()) {
            System.out.println("Nenhum novo alerta gerado.");
            return;
        }
        System.out.printf("Novos alertas gerados: %d%n", novos.size());
        imprimirAlertas(novos);
    }

    private void uc03() throws Exception {
        JsonNode alertas = reqJson("GET", "/alertas", null);
        if (alertas == null) return;

        System.out.println("\n=== PAINEL DE ALERTAS (UC03) ===");
        if (alertas.isEmpty()) {
            System.out.println("Nenhum alerta registrado.");
            return;
        }
        imprimirAlertas(alertas);
    }

    private void imprimirAlertas(JsonNode alertas) {
        for (JsonNode a : alertas) {
            System.out.printf("Alerta #%d [%-7s | %-21s] %-26s | %-17s | Lote: %-10s | Val: %s | Qtd Valida: %d/%d | %s%n",
                    a.path("id").asInt(),
                    a.path("criticidade").asString(""),
                    a.path("status").asString(""),
                    a.path("unidadeNome").asString(""),
                    a.path("produtoNome").asString(""),
                    a.path("lote").asString(""),
                    a.path("dataValidade").asString(""),
                    a.path("quantidadeAtual").asInt(),
                    a.path("limiteConfigurado").asInt(),
                    a.path("tipoAlerta").asString(""));
        }
    }

    private void uc04() throws Exception {
        System.out.print("ID do alerta: ");
        int alertaId = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Quantidade a enviar: ");
        int qtd = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Codigo de rastreio (vazio = automatico): ");
        String rastreio = sc.nextLine().trim();
        System.out.print("Previsao de entrega (YYYY-MM-DD): ");
        String prev = sc.nextLine().trim();

        String json = String.format(
                "{\"alertaId\":%d,\"quantidade\":%d,\"codigoRastreio\":\"%s\",\"dataPrevisaoEntrega\":\"%s\",\"adminCentralId\":%d}",
                alertaId, qtd, esc(rastreio), esc(prev), userId);
        JsonNode aloc = reqJson("POST", "/alocacoes", json);
        if (aloc != null) {
            System.out.printf("[OK] Alocacao #%d criada | Status: %s | Rastreio: %s | Previsao: %s%n",
                    aloc.path("id").asInt(),
                    aloc.path("status").asString(""),
                    aloc.path("codigoRastreio").asString(""),
                    aloc.path("dataPrevisaoEntrega").asString(""));
        }
    }

    private void uc05() throws Exception {
        listarAlocacoes();
        System.out.print("\nID da alocacao recebida: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Quantidade recebida: ");
        int qtd = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Observacao de divergencia (opcional): ");
        String obs = sc.nextLine().trim();

        String json = String.format(
                "{\"quantidadeRecebida\":%d,\"observacaoDivergencia\":\"%s\",\"adminUnidadeId\":%d}",
                qtd, esc(obs), userId);
        JsonNode aloc = reqJson("POST", "/alocacoes/" + id + "/concluir", json);
        if (aloc != null) {
            System.out.printf("[OK] Alocacao #%d concluida | Status: %s | Divergencia: %s%n",
                    aloc.path("id").asInt(),
                    aloc.path("status").asString(""),
                    aloc.path("observacaoDivergencia").asString("").isEmpty() ? "Nenhuma" : aloc.path("observacaoDivergencia").asString());
        }
    }

    private void uc06() throws Exception {
        System.out.print("ID do alerta: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Acao (ADIAR ou ENCERRAR_MANUALMENTE): ");
        String acao = sc.nextLine().trim();
        System.out.print("Justificativa (min. 5 caracteres): ");
        String just = sc.nextLine().trim();

        String json = String.format(
                "{\"acaoRealizada\":\"%s\",\"justificativa\":\"%s\",\"administradorCentralId\":%d}",
                esc(acao), esc(just), userId);
        JsonNode ajuste = reqJson("POST", "/alertas/" + id + "/ajustar", json);
        if (ajuste != null) {
            System.out.printf("[OK] Ajuste #%d registrado | Alerta #%d -> %s | Motivo: %s%n",
                    ajuste.path("id").asInt(),
                    ajuste.path("alertaId").asInt(),
                    ajuste.path("acaoRealizada").asString(""),
                    ajuste.path("justificativa").asString(""));
        }
    }

    private void listarAlocacoes() throws Exception {
        JsonNode alocacoes = reqJson("GET", "/alocacoes", null);
        if (alocacoes == null) return;

        System.out.println("\n=== ALOCACOES / REMESSAS ===");
        if (alocacoes.isEmpty()) {
            System.out.println("Nenhuma alocacao registrada.");
            return;
        }
        for (JsonNode a : alocacoes) {
            System.out.printf("Alocacao #%d | Alerta #%d | Filial #%d | %-11s | Rastreio: %-18s | Previsao: %s%n",
                    a.path("id").asInt(),
                    a.path("alertaId").asInt(),
                    a.path("unidadeDestinoId").asInt(),
                    a.path("status").asString(""),
                    a.path("codigoRastreio").asString(""),
                    a.path("dataPrevisaoEntrega").asString(""));
        }
    }

    private void listarLogsCentral() throws Exception {
        listarNotificacoes();
        JsonNode ajustes = reqJson("GET", "/alertas/ajustes", null);
        if (ajustes == null) return;

        System.out.println("\n=== AUDITORIA DE AJUSTES MANUAIS ===");
        if (ajustes.isEmpty()) {
            System.out.println("Nenhum ajuste manual registrado.");
            return;
        }
        for (JsonNode aj : ajustes) {
            String data = aj.path("dataAjuste").asString("");
            if (data.length() >= 19) data = data.substring(0, 19).replace('T', ' ');
            System.out.printf("[%s] Ajuste #%d | Alerta #%d | %-21s | Motivo: %s%n",
                    data, aj.path("id").asInt(), aj.path("alertaId").asInt(),
                    aj.path("acaoRealizada").asString(""), aj.path("justificativa").asString(""));
        }
    }

    private void listarNotificacoes() throws Exception {
        JsonNode notificacoes = reqJson("GET", "/notificacoes", null);
        if (notificacoes == null) return;

        System.out.println("\n=== LOG DE NOTIFICACOES ===");
        if (notificacoes.isEmpty()) {
            System.out.println("Nenhuma notificacao registrada.");
            return;
        }
        for (JsonNode n : notificacoes) {
            String data = n.path("dataEnvio").asString("");
            if (data.length() >= 19) data = data.substring(0, 19).replace('T', ' ');
            System.out.printf("[%s] #%d | %-13s | Para: %-35s | %s%n",
                    data, n.path("id").asInt(), n.path("origemTipo").asString(""),
                    n.path("destinatario").asString(""), n.path("mensagem").asString(""));
        }
    }

    private JsonNode reqJson(String method, String path, String body) throws Exception {
        HttpResponse<String> r = send(method, path, body);
        if (r.statusCode() >= 400) {
            String msg = r.body();
            try {
                JsonNode err = mapper.readTree(r.body());
                if (err.has("message")) msg = err.path("message").asString();
            } catch (Exception ignored) {}
            System.out.printf("[ERRO HTTP %d] %s%n", r.statusCode(), msg);
            return null;
        }
        return mapper.readTree(r.body());
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10));
        if (!perfil.isEmpty()) {
            b.header("X-User-Role", perfil);
            b.header("X-Unidade-Id", String.valueOf(unidadeId));
        }
        switch (method) {
            case "POST" -> b.POST(HttpRequest.BodyPublishers.ofString(body == null ? "{}" : body));
            case "PUT" -> b.PUT(HttpRequest.BodyPublishers.ofString(body == null ? "{}" : body));
            default -> b.GET();
        }
        return client.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
