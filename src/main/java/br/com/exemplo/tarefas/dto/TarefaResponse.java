package br.com.exemplo.tarefas.dto;

import br.com.exemplo.tarefas.model.Tarefa;

public class TarefaResponse {
    private Long id;
    private String titulo;
    private Tarefa.Status status;

    public TarefaResponse(Long id, String titulo, Tarefa.Status status) {
        this.id = id; this.titulo = titulo; this.status = status;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public Tarefa.Status getStatus() { return status; }
}
