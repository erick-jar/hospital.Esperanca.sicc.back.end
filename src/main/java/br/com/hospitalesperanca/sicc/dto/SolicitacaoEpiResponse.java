package br.com.hospitalesperanca.sicc.dto;

import br.com.hospitalesperanca.sicc.model.SolicitacaoEpi;
import br.com.hospitalesperanca.sicc.model.StatusSolicitacaoEpi;

import java.time.LocalDateTime;

public record SolicitacaoEpiResponse(
        Long id,
        Long colaboradorId,
        String colaborador,
        String matricula,
        String setor,
        Long epiId,
        String epi,
        int quantidade,
        String motivo,
        String justificativa,
        String justificativaRecusa,
        boolean termoAssinado,
        StatusSolicitacaoEpi status,
        String solicitante,
        LocalDateTime criadaEm,
        Long movimentacaoEpiId) {

    public static SolicitacaoEpiResponse de(SolicitacaoEpi solicitacao) {
        return new SolicitacaoEpiResponse(
                solicitacao.getId(),
                solicitacao.getColaborador().getId(),
                solicitacao.getColaborador().getNome(),
                solicitacao.getColaborador().getMatricula(),
                solicitacao.getColaborador().getSetor(),
                solicitacao.getEpi().getId(),
                solicitacao.getEpi().getNome(),
                solicitacao.getQuantidade(),
                solicitacao.getMotivo(),
                solicitacao.getJustificativa(),
                solicitacao.getJustificativaRecusa(),
                solicitacao.isTermoAssinado(),
                solicitacao.getStatus(),
                solicitacao.getSolicitante().getNome(),
                solicitacao.getCriadaEm(),
                solicitacao.getMovimentacaoEpiId());
    }
}
