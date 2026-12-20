package worktable.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Box {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long boxId;

    private String name;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id",nullable = false)
    private User user;

    @OneToMany(mappedBy = "box", cascade= CascadeType.ALL,orphanRemoval = true)
    private List<Task>tasks=new ArrayList<>();

    protected Box(){}

    public Box(String name) {
        this.name = name;
    }

    public Long getId(){
        return boxId;
    }
    public String getNameBox(){
        return name;
    }
    public User getUser(){
        return user;
    }
    public void setName(String novoNome){
        this.name=novoNome;
    }
    public List<Task> getTask(){
        return Collections.unmodifiableList(tasks);
    }

    public void addTask(Task task){
        tasks.add(task);
        task.setBox(this);
    }
    public void removeTask(Task task){
        tasks.remove(task);
        task.setBox(null);
    }

    public void setUser(User user){
        this.user=user;
    }
}
