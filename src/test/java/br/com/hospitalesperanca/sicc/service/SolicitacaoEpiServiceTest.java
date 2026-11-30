package br.com.hospitalesperanca.sicc.service;

import br.com.hospitalesperanca.sicc.dto.MovimentacaoEpiResponse;
import br.com.hospitalesperanca.sicc.dto.MovimentacaoEpiRequest;
import br.com.hospitalesperanca.sicc.exception.RegraNegocioException;
import br.com.hospitalesperanca.sicc.model.Colaborador;
import br.com.hospitalesperanca.sicc.model.Epi;
import br.com.hospitalesperanca.sicc.model.Perfil;
import br.com.hospitalesperanca.sicc.model.SolicitacaoEpi;
import br.com.hospitalesperanca.sicc.model.StatusMovimentacao;
import br.com.hospitalesperanca.sicc.model.StatusSolicitacaoEpi;
import br.com.hospitalesperanca.sicc.model.TipoMovimentacaoEpi;
import br.com.hospitalesperanca.sicc.model.Usuario;
import br.com.hospitalesperanca.sicc.repository.ColaboradorRepository;
import br.com.hospitalesperanca.sicc.repository.EpiRepository;
import br.com.hospitalesperanca.sicc.repository.SolicitacaoEpiRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.same;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitacaoEpiServiceTest {

    @Mock
    private SolicitacaoEpiRepository solicitacaoRepository;
    @Mock
    private ColaboradorRepository colaboradorRepository;
    @Mock
    private EpiRepository epiRepository;
    @Mock
    private MovimentacaoEpiService movimentacaoService;

    private SolicitacaoEpiService service;

    @BeforeEach
    void setUp() {
        service = new SolicitacaoEpiService(
                solicitacaoRepository, colaboradorRepository, epiRepository, movimentacaoService);
    }

    @Test
    void approvalChangesStatusWithoutRegisteringDelivery() {
        SolicitacaoEpi solicitacao = solicitacao(StatusSolicitacaoEpi.AGUARDANDO_TST);
        Usuario aprovador = usuario(Perfil.TECNICO_SEGURANCA);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(solicitacao)).thenReturn(solicitacao);

        assertEquals(StatusSolicitacaoEpi.APROVADO_TST, service.aprovarTecnica(1L, aprovador).status());

        verify(movimentacaoService, never()).registrar(any(), any());
    }

    @Test
    void deliveryRegistersStockMovementAndCompletesApprovedRequest() {
        SolicitacaoEpi solicitacao = solicitacao(StatusSolicitacaoEpi.APROVADO_TST);
        Usuario entregador = usuario(Perfil.RH);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(solicitacao)).thenReturn(solicitacao);
        when(movimentacaoService.registrar(any(), any())).thenReturn(new MovimentacaoEpiResponse(
                42L, TipoMovimentacaoEpi.ENTREGA, "Colaborador", "MAT-1", "UTI", 7L,
                "Luva", 2, LocalDate.now(), null, "PRIMEIRA_ENTREGA", true,
                StatusMovimentacao.CONCLUIDO, "Solicitação", "Técnico"));

        var response = service.entregar(1L, entregador);

        assertEquals(StatusSolicitacaoEpi.ENTREGUE, response.status());
        assertEquals(42L, response.movimentacaoEpiId());
        ArgumentCaptor<MovimentacaoEpiRequest> request = ArgumentCaptor.forClass(MovimentacaoEpiRequest.class);
        verify(movimentacaoService).registrar(request.capture(), same(entregador));
        assertEquals(TipoMovimentacaoEpi.ENTREGA, request.getValue().tipo());
        assertEquals("MAT-1", request.getValue().matricula());
        assertEquals(2, request.getValue().quantidade());
    }

    @Test
    void pendingRequestCannotBeDelivered() {
        SolicitacaoEpi solicitacao = solicitacao(StatusSolicitacaoEpi.AGUARDANDO_TST);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));

        assertThrows(RegraNegocioException.class, () -> service.entregar(1L, usuario(Perfil.RH)));

        verify(movimentacaoService, never()).registrar(any(), any());
        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void refusalRequiresReasonAndStoresIt() {
        SolicitacaoEpi solicitacao = solicitacao(StatusSolicitacaoEpi.AGUARDANDO_TST);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(solicitacao)).thenReturn(solicitacao);

        var response = service.rejeitar(1L, "  EPI não indicado para a função.  ",
                usuario(Perfil.TECNICO_SEGURANCA));

        assertEquals(StatusSolicitacaoEpi.RECUSADO, response.status());
        assertEquals("EPI não indicado para a função.", response.justificativaRecusa());
    }

    @Test
    void refusalWithoutReasonIsRejectedBeforeLoadingRequest() {
        assertThrows(RegraNegocioException.class, () ->
                service.rejeitar(1L, "  ", usuario(Perfil.TECNICO_SEGURANCA)));

        verify(solicitacaoRepository, never()).findByIdForUpdate(1L);
    }

    @Test
    void onlyTstCanApproveTechnically() {
        assertThrows(RegraNegocioException.class, () ->
                service.aprovarTecnica(1L, usuario(Perfil.RH)));

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void listingShowsOnlyTheRequestsForEachWorkflowStage() {
        SolicitacaoEpi aguardandoTst = solicitacao(StatusSolicitacaoEpi.AGUARDANDO_TST);
        SolicitacaoEpi aprovadaTst = solicitacao(StatusSolicitacaoEpi.APROVADO_TST);
        SolicitacaoEpi entregue = solicitacao(StatusSolicitacaoEpi.ENTREGUE);
        when(solicitacaoRepository.findAllByOrderByCriadaEmDescIdDesc())
                .thenReturn(List.of(aguardandoTst, aprovadaTst, entregue));

        assertIterableEquals(
                List.of(StatusSolicitacaoEpi.AGUARDANDO_TST),
                service.listar(usuario(Perfil.TECNICO_SEGURANCA)).stream()
                        .map(response -> response.status()).toList());
        assertIterableEquals(
                List.of(StatusSolicitacaoEpi.APROVADO_TST),
                service.listar(usuario(Perfil.RH)).stream()
                        .map(response -> response.status()).toList());
        assertIterableEquals(
                List.of(StatusSolicitacaoEpi.AGUARDANDO_TST,
                        StatusSolicitacaoEpi.APROVADO_TST,
                        StatusSolicitacaoEpi.ENTREGUE),
                service.listar(usuario(Perfil.ADMINISTRADOR)).stream()
                        .map(response -> response.status()).toList());
    }

    private SolicitacaoEpi solicitacao(StatusSolicitacaoEpi status) {
        Colaborador colaborador = new Colaborador();
        colaborador.setId(1L);
        colaborador.setNome("Colaborador");
        colaborador.setMatricula("MAT-1");

        Epi epi = new Epi();
        epi.setId(7L);
        epi.setNome("Luva");

        Usuario solicitante = new Usuario();
        solicitante.setNome("RH");

        SolicitacaoEpi solicitacao = new SolicitacaoEpi();
        solicitacao.setColaborador(colaborador);
        solicitacao.setEpi(epi);
        solicitacao.setSolicitante(solicitante);
        solicitacao.setQuantidade(2);
        solicitacao.setMotivo("PRIMEIRA_ENTREGA");
        solicitacao.setTermoAssinado(true);
        solicitacao.setStatus(status);
        return solicitacao;
    }

    private Usuario usuario(Perfil perfil) {
        Usuario usuario = new Usuario();
        usuario.setNome("Usuário");
        usuario.setPerfil(perfil);
        return usuario;
    }
}
