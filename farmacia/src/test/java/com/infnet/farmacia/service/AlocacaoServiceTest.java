package com.infnet.farmacia.service;

import com.infnet.farmacia.model.Alerta;
import com.infnet.farmacia.model.Alocacao;
import com.infnet.farmacia.model.StatusAlocacao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "farmacia.data.dir=target/test-csv-alocacoes")
class AlocacaoServiceTest {

    @Autowired
    private AlertaService alertaService;

    @Autowired
    private AlocacaoService alocacaoService;

    @Test
    @DisplayName("Deve criar alocacao com rastreio, bloquear filial errada e concluir na filial correta")
    void deveCriarEConcluirAlocacaoComControleDeFilial() {
        alertaService.executarMonitoramento();
        Alerta alerta = alertaService.listar(null, true).get(0);

        Alocacao aloc = alocacaoService.criar(alerta.getId(), 70, "FPLUS-001", LocalDate.now().plusDays(2), 1);
        assertEquals(StatusAlocacao.EM_TRANSITO, aloc.getStatus());
        assertEquals("FPLUS-001", aloc.getCodigoRastreio());

        int outraFilial = aloc.getUnidadeDestinoId() == 2 ? 3 : 2;
        assertThrows(SecurityException.class,
                () -> alocacaoService.concluir(aloc.getId(), 70, "", 3, outraFilial));

        Alocacao concluida = alocacaoService.concluir(aloc.getId(), 70, "", 2, aloc.getUnidadeDestinoId());
        assertEquals(StatusAlocacao.CONCLUIDA, concluida.getStatus());
    }

    @Test
    @DisplayName("Deve persistir e recarregar dados em arquivos CSV")
    void devePersistirCsv(@TempDir Path tempDir) {
        CsvStorageService s1 = new CsvStorageService(tempDir.toString());
        s1.iniciar();
        s1.getParametros().get(1).atualizarParametros(85, 25);
        s1.salvarTudo();

        CsvStorageService s2 = new CsvStorageService(tempDir.toString());
        s2.iniciar();
        assertEquals(85, s2.getParametros().get(1).getEstoqueMinimo());
    }
}