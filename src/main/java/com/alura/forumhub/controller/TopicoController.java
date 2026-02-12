package com.alura.forumhub.controller;

import com.alura.forumhub.dto.DadosAtualizacaoDoTopico;
import com.alura.forumhub.dto.DadosCadratroTopico;
import com.alura.forumhub.dto.DadosDetalhamentoDoTopico;
import com.alura.forumhub.dto.DadosListagemDoTopico;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<?> criarTopico(@RequestBody @Valid DadosCadratroTopico dados) {

        //verificar duplicidade
        if (topicoRepository.existsByTituloAndMensagem(dados.titulo(), dados.mensagem())) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Tópico duplicado: já existe um tópico com mesmo título e mensagem");
        }

        // criando entidade topico a partir do DTO
        Topico topico = new Topico(null,
                dados.titulo(),
                dados.mensagem(),
                LocalDateTime.now(),"ABERTO",
                dados.autor(),
                dados.curso());

        //topico.setDataCriacao(LocalDateTime.now());

        // Salvar no banco de dados
        Topico topicoSalvo = topicoRepository.save(topico);

        return ResponseEntity.status(HttpStatus.CREATED).body(topicoSalvo);
    }

    @GetMapping
    public List<DadosListagemDoTopico> listarTopicos() {
        return topicoRepository.findAll()
                .stream()
                .map(t -> new DadosListagemDoTopico(
                        t.getId(),
                        t.getTitulo(),
                        t.getMensagem(),
                        t.getDataCriacao(),
                        t.getEstado(),
                        t.getAutor(),
                        t.getCurso()
                ))
                .toList();
    }


    //public List<Topico> listarTopicos() {
       // return topicoRepository.findAll();
    //}

    //@GetMapping("/recentes")
    //public List<Topico> listarRecentes() {
      //  return topicoRepository.findTop10ByOrderByDataCriacaoAsc();
    //}

    @GetMapping("/recentes")
    public List<DadosListagemDoTopico> listarRecentes() {
        return topicoRepository.findTop10ByOrderByDataCriacaoAsc()
                .stream()
                .map(t -> new DadosListagemDoTopico(
                        t.getId(),
                        t.getTitulo(),
                        t.getMensagem(),
                        t.getDataCriacao(),
                        t.getEstado(),
                        t.getAutor(),
                        t.getCurso()
                ))
                .toList();
    }


    //@GetMapping("/buscar")
    //public List<Topico> buscar(@RequestParam String curso, @RequestParam int ano) {
    //    return topicoRepository.buscarPorCursoEAno(curso, ano);
    //}

    @GetMapping("/buscar")
    public List<DadosListagemDoTopico> buscar(
            @RequestParam String curso,
            @RequestParam int ano) {

        return topicoRepository.buscarPorCursoEAno(curso, ano)
                .stream()
                .map(t -> new DadosListagemDoTopico(
                        t.getId(),
                        t.getTitulo(),
                        t.getMensagem(),
                        t.getDataCriacao(),
                        t.getEstado(),
                        t.getAutor(),
                        t.getCurso()
                ))
                .toList();
    }



    @GetMapping("/paginado")
    public Page<DadosListagemDoTopico> listarPaginado(
            @PageableDefault(
                    size = 10,
                    sort = "dataCriacao",
                    direction = Sort.Direction.ASC
            ) Pageable pageable) {

        return topicoRepository
                .findAll(pageable)
                .map(t -> new DadosListagemDoTopico(
                        t.getId(),
                        t.getTitulo(),
                        t.getMensagem(),
                        t.getDataCriacao(),
                        t.getEstado(),
                        t.getAutor(),
                        t.getCurso()
                ));


    }

    @GetMapping("/{id}")
    public ResponseEntity<?> detalhar(@PathVariable Long id) {

        Optional<Topico> topico = topicoRepository.findById(id);

        if (topico.isPresent()) {
            Topico t = topico.get();
            return ResponseEntity.ok(new DadosDetalhamentoDoTopico(
                    t.getId(),
                    t.getTitulo(),
                    t.getMensagem(),
                    t.getDataCriacao(),
                    t.getEstado(),
                    t.getAutor(),
                    t.getCurso()
            ));
        }

        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid DadosAtualizacaoDoTopico dados) {

        Optional<Topico> optionalTopico = topicoRepository.findById(id);

        if (optionalTopico.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Topico topico = optionalTopico.get();

        // Regra de negócio: não permitir duplicados
        boolean existeDuplicado =
                topicoRepository.existsByTituloAndMensagem(
                        dados.titulo(),
                        dados.mensagem()
                );

        if (existeDuplicado &&
                !(topico.getTitulo().equals(dados.titulo()) &&
                        topico.getMensagem().equals(dados.mensagem()))) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Tópico duplicado");
        }

        topico.setTitulo(dados.titulo());
        topico.setMensagem(dados.mensagem());
        topico.setAutor(dados.autor());
        topico.setCurso(dados.curso());
        topico.setEstado(dados.estado());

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
