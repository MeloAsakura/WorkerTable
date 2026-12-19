package worktable.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    private String firstName;
    private String lastName;
    private String email;
    private String password;

    @OneToMany(mappedBy = "user",orphanRemoval = true,cascade = CascadeType.ALL)
    private List<Box> boxes = new ArrayList<>();

    @ManyToMany(mappedBy = "participantes")
    private Set<Task> taskParticipadas = new HashSet<>();

    public User(String firstName, String lastName, String email, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
    }
    protected User(){}

    public String getFirstName(){
        return firstName;
    }
    public void setLastName(String lastname){
        this.lastName= lastname;
    }
    public Long getId(){return userId;}
    public String getEmail(){ return this.email;}

    public void createBox(Box box){
       boxes.add(box);
       box.setUser(this);
    }
    public void deleteBox(Box box){
        boxes.remove(box);
        box.setUser(null);
    }

    public Set<Task> getTaskParticipadas(){
        return taskParticipadas;
    }
}
