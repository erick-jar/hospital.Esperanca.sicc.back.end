package br.com.hospitalesperanca.sicc.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record ConfiguracaoSistemaRequest(
        @Min(value = 1, message = "O aviso de validade deve ser de pelo menos 1 dia.")
        @Max(value = 365, message = "O aviso de validade não pode exceder 365 dias.")
        int diasAvisoValidadeCa,
        boolean alertaEstoqueAtivo,
        boolean alertaValidadeCaAtivo,
        boolean alertaTreinamentoAtivo) {
}
