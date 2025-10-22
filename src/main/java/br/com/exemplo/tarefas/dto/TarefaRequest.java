package br.com.exemplo.tarefas.dto;

import br.com.exemplo.tarefas.model.Tarefa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TarefaRequest {
    @NotBlank @Size(max = 100)
    private String titulo;
    private Tarefa.Status status;

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Tarefa.Status getStatus() { return status; }
    public void setStatus(Tarefa.Status status) { this.status = status; }
}
