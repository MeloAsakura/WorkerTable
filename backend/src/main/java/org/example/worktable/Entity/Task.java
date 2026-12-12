package org.example.worktable.Entity;

import jakarta.persistence.*;
import org.example.worktable.enums.Completed;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nameTask;
    private String descricaoTask;
    private LocalTime hour;

    @Enumerated(EnumType.STRING)
    private Completed completed = Completed.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "box_id")
    private Box box;

    @ManyToMany
    @JoinTable(
            name="TAREFA_PARTICIPANTE"
    )
    private List<User> participantes = new ArrayList<>();

    protected Task(){}
    public Task(String nome){
        this.nameTask=nome;
    }

    public Long getId(){ return id;}
    public String getNameTask(){ return nameTask;}
    public String getDescricao(){ return descricaoTask;}
    public void complete(){
        completed=Completed.FINISHED;
    }
    public void setBox(Box box){ this.box=box; }
}
