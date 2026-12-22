package worktable.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;

import java.util.Set;

@Entity
public class Guest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_guest;
    private String nameGuest;
    @Email
    private String emailGuest;

    @ManyToMany(optional = false)
    @JoinColumn(name="task_id",nullable = false)
    private Set<Task> taskGuest;


    public Guest(String emailGuest, String nameGuest, Task task) {
        this.emailGuest = emailGuest;
        this.nameGuest = nameGuest;
        this.task = task;
    }

    public void setTask(Task task) {
        this.task = task;
    }
}
