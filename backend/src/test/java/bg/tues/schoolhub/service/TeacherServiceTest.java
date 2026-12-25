package bg.tues.schoolhub.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import bg.tues.schoolhub.exception.InvalidDataException;
import bg.tues.schoolhub.model.Subject;
import bg.tues.schoolhub.model.Teacher;
import bg.tues.schoolhub.repository.SubjectRepository;
import bg.tues.schoolhub.repository.TeacherRepository;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TeacherServiceTest {

    private static final int MATH = 1;
    private static final int MISSING_SUBJECT = 99;

    private final TeacherRepository teachers = mock(TeacherRepository.class);
    private final SubjectRepository subjects = mock(SubjectRepository.class);
    private final TeacherService service = new TeacherService(teachers, subjects);

    @BeforeEach
    void addMath() {
        when(subjects.findById(MATH)).thenReturn(Optional.of(new Subject(MATH, "Математика")));
    }

    @Test
    void createsTeacherWithExistingSubject() {
        Teacher teacher = teacherOf(Set.of(MATH));

        service.create(teacher);

        verify(teachers).insert(teacher);
    }

    @Test
    void createsTeacherWithoutSubjects() {
        Teacher teacher = teacherOf(Set.of());

        service.create(teacher);

        verify(teachers).insert(teacher);
    }

    @Test
    void rejectsTeacherWhenOneSubjectIsMissing() {
        Teacher teacher = teacherOf(Set.of(MATH, MISSING_SUBJECT));

        assertThrows(InvalidDataException.class, () -> service.create(teacher));
        verify(teachers, never()).insert(any());
    }

    @Test
    void rejectsMissingSubjectList() {
        assertThrows(InvalidDataException.class, () -> teacherOf(null));
    }

    private static Teacher teacherOf(Set<Integer> subjectIds) {
        return new Teacher(null, "Иван", "Петров", subjectIds);
    }
}
