package br.com.hospitalesperanca.sicc.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "configuracoes_sistema")
public class ConfiguracaoSistema {

    @Id
    private Long id = 1L;

    @Column(name = "dias_aviso_validade_ca", nullable = false, columnDefinition = "integer default 30")
    private int diasAvisoValidadeCa = 30;

    @Column(name = "alerta_estoque_ativo", nullable = false, columnDefinition = "boolean default true")
    private boolean alertaEstoqueAtivo = true;

    @Column(name = "alerta_validade_ca_ativo", nullable = false, columnDefinition = "boolean default true")
    private boolean alertaValidadeCaAtivo = true;

    @Column(name = "alerta_treinamento_ativo", nullable = false, columnDefinition = "boolean default true")
    private boolean alertaTreinamentoAtivo = true;

    public Long getId() {
        return id;
    }

    public int getDiasAvisoValidadeCa() {
        return diasAvisoValidadeCa;
    }

    public void setDiasAvisoValidadeCa(int diasAvisoValidadeCa) {
        this.diasAvisoValidadeCa = diasAvisoValidadeCa;
    }

    public boolean isAlertaEstoqueAtivo() {
        return alertaEstoqueAtivo;
    }

    public void setAlertaEstoqueAtivo(boolean alertaEstoqueAtivo) {
        this.alertaEstoqueAtivo = alertaEstoqueAtivo;
    }

    public boolean isAlertaValidadeCaAtivo() {
        return alertaValidadeCaAtivo;
    }

    public void setAlertaValidadeCaAtivo(boolean alertaValidadeCaAtivo) {
        this.alertaValidadeCaAtivo = alertaValidadeCaAtivo;
    }

    public boolean isAlertaTreinamentoAtivo() {
        return alertaTreinamentoAtivo;
    }

    public void setAlertaTreinamentoAtivo(boolean alertaTreinamentoAtivo) {
        this.alertaTreinamentoAtivo = alertaTreinamentoAtivo;
    }
}
