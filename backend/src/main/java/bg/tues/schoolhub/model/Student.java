package bg.tues.schoolhub.model;

public class Student extends Person {

    private final int classId;

    public Student(Integer id, String firstName, String lastName, int classId) {
        super(id, firstName, lastName);
        this.classId = classId;
    }

    public int getClassId() {
        return classId;
    }
}
