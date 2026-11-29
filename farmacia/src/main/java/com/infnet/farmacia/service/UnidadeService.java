package com.infnet.farmacia.service;

import com.infnet.farmacia.model.AdministradorCentral;
import com.infnet.farmacia.model.AdministradorUnidade;
import com.infnet.farmacia.model.Notificacao;
import com.infnet.farmacia.model.Produto;
import com.infnet.farmacia.model.Unidade;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UnidadeService {

    private final CsvStorageService storage;

    public Map<String, Object> autenticar(String email, String senha) {
        if (email == null || senha == null) {
            throw new IllegalArgumentException("Email e senha sao obrigatorios.");
        }
        for (AdministradorCentral ac : storage.getAdminsCentrais().values()) {
            if (ac.getEmail().equalsIgnoreCase(email) && ac.getSenha().equals(senha)) {
                return Map.of("id", ac.getId(), "nome", ac.getNome(), "perfil", "ADMINISTRADOR_CENTRAL", "unidadeId", 1);
            }
        }
        for (AdministradorUnidade au : storage.getAdminsUnidade().values()) {
            if (au.getEmail().equalsIgnoreCase(email) && au.getSenha().equals(senha)) {
                return Map.of("id", au.getId(), "nome", au.getNome(), "perfil", "ADMINISTRADOR_UNIDADE", "unidadeId", au.getUnidadeId());
            }
        }
        throw new IllegalArgumentException("Credenciais invalidas.");
    }

    public List<Unidade> listarUnidades(Integer unidadeId) {
        if (unidadeId != null && unidadeId > 1) {
            Unidade u = storage.getUnidades().get(unidadeId);
            return u != null ? List.of(u) : List.of();
        }
        return new ArrayList<>(storage.getUnidades().values());
    }

    public List<Produto> listarProdutos() {
        return new ArrayList<>(storage.getProdutos().values());
    }

    public List<Notificacao> listarNotificacoes(Integer unidadeId) {
        if (unidadeId != null && unidadeId > 1) {
            Unidade u = storage.getUnidades().get(unidadeId);
            if (u == null) return List.of();
            String nomeUnidade = u.getNome();
            return storage.getNotificacoes().values().stream()
                    .filter(n -> n.getDestinatario() != null && n.getDestinatario().contains(nomeUnidade))
                    .toList();
        }
        return new ArrayList<>(storage.getNotificacoes().values());
    }
}
