package br.com.hospitalesperanca.sicc.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SolicitacaoEpiRequest(
        @NotNull(message = "Selecione o colaborador.")
        Long colaboradorId,

        @NotNull(message = "Selecione o EPI.")
        Long epiId,

        @NotNull(message = "A quantidade é obrigatória.")
        @Min(value = 1, message = "A quantidade deve ser no mínimo 1.")
        Integer quantidade,

        @NotBlank(message = "O motivo da solicitação é obrigatório.")
        @Size(max = 60, message = "O motivo deve ter no máximo 60 caracteres.")
        String motivo,

        @Size(max = 450, message = "A justificativa deve ter no máximo 450 caracteres.")
        String justificativa,

        boolean termoAssinado) {
}
