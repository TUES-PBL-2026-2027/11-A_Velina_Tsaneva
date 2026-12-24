package bg.tues.schoolhub.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import bg.tues.schoolhub.exception.InvalidDataException;
import bg.tues.schoolhub.exception.ResourceNotFoundException;
import bg.tues.schoolhub.model.SchoolClass;
import bg.tues.schoolhub.model.Student;
import bg.tues.schoolhub.repository.SchoolClassRepository;
import bg.tues.schoolhub.repository.StudentRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class StudentServiceTest {

    private static final int EXISTING_CLASS = 1;
    private static final int MISSING_ID = 99;

    private final StudentRepository students = mock(StudentRepository.class);
    private final SchoolClassRepository classes = mock(SchoolClassRepository.class);
    private final StudentService service = new StudentService(students, classes);

    @Test
    void createsStudentInExistingClass() {
        when(classes.findById(EXISTING_CLASS)).thenReturn(Optional.of(new SchoolClass(EXISTING_CLASS, "11А")));
        Student student = new Student(null, "Мария", "Иванова", EXISTING_CLASS);

        service.create(student);

        verify(students).insert(student);
    }

    @Test
    void rejectsStudentInMissingClass() {
        Student student = new Student(null, "Мария", "Иванова", MISSING_ID);

        assertThrows(InvalidDataException.class, () -> service.create(student));
        verify(students, never()).insert(any());
    }

    @Test
    void rejectsDeletingMissingStudent() {
        assertThrows(ResourceNotFoundException.class, () -> service.delete(MISSING_ID));
        verify(students, never()).deleteById(anyInt());
    }

    @Test
    void rejectsBlankFirstName() {
        assertThrows(InvalidDataException.class, () -> new Student(null, "  ", "Иванова", EXISTING_CLASS));
    }

    @Test
    void removesSpacesAroundName() {
        assertEquals("Мария", new Student(null, " Мария ", "Иванова", EXISTING_CLASS).getFirstName());
    }
}
