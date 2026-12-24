package bg.tues.schoolhub.service;

import bg.tues.schoolhub.model.Student;
import bg.tues.schoolhub.repository.SchoolClassRepository;
import bg.tues.schoolhub.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StudentService extends CrudService<Student> {

    private final StudentRepository students;
    private final SchoolClassRepository classes;

    public StudentService(StudentRepository students, SchoolClassRepository classes) {
        super(students);
        this.students = students;
        this.classes = classes;
    }

    public List<Student> findByClassId(int classId) {
        return students.findByClassId(classId);
    }

    @Override
    protected void checkRules(Student student) {
        requireExisting(classes, student.getClassId(), "клас");
    }
}
