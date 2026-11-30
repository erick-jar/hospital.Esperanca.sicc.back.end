package br.com.hospitalesperanca.sicc.controller;

import br.com.hospitalesperanca.sicc.dto.RecusaSolicitacaoEpiRequest;
import br.com.hospitalesperanca.sicc.dto.SolicitacaoEpiRequest;
import br.com.hospitalesperanca.sicc.dto.SolicitacaoEpiResponse;
import br.com.hospitalesperanca.sicc.model.Usuario;
import br.com.hospitalesperanca.sicc.service.SolicitacaoEpiService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/solicitacoes-epi")
public class SolicitacaoEpiController {

    private final SolicitacaoEpiService service;

    public SolicitacaoEpiController(SolicitacaoEpiService service) {
        this.service = service;
    }

    @GetMapping
    public List<SolicitacaoEpiResponse> listar(@AuthenticationPrincipal Usuario usuario) {
        return service.listar(usuario);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitacaoEpiResponse criar(
            @Valid @RequestBody SolicitacaoEpiRequest dados,
            @AuthenticationPrincipal Usuario solicitante) {
        return service.criar(dados, solicitante);
    }

    @PatchMapping("/{id}/aprovar-tecnica")
    public SolicitacaoEpiResponse aprovarTecnica(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario aprovador) {
        return service.aprovarTecnica(id, aprovador);
    }

    @PatchMapping("/{id}/entregar")
    public SolicitacaoEpiResponse entregar(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario entregador) {
        return service.entregar(id, entregador);
    }

    @PatchMapping("/{id}/rejeitar")
    public SolicitacaoEpiResponse rejeitar(
            @PathVariable Long id,
            @Valid @RequestBody RecusaSolicitacaoEpiRequest dados,
            @AuthenticationPrincipal Usuario usuario) {
        return service.rejeitar(id, dados.justificativa(), usuario);
    }
}
