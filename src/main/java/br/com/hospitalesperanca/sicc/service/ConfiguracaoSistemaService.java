package br.com.hospitalesperanca.sicc.service;

import br.com.hospitalesperanca.sicc.dto.ConfiguracaoSistemaRequest;
import br.com.hospitalesperanca.sicc.dto.ConfiguracaoSistemaResponse;
import br.com.hospitalesperanca.sicc.model.ConfiguracaoSistema;
import br.com.hospitalesperanca.sicc.repository.ConfiguracaoSistemaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConfiguracaoSistemaService {

    private static final long ID_CONFIGURACAO = 1L;

    private final ConfiguracaoSistemaRepository repository;

    public ConfiguracaoSistemaService(ConfiguracaoSistemaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ConfiguracaoSistemaResponse obter() {
        return ConfiguracaoSistemaResponse.de(repository.findById(ID_CONFIGURACAO)
                .orElseGet(ConfiguracaoSistema::new));
    }

    @Transactional
    public ConfiguracaoSistemaResponse atualizar(ConfiguracaoSistemaRequest dados) {
        ConfiguracaoSistema configuracao = repository.findById(ID_CONFIGURACAO)
                .orElseGet(ConfiguracaoSistema::new);
        configuracao.setDiasAvisoValidadeCa(dados.diasAvisoValidadeCa());
        configuracao.setAlertaEstoqueAtivo(dados.alertaEstoqueAtivo());
        configuracao.setAlertaValidadeCaAtivo(dados.alertaValidadeCaAtivo());
        configuracao.setAlertaTreinamentoAtivo(dados.alertaTreinamentoAtivo());
        return ConfiguracaoSistemaResponse.de(repository.save(configuracao));
    }
}
