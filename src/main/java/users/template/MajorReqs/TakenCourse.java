package users.template.MajorReqs;

import jakarta.persistence.*;

/*
    A class the user has taken that isn't in their major's checklists (gen eds, electives, etc.), with its credits.
    Adding one lowers total credits remaining by its credits; deleting it gives them back.
    @ManyToOne: many TakenCourse rows point at one Requirements row (one user's list).
    fetch = LAZY: don't load the whole Requirements row every time we load a course.
 */
@Entity
@Table(name = "taken_courses")
public class TakenCourse {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "taken_course_seq")
    @SequenceGenerator(name = "taken_course_seq", sequenceName = "taken_course_seq", allocationSize = 1)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requirements_id", nullable = false)
    private Requirements requirements;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private int credits;

    protected TakenCourse() {}

    public TakenCourse(Requirements requirements, String name, int credits) {
        this.requirements = requirements;
        this.name = name;
        this.credits = credits;
    }

    public long getId() {return id;}
    public String getName() {return name;}
    public int getCredits() {return credits;}
}
