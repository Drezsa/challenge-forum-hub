package com.alura.forumhub.controller;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.alura.forumhub.repository.TopicoRepository;
import com.alura.forumhub.model.Topico;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    @GetMapping
    public List<Topico> listarTopicos() {
        return topicoRepository.findAll();
    }

    // Criar um novo tópico com validação e verificação de duplicidade
    @PostMapping
    @Transactional
    public ResponseEntity<?> criarTopico(@RequestBody @Valid Topico topico) {

        // Checar se já existe um tópico com mesmo título e mensagem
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

}
