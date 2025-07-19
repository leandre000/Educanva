package com.ams.model;

import lombok.Data;
import javax.persistence.*;
import java.util.List;

@Data
@Entity
@Table()
public class ClassRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String subject;

    @Column()
    private String academicYear;

    @Column(nullable = false)
    private String status = "ACTIVE";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn()
    private User teacher;

    @ManyToOne(fetch = FetchType.LAZY)  // Added this line to relate ClassRoom with Course
    @JoinColumn(nullable = false)  // Added course_id foreign key
    private Course course;  // New field for Course

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column()
    private Integer maxStudents;

    @Column()
    private Integer currentStudents = 0;

    @ManyToMany
    @JoinTable(
            joinColumns = @JoinColumn(),
            inverseJoinColumns = @JoinColumn()
    )
    private List<User> students;

    // Helper methods
    public void addStudent(User student) {
        students.add(student);
        student.getClassRooms().add(this);
        currentStudents = students.size();
    }

    public void removeStudent(User student) {
        students.remove(student);
        student.getClassRooms().remove(this);
        currentStudents = students.size();
    }

    public boolean hasSpace() {
        return maxStudents == null || currentStudents < maxStudents;
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    public void setId(Long id) {
        this.id = id;
    }
}
