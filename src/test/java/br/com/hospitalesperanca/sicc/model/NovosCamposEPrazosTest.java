package br.com.hospitalesperanca.sicc.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NovosCamposEPrazosTest {

    @Test
    void epiAppliesDefaultUnitAndDetectsCriticalStockAtMinimum() {
        Epi epi = new Epi();
        epi.setEstoqueMinimo(10);
        epi.setQuantidadeEstoque(10);

        assertEquals("UNIDADE", epi.getUnidadeMedida());
        assertTrue(epi.isEstoqueCritico());

        epi.setQuantidadeEstoque(11);
        assertFalse(epi.isEstoqueCritico());

        assertEquals("MEDIO", new Funcao().getGrauRisco());
    }

    @Test
    void movementCalculatesAndChecksTheExpectedReplacementDate() {
        Epi epi = new Epi();
        epi.setPeriodicidadeTrocaDias(30);

        MovimentacaoEpi movimentacao = new MovimentacaoEpi();
        movimentacao.setTipo(TipoMovimentacaoEpi.ENTREGA);
        movimentacao.setEpi(epi);
        movimentacao.setData(LocalDate.of(2026, 1, 1));
        movimentacao.atualizarPrevisaoDeTroca();

        LocalDate vencimento = LocalDate.of(2026, 1, 31);
        assertEquals(vencimento, movimentacao.getDataPrevistaTroca());
        assertFalse(movimentacao.trocaVencidaEm(vencimento));
        assertTrue(movimentacao.trocaVencidaEm(vencimento.plusDays(1)));
        assertFalse(movimentacao.trocaVenceAte(vencimento.minusDays(1)));
        assertTrue(movimentacao.trocaVenceAte(vencimento));

        movimentacao.setTipo(TipoMovimentacaoEpi.DEVOLUCAO);
        movimentacao.atualizarPrevisaoDeTroca();
        assertNull(movimentacao.getDataPrevistaTroca());
    }

    @Test
    void trainingChecksValidityAgainstReferenceDates() {
        Treinamento treinamento = new Treinamento();
        treinamento.setDataValidade(LocalDate.of(2026, 6, 30));

        assertFalse(treinamento.vencidoEm(LocalDate.of(2026, 6, 30)));
        assertTrue(treinamento.vencidoEm(LocalDate.of(2026, 7, 1)));
        assertFalse(treinamento.venceAte(LocalDate.of(2026, 6, 29)));
        assertTrue(treinamento.venceAte(LocalDate.of(2026, 6, 30)));
    }
}
