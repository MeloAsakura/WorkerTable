package org.example.worktable.Entity;

import jakarta.persistence.*;
import org.example.worktable.enums.Completed;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long taskId;

    private String nameTask;
    private String descricaoTask;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private LocalTime hora;

    @Enumerated(EnumType.STRING)
    @Column(name="status",nullable = false)
    private Completed completed = Completed.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_box",nullable = false)
    private Box box;

    @ManyToMany
    @JoinTable(name="task_participantes",
    joinColumns = @JoinColumn(name = "task_id"),
    inverseJoinColumns = @JoinColumn(name="participante_id")
    )
    private Set<User> participantes = new HashSet<>();


    protected Task(){}
    public Task(String nome){
        this.nameTask=nome;
    }

    public Long getId(){ return taskId;}
    public String getNameTask(){ return nameTask;}
    public String getDescricao(){ return descricaoTask;}
    public void complete(){
        completed=Completed.FINISHED;
    }
    public void setBox(Box box){ this.box=box; }

    public void addParticipante(User user){
        participantes.add(user);
        user.getTaskParticipadas().add(this);
    }
    public void removeParticipante(User user){
        participantes.remove(user);
        user.getTaskParticipadas().remove(this);
    }
}
