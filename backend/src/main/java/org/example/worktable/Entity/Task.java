package org.example.worktable.Entity;

import jakarta.persistence.*;
import org.example.worktable.enums.Completed;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_task;
    private String name_task;
    private String descricao_task;
    private LocalTime hour;

    @Enumerated(EnumType.STRING)
    private Completed completed;

    @ManyToOne
    @JoinColumn(name = "box_id")
    private Box box;

}
