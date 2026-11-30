package br.com.hospitalesperanca.sicc.dto;

import br.com.hospitalesperanca.sicc.model.ConfiguracaoSistema;

public record ConfiguracaoSistemaResponse(
        int diasAvisoValidadeCa,
        boolean alertaEstoqueAtivo,
        boolean alertaValidadeCaAtivo,
        boolean alertaTreinamentoAtivo) {

    public static ConfiguracaoSistemaResponse de(ConfiguracaoSistema configuracao) {
        return new ConfiguracaoSistemaResponse(
                configuracao.getDiasAvisoValidadeCa(),
                configuracao.isAlertaEstoqueAtivo(),
                configuracao.isAlertaValidadeCaAtivo(),
                configuracao.isAlertaTreinamentoAtivo());
    }
}
