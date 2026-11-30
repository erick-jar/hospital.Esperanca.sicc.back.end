package br.com.hospitalesperanca.sicc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecusaSolicitacaoEpiRequest(
        @NotBlank(message = "A justificativa da recusa é obrigatória.")
        @Size(max = 450, message = "A justificativa deve ter no máximo 450 caracteres.")
        String justificativa) {
}
