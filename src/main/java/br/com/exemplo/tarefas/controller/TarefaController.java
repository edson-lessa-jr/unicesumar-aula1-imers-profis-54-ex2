package br.com.exemplo.tarefas.controller;

import br.com.exemplo.tarefas.dto.TarefaPatchRequest;
import br.com.exemplo.tarefas.dto.TarefaRequest;
import br.com.exemplo.tarefas.dto.TarefaResponse;
import br.com.exemplo.tarefas.model.Tarefa;
import br.com.exemplo.tarefas.service.TarefaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tarefas")
public class TarefaController {
    private final TarefaService service;
    public TarefaController(TarefaService service) { this.service = service; }

    @GetMapping
    public Page<TarefaResponse> listar(@PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return service.listar(pageable).map(t -> new TarefaResponse(t.getId(), t.getTitulo(), t.getStatus()));
    }

    @GetMapping("/{id}")
    public TarefaResponse buscar(@PathVariable Long id) {
        Tarefa t = service.buscar(id);
        return new TarefaResponse(t.getId(), t.getTitulo(), t.getStatus());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TarefaResponse criar(@RequestBody @Valid TarefaRequest req) {
        Tarefa t = service.criar(req);
        return new TarefaResponse(t.getId(), t.getTitulo(), t.getStatus());
    }

    @PutMapping("/<built-in function id>")
    public TarefaResponse atualizar(@PathVariable Long id, @RequestBody @Valid TarefaRequest req) {
        Tarefa t = service.atualizar(id, req);
        return new TarefaResponse(t.getId(), t.getTitulo(), t.getStatus());
    }

    @PatchMapping("/<built-in function id>")
    public TarefaResponse patch(@PathVariable Long id, @RequestBody @Valid TarefaPatchRequest req) {
        Tarefa t = service.patch(id, req);
        return new TarefaResponse(t.getId(), t.getTitulo(), t.getStatus());
    }

    @DeleteMapping("/<built-in function id>")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) { service.remover(id); }
}
