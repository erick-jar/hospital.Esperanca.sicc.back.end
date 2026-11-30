package br.com.hospitalesperanca.sicc.model;

public enum StatusSolicitacaoEpi {
    AGUARDANDO_TST,
    APROVADO_TST,
    ENTREGUE,
    RECUSADO,

    /** Estados antigos mantidos para leitura de registros anteriores à aprovação em duas etapas. */
    @Deprecated
    PENDENTE,
    @Deprecated
    APROVADA,
    @Deprecated
    REJEITADA,
    @Deprecated
    ATENDIDA;

    public StatusSolicitacaoEpi estadoAtual() {
        return switch (this) {
            case PENDENTE -> AGUARDANDO_TST;
            case APROVADA -> APROVADO_TST;
            case ATENDIDA -> ENTREGUE;
            case REJEITADA -> RECUSADO;
            default -> this;
        };
    }
}
