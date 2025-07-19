package com.ams.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column
    private String description;

    @Column(name = "created_at")
    private Timestamp createdAt;

    @ManyToMany(mappedBy = "courses")
    private Set<User> users = new HashSet<>();

    @OneToMany(mappedBy = "course")
    private Set<Assignment> assignments = new HashSet<>();

    // Added Teacher Relationship (Many-to-One)
    @ManyToOne
    @JoinColumn(name = "teacher_id")  // Foreign key column in the 'courses' table
    private User teacher;

    // Helper method to set the teacher
    public void setTeacher(User teacher) {
        this.teacher = teacher;
    }
}
