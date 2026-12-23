package worktable.model;

import jakarta.persistence.*;
import worktable.enums.Completed;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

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

    @ManyToMany(mappedBy = "taskGuest", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Guest> guests = new HashSet<>();

    protected Task(){}
    public Task(String nome){
        this.nameTask=nome;
    }

    public Long getId(){ return taskId;}
    public String getNameTask(){ return nameTask;}
    public String getDescricao(){ return descricaoTask;}
    public Completed getStatus(){ return completed;}
    public void complete(){
        completed=Completed.FINISHED;
    }
    public void setBox(Box box){ this.box=box; }
    public void setDescricaoTask(String descricao){
       this.descricaoTask=descricao;
    }


    public void addParticipante(User user){
        participantes.add(user);
        user.getTaskParticipadas().add(this);
    }
    public void removeParticipante(User user){
        participantes.remove(user);
        user.getTaskParticipadas().remove(this);
    }

    public void addGuest(String email,String nome){
       Guest guest=new Guest(email,nome,this);
       this.guests.add(guest);
    }
    public void removeGuest(Guest guest){
        if(guest!=null){
            this.guests.remove(guest);
            guest.removeTask(this);
        }
    }

    public Optional<User> getParticipante(String email){
      return  participantes.stream()
                .filter(e->e.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public void setNomeTask(String nomeTask) {
        this.nameTask = nomeTask;
    }
    public void setHour(LocalTime time){this.hora=time;}
    public LocalTime getHora(){ return hora;}
}
