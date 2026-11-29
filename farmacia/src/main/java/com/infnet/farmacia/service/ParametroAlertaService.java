package com.infnet.farmacia.service;

import com.infnet.farmacia.model.AdministradorCentral;
import com.infnet.farmacia.model.ParametroAlerta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParametroAlertaService {

    private final CsvStorageService storage;

    public List<ParametroAlerta> listarTodos() {
        return new ArrayList<>(storage.getParametros().values());
    }

    public synchronized ParametroAlerta atualizar(int id, int estoqueMinimo, int diasAlertaValidade, int adminCentralId) {
        ParametroAlerta param = storage.getParametros().get(id);
        if (param == null) throw new IllegalArgumentException("Parametro nao encontrado: " + id);
        AdministradorCentral admin = storage.getAdminsCentrais().getOrDefault(
                adminCentralId, storage.getAdminsCentrais().values().iterator().next());
        if (!admin.configurarParametro(param, estoqueMinimo, diasAlertaValidade)) {
            throw new IllegalArgumentException("Parametros invalidos: minimo > 0 e dias >= 0.");
        }
        storage.salvarTudo();
        return param;
    }
}
