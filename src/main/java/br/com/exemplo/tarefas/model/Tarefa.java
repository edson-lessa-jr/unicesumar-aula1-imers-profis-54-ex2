package br.com.exemplo.tarefas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "tarefas")
public class Tarefa {
    public enum Status { ABERTA, CONCLUIDA }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ABERTA;

    public Tarefa() { }

    public Tarefa(String titulo) {
        this.titulo = titulo;
        this.status = Status.ABERTA;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
