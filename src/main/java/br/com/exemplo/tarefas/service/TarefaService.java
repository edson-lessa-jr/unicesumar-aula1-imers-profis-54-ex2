package br.com.exemplo.tarefas.service;

import br.com.exemplo.tarefas.dto.TarefaPatchRequest;
import br.com.exemplo.tarefas.dto.TarefaRequest;
import br.com.exemplo.tarefas.model.Tarefa;
import br.com.exemplo.tarefas.repository.TarefaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TarefaService {
    private final TarefaRepository repo;
    public TarefaService(TarefaRepository repo) { this.repo = repo; }

    public Page<Tarefa> listar(Pageable pageable) { return repo.findAll(pageable); }

    public Tarefa buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Tarefa não encontrada"));
    }

    @Transactional
    public Tarefa criar(TarefaRequest req) {
        Tarefa t = new Tarefa();
        t.setTitulo(req.getTitulo());
        if (req.getStatus() != null) t.setStatus(req.getStatus());
        return repo.save(t);
    }

    @Transactional
    public Tarefa atualizar(Long id, TarefaRequest req) {
        Tarefa t = buscar(id);
        t.setTitulo(req.getTitulo());
        if (req.getStatus() == null) throw new IllegalArgumentException("Status é obrigatório no PUT");
        t.setStatus(req.getStatus());
        return repo.save(t);
    }

    @Transactional
    public Tarefa patch(Long id, TarefaPatchRequest req) {
        Tarefa t = buscar(id);
        if (StringUtils.hasText(req.getTitulo())) t.setTitulo(req.getTitulo());
        if (req.getStatus() != null) t.setStatus(req.getStatus());
        return repo.save(t);
    }

    @Transactional
    public void remover(Long id) {
        Tarefa t = buscar(id);
        repo.delete(t);
    }
}
