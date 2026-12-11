package users.template.MajorReqs;

import jakarta.persistence.*;

/*
    One user's two checkboxes for one course, saved by course code (not by position in a list), so:
    - reordering or adding courses in the catalog never moves anyone's checkmarks, and
    - switching majors keeps the boxes of every course the new major also lists (and switching back restores
      the rest).
    A row only exists once the user has clicked one of the course's boxes.
 */
@Entity
@Table(name = "user_course")
public class UserCourse {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_course_seq")
    @SequenceGenerator(name = "user_course_seq", sequenceName = "user_course_seq", allocationSize = 1)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requirements_id", nullable = false)
    private Requirements requirements;

    @Column(name = "course_code", nullable = false, length = 20)
    private String courseCode;

    //the big box: "I've taken this course"
    @Column(nullable = false)
    private boolean completed;

    //the small box, checked by hand. The automatic check is calculated from prerequisite links, never stored.
    @Column(name = "prereqs_checked", nullable = false)
    private boolean prereqsChecked;

    protected UserCourse() {}

    public UserCourse(Requirements requirements, String courseCode) {
        this.requirements = requirements;
        this.courseCode = courseCode;
    }

    public String getCourseCode() {return courseCode;}
    public boolean isCompleted() {return completed;}
    public void setCompleted(boolean completed) {this.completed = completed;}
    public boolean isPrereqsChecked() {return prereqsChecked;}
    public void setPrereqsChecked(boolean prereqsChecked) {this.prereqsChecked = prereqsChecked;}
}
