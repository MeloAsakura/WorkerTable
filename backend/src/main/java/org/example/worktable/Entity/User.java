package org.example.worktable.Entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private String email;
    private String password;

    @OneToMany(mappedBy = "user")
    private List<Box> boxes = new ArrayList<>();

    public User (String firstName, String email,String password){
        this.firstName=firstName;
        this.email=email;
        this.password=password;
    }

    public String getFirstName(){
        return firstName;
    }

    public void createBox(Box box){
       boxes.add(box);
       box.setUser(this);
    }
    public void deleteBox(Box box){
        boxes.remove(box);
        box.setUser(null);
    }
}
