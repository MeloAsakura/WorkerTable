package worktable.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
public class Guest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_guest;
    private String nameGuest;
    @Email
    private String emailGuest;

    @ManyToMany
    @JoinTable(
            name = "task_guest",
            joinColumns = @JoinColumn(name = "guest_id"),
            inverseJoinColumns = @JoinColumn(name = "task_id")
    )
    private Set<Task> taskGuest = new HashSet<>();

    protected Guest() {
    }

    public Guest(String emailGuest, String nameGuest, Task task) {
        this.emailGuest = emailGuest;
        this.nameGuest = nameGuest;
        this.taskGuest.add(task);
    }

    public String getNameGuest() {
        return nameGuest;
    }
    public String getEmailGuest() {
        return emailGuest;
    }

    public void addTask(Task task) {
        if (task != null) {
            taskGuest.add(task);
        }
    }

    public void removeTask(Task task) {
        if (task != null) {
            this.taskGuest.remove(task);
        }
    }

    public Set<Task> getTaskGuest(Long idGuest) {
       if(idGuest==null) throw new NullPointerException("Id nao pode ser nulo");

       Set<Task> taskByGuest=    this.taskGuest.stream().filter(task -> task.getId()
                   .equals(idGuest)).collect(Collectors.toSet());
       if(taskByGuest.isEmpty()) throw new NullPointerException("Convidado sem tarefas");

       return taskByGuest;
    }

}
