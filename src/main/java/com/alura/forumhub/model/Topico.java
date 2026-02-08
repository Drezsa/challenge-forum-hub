package com.alura.forumhub.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "topicos", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"titulo", "mensagem"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Topico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Título é obrigatório")
    @Column(nullable = false)
    private  String titulo;

    @NotBlank(message = "Mensagem é obrigatória")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensagem;

    private LocalDateTime dataCriacao;

    @NotBlank(message = "Estado é obrigatório")
    private String estado;

    @NotBlank(message = "Autor é obrigatório")
    private String autor;

    @NotBlank(message = "Curso é obrigatório")
    private String curso;
}
