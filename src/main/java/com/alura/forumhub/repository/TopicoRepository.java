package com.alura.forumhub.repository;

import org.springframework.data.domain.Example;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.alura.forumhub.model.Topico;

import java.util.List;

@Repository
public interface TopicoRepository extends JpaRepository<Topico, Long> {

    boolean existsByTituloAndMensagem(String titulo, String mensagem);

    List<Topico>findTop10ByOrderByDataCriacaoAsc();

    @Query("""
    SELECT t FROM Topico t
    WHERE t.curso = :curso
    AND YEAR(t.dataCriacao) = :ano
""")
    List<Topico>buscarPorCursoEAno(String curso, int ano);
}
