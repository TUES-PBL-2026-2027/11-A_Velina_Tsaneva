package bg.tues.schoolhub.service;

import bg.tues.schoolhub.model.Teacher;
import bg.tues.schoolhub.repository.SubjectRepository;
import bg.tues.schoolhub.repository.TeacherRepository;
import org.springframework.stereotype.Service;

@Service
public class TeacherService extends CrudService<Teacher> {

    private final SubjectRepository subjects;

    public TeacherService(TeacherRepository teachers, SubjectRepository subjects) {
        super(teachers);
        this.subjects = subjects;
    }

    @Override
    protected void checkRules(Teacher teacher) {
        for (int subjectId : teacher.getSubjectIds()) {
            requireExisting(subjects, subjectId, "предмет");
        }
    }
}
