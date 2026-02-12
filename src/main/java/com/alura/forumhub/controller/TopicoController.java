package com.alura.forumhub.controller;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;
import com.alura.forumhub.repository.TopicoRepository;
import com.alura.forumhub.model.Topico;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;


    @PostMapping
    @Transactional
    public ResponseEntity<?> criarTopico(@RequestBody @Valid Topico topico) {

        if (topicoRepository.existsByTituloAndMensagem(topico.getTitulo(), topico.getMensagem())) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Tópico duplicado: já existe um tópico com mesmo título e mensagem");
        }

        // Definir data de criação automaticamente
        topico.setDataCriacao(LocalDateTime.now());

        // Salvar no banco de dados
        Topico topicoSalvo = topicoRepository.save(topico);

        return ResponseEntity.status(HttpStatus.CREATED).body(topicoSalvo);
    }

    @GetMapping
    public List<Topico> listarTopicos() {
        return topicoRepository.findAll();
    }

    @GetMapping("/recentes")
    public List<Topico> listarRecentes() {
        return topicoRepository.findTop10ByOrderByDataCriacaoAsc();
    }

    @GetMapping("/buscar")
    public List<Topico> buscar(@RequestParam String curso, @RequestParam int ano) {
        return topicoRepository.buscarPorCursoEAno(curso, ano);
    }

    @GetMapping("/paginado")
    public Page<Topico> listarPaginado(
            @PageableDefault(
                    size = 10,
                    sort = "dataCriacao",
                    direction = Sort.Direction.ASC
            ) Pageable pageable) {

        return topicoRepository.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> detalhar(@PathVariable Long id) {

        return topicoRepository.findById(id)
                .map(topico -> ResponseEntity.ok(topico))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid Topico dadosAtualizados) {

        Optional<Topico> optionalTopico = topicoRepository.findById(id);

        if (optionalTopico.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Topico topico = optionalTopico.get();

        // Regra de negócio: não permitir duplicados
        boolean existeDuplicado =
                topicoRepository.existsByTituloAndMensagem(
                        dadosAtualizados.getTitulo(),
                        dadosAtualizados.getMensagem()
                );

        if (existeDuplicado &&
                !(topico.getTitulo().equals(dadosAtualizados.getTitulo()) &&
                        topico.getMensagem().equals(dadosAtualizados.getMensagem()))) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Tópico duplicado");
        }

        topico.setTitulo(dadosAtualizados.getTitulo());
        topico.setMensagem(dadosAtualizados.getMensagem());
        topico.setAutor(dadosAtualizados.getAutor());
        topico.setCurso(dadosAtualizados.getCurso());
        topico.setEstado(dadosAtualizados.getEstado());

        return ResponseEntity.ok(topico);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> excluir(@PathVariable Long id){
        Optional<Topico> topicoOptional = topicoRepository.findById(id);

        if (topicoOptional.isPresent()) {
            topicoRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }


}
