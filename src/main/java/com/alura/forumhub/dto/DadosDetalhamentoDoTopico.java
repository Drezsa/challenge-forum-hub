package com.alura.forumhub.dto;

import java.time.LocalDateTime;

public record DadosDetalhamentoDoTopico(
        Long id,
        String titulo,
        String mensagem,
        LocalDateTime dataCriacao,
        String estado,
        String autor,
        String curso
) {
}
