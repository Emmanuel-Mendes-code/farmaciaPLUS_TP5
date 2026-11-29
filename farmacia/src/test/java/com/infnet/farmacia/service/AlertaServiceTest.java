package com.infnet.farmacia.service;

import com.infnet.farmacia.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "farmacia.data.dir=target/test-csv-alertas")
class AlertaServiceTest {

    @Autowired
    private AlertaService alertaService;

    @ParameterizedTest
    @CsvFileSource(resources = "/cenarios-estoque.csv", numLinesToSkip = 1)
    @DisplayName("Deve desconsiderar lotes vencidos ou proximos do vencimento no estoque valido")
    void deveAvaliarEstoqueValidoComCenariosCsv(int qtd, int diasParaVencer, int diasAlerta,
                                                int minimo, boolean esperadoAbaixoMinimo) {
        Produto p = new Produto(1, "Dipirona 500mg", "Analgesico");
        ItemEstoque item = new ItemEstoque(1, 2, p, qtd, "LOTE-T", LocalDate.now().plusDays(diasParaVencer));
        assertEquals(esperadoAbaixoMinimo, item.estaAbaixoDoMinimo(minimo, diasAlerta));
    }

    @Test
    @DisplayName("Deve executar monitoramento e permitir ajuste manual com justificativa")
    void deveMonitorarEAjustarManualmente() {
        alertaService.executarMonitoramento();
        List<Alerta> ativos = alertaService.listar(null, true);
        assertFalse(ativos.isEmpty());

        Alerta primeiro = ativos.get(0);
        assertThrows(IllegalArgumentException.class,
                () -> alertaService.ajustarManualmente(primeiro.getId(), "ADIAR", "ok", 1));

        AjusteAlerta aj = alertaService.ajustarManualmente(
                primeiro.getId(), "ADIAR", "Aguardando entrega do distribuidor principal", 1);
        assertEquals(StatusAlerta.ADIADO, aj.getAlerta().getStatus());
    }
}