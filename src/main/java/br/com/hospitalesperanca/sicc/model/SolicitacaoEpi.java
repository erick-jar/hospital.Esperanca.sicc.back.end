package br.com.hospitalesperanca.sicc.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "solicitacoes_epi")
public class SolicitacaoEpi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "colaborador_id", nullable = false)
    private Colaborador colaborador;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "epi_id", nullable = false)
    private Epi epi;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Usuario solicitante;

    @Column(nullable = false)
    private int quantidade;

    @Column(nullable = false, length = 60)
    private String motivo;

    @Column(length = 500)
    private String justificativa;

    @Column(name = "justificativa_recusa", length = 450)
    private String justificativaRecusa;

    @Column(name = "termo_assinado", nullable = false, columnDefinition = "boolean default false")
    private boolean termoAssinado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusSolicitacaoEpi status = StatusSolicitacaoEpi.AGUARDANDO_TST;

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();

    @Column(name = "movimentacao_epi_id")
    private Long movimentacaoEpiId;

    public Long getId() {
        return id;
    }

    public Colaborador getColaborador() {
        return colaborador;
    }

    public void setColaborador(Colaborador colaborador) {
        this.colaborador = colaborador;
    }

    public Epi getEpi() {
        return epi;
    }

    public void setEpi(Epi epi) {
        this.epi = epi;
    }

    public Usuario getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Usuario solicitante) {
        this.solicitante = solicitante;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }

    public String getJustificativaRecusa() {
        return justificativaRecusa;
    }

    public void setJustificativaRecusa(String justificativaRecusa) {
        this.justificativaRecusa = justificativaRecusa;
    }

    public boolean isTermoAssinado() {
        return termoAssinado;
    }

    public void setTermoAssinado(boolean termoAssinado) {
        this.termoAssinado = termoAssinado;
    }

    public StatusSolicitacaoEpi getStatus() {
        return status.estadoAtual();
    }

    public void setStatus(StatusSolicitacaoEpi status) {
        this.status = status.estadoAtual();
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public Long getMovimentacaoEpiId() {
        return movimentacaoEpiId;
    }

    public void setMovimentacaoEpiId(Long movimentacaoEpiId) {
        this.movimentacaoEpiId = movimentacaoEpiId;
    }
}
