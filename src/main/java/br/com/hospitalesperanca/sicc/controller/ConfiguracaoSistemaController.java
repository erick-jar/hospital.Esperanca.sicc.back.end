package br.com.hospitalesperanca.sicc.controller;

import br.com.hospitalesperanca.sicc.dto.ConfiguracaoSistemaRequest;
import br.com.hospitalesperanca.sicc.dto.ConfiguracaoSistemaResponse;
import br.com.hospitalesperanca.sicc.service.ConfiguracaoSistemaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/configuracoes")
public class ConfiguracaoSistemaController {

    private final ConfiguracaoSistemaService service;

    public ConfiguracaoSistemaController(ConfiguracaoSistemaService service) {
        this.service = service;
    }

    @GetMapping
    public ConfiguracaoSistemaResponse obter() {
        return service.obter();
    }

    @PutMapping
    public ConfiguracaoSistemaResponse atualizar(@Valid @RequestBody ConfiguracaoSistemaRequest dados) {
        return service.atualizar(dados);
    }
}
