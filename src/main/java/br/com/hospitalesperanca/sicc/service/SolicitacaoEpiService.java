package br.com.hospitalesperanca.sicc.service;

import br.com.hospitalesperanca.sicc.dto.MovimentacaoEpiRequest;
import br.com.hospitalesperanca.sicc.dto.MovimentacaoEpiResponse;
import br.com.hospitalesperanca.sicc.dto.SolicitacaoEpiRequest;
import br.com.hospitalesperanca.sicc.dto.SolicitacaoEpiResponse;
import br.com.hospitalesperanca.sicc.exception.NaoEncontradoException;
import br.com.hospitalesperanca.sicc.exception.RegraNegocioException;
import br.com.hospitalesperanca.sicc.model.Colaborador;
import br.com.hospitalesperanca.sicc.model.Epi;
import br.com.hospitalesperanca.sicc.model.Perfil;
import br.com.hospitalesperanca.sicc.model.SolicitacaoEpi;
import br.com.hospitalesperanca.sicc.model.Status;
import br.com.hospitalesperanca.sicc.model.StatusMovimentacao;
import br.com.hospitalesperanca.sicc.model.StatusSolicitacaoEpi;
import br.com.hospitalesperanca.sicc.model.TipoMovimentacaoEpi;
import br.com.hospitalesperanca.sicc.model.Usuario;
import br.com.hospitalesperanca.sicc.repository.ColaboradorRepository;
import br.com.hospitalesperanca.sicc.repository.EpiRepository;
import br.com.hospitalesperanca.sicc.repository.SolicitacaoEpiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class SolicitacaoEpiService {

    private final SolicitacaoEpiRepository solicitacaoRepository;
    private final ColaboradorRepository colaboradorRepository;
    private final EpiRepository epiRepository;
    private final MovimentacaoEpiService movimentacaoService;

    public SolicitacaoEpiService(
            SolicitacaoEpiRepository solicitacaoRepository,
            ColaboradorRepository colaboradorRepository,
            EpiRepository epiRepository,
            MovimentacaoEpiService movimentacaoService) {
        this.solicitacaoRepository = solicitacaoRepository;
        this.colaboradorRepository = colaboradorRepository;
        this.epiRepository = epiRepository;
        this.movimentacaoService = movimentacaoService;
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoEpiResponse> listar(Usuario usuario) {
        List<SolicitacaoEpi> solicitacoes = solicitacaoRepository.findAllByOrderByCriadaEmDescIdDesc();
        if (usuario == null || usuario.getPerfil() == null) {
            throw new RegraNegocioException("Usuário autenticado inválido.");
        }
        if (usuario.getPerfil() == Perfil.ADMINISTRADOR) {
            return solicitacoes.stream().map(SolicitacaoEpiResponse::de).toList();
        }

        StatusSolicitacaoEpi statusVisivel = usuario.getPerfil() == Perfil.TECNICO_SEGURANCA
                ? StatusSolicitacaoEpi.AGUARDANDO_TST
                : StatusSolicitacaoEpi.APROVADO_TST;
        return solicitacoes.stream()
                .filter(solicitacao -> solicitacao.getStatus() == statusVisivel)
                .map(SolicitacaoEpiResponse::de)
                .toList();
    }

    @Transactional
    public SolicitacaoEpiResponse criar(SolicitacaoEpiRequest dados, Usuario solicitante) {
        Colaborador colaborador = colaboradorRepository.findById(dados.colaboradorId())
                .orElseThrow(() -> new NaoEncontradoException(
                        "Colaborador não encontrado (id " + dados.colaboradorId() + ")."));
        Epi epi = epiRepository.findById(dados.epiId())
                .orElseThrow(() -> new NaoEncontradoException("EPI não encontrado (id " + dados.epiId() + ")."));

        if (colaborador.getStatus() != Status.ATIVO) {
            throw new RegraNegocioException("Não é possível solicitar EPI para colaborador inativo.");
        }
        if (epi.getStatus() != Status.ATIVO) {
            throw new RegraNegocioException("Não é possível solicitar um EPI inativo.");
        }

        SolicitacaoEpi solicitacao = new SolicitacaoEpi();
        solicitacao.setColaborador(colaborador);
        solicitacao.setEpi(epi);
        solicitacao.setSolicitante(solicitante);
        solicitacao.setQuantidade(dados.quantidade());
        solicitacao.setMotivo(dados.motivo().trim());
        solicitacao.setJustificativa(Textos.limpar(dados.justificativa()));
        solicitacao.setTermoAssinado(dados.termoAssinado());
        solicitacao.setStatus(StatusSolicitacaoEpi.AGUARDANDO_TST);
        return SolicitacaoEpiResponse.de(solicitacaoRepository.save(solicitacao));
    }

    @Transactional
    public SolicitacaoEpiResponse aprovarTecnica(Long id, Usuario aprovador) {
        exigirPerfil(aprovador, Perfil.ADMINISTRADOR, Perfil.TECNICO_SEGURANCA);
        SolicitacaoEpi solicitacao = obterAguardandoTst(id);
        solicitacao.setStatus(StatusSolicitacaoEpi.APROVADO_TST);
        return SolicitacaoEpiResponse.de(solicitacaoRepository.save(solicitacao));
    }

    @Transactional
    public SolicitacaoEpiResponse entregar(Long id, Usuario entregador) {
        exigirPerfil(entregador, Perfil.ADMINISTRADOR, Perfil.RH);
        SolicitacaoEpi solicitacao = obterAprovadaTecnica(id);
        MovimentacaoEpiResponse movimentacao = movimentacaoService.registrar(
                new MovimentacaoEpiRequest(
                        TipoMovimentacaoEpi.ENTREGA,
                        solicitacao.getColaborador().getMatricula(),
                        solicitacao.getEpi().getId(),
                        solicitacao.getQuantidade(),
                        LocalDate.now(),
                        solicitacao.getMotivo(),
                        solicitacao.isTermoAssinado(),
                        StatusMovimentacao.CONCLUIDO,
                        justificativaDaEntrega(solicitacao)),
                entregador);

        solicitacao.setMovimentacaoEpiId(movimentacao.id());
        solicitacao.setStatus(StatusSolicitacaoEpi.ENTREGUE);
        return SolicitacaoEpiResponse.de(solicitacaoRepository.save(solicitacao));
    }

    @Transactional
    public SolicitacaoEpiResponse rejeitar(Long id, String justificativa, Usuario usuario) {
        if (justificativa == null || justificativa.isBlank()) {
            throw new RegraNegocioException("A justificativa da recusa é obrigatória.");
        }

        SolicitacaoEpi solicitacao = solicitacaoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NaoEncontradoException("Solicitação não encontrada (id " + id + ")."));
        if (solicitacao.getStatus() == StatusSolicitacaoEpi.AGUARDANDO_TST) {
            exigirPerfil(usuario, Perfil.ADMINISTRADOR, Perfil.TECNICO_SEGURANCA);
        } else if (solicitacao.getStatus() == StatusSolicitacaoEpi.APROVADO_TST) {
            exigirPerfil(usuario, Perfil.ADMINISTRADOR, Perfil.RH);
        } else {
            throw new RegraNegocioException("Somente solicitações aguardando análise ou entrega podem ser recusadas.");
        }

        solicitacao.setJustificativaRecusa(justificativa.trim());
        solicitacao.setStatus(StatusSolicitacaoEpi.RECUSADO);
        return SolicitacaoEpiResponse.de(solicitacaoRepository.save(solicitacao));
    }

    private SolicitacaoEpi obterAguardandoTst(Long id) {
        SolicitacaoEpi solicitacao = solicitacaoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NaoEncontradoException("Solicitação não encontrada (id " + id + ")."));
        if (solicitacao.getStatus() != StatusSolicitacaoEpi.AGUARDANDO_TST) {
            throw new RegraNegocioException("Somente solicitações aguardando análise técnica podem ser aprovadas.");
        }
        return solicitacao;
    }

    private SolicitacaoEpi obterAprovadaTecnica(Long id) {
        SolicitacaoEpi solicitacao = solicitacaoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NaoEncontradoException("Solicitação não encontrada (id " + id + ")."));
        if (solicitacao.getStatus() != StatusSolicitacaoEpi.APROVADO_TST) {
            throw new RegraNegocioException("Somente solicitações aprovadas tecnicamente podem ser entregues.");
        }
        return solicitacao;
    }

    private void exigirPerfil(Usuario usuario, Perfil... perfisPermitidos) {
        if (usuario == null || usuario.getPerfil() == null ||
                !List.of(perfisPermitidos).contains(usuario.getPerfil())) {
            throw new RegraNegocioException("Seu perfil não tem permissão para executar esta etapa.");
        }
    }

    private String justificativaDaEntrega(SolicitacaoEpi solicitacao) {
        String prefixo = "Atendimento da solicitação #" + solicitacao.getId();
        String justificativa = solicitacao.getJustificativa();
        return justificativa == null ? prefixo : prefixo + ": " + justificativa;
    }
}
