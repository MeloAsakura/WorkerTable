package org.example.worktable.repository;

import org.example.worktable.model.User;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {

    //SELECT * FROM USERS WHERE='?'
    Optional<User> findByEmail(String email);

    //SELECT * FROM USER WHERE='?'
    Optional<User> findById(long id);

}
