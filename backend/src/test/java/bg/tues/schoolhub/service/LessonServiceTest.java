package bg.tues.schoolhub.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import bg.tues.schoolhub.exception.InvalidDataException;
import bg.tues.schoolhub.exception.LessonConflictException;
import bg.tues.schoolhub.exception.ResourceNotFoundException;
import bg.tues.schoolhub.model.Lesson;
import bg.tues.schoolhub.model.Room;
import bg.tues.schoolhub.model.SchoolClass;
import bg.tues.schoolhub.model.Teacher;
import bg.tues.schoolhub.model.TimeSlot;
import bg.tues.schoolhub.repository.InMemoryLessonRepository;
import bg.tues.schoolhub.repository.RoomRepository;
import bg.tues.schoolhub.repository.SchoolClassRepository;
import bg.tues.schoolhub.repository.TeacherRepository;
import bg.tues.schoolhub.service.conflict.ClassConflictRule;
import bg.tues.schoolhub.service.conflict.RoomConflictRule;
import bg.tues.schoolhub.service.conflict.TeacherConflictRule;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LessonServiceTest {

    private static final int MATH = 1;
    private static final int PHYSICS = 2;
    private static final int MISSING_ID = 99;
    private static final TimeSlot FIRST = slot("08:00", "08:45");
    private static final TimeSlot SECOND = slot("08:45", "09:30");

    private final InMemoryLessonRepository lessons = new InMemoryLessonRepository();
    private final SchoolClassRepository classes = mock(SchoolClassRepository.class);
    private final TeacherRepository teachers = mock(TeacherRepository.class);
    private final RoomRepository rooms = mock(RoomRepository.class);
    private final LessonService service = new LessonService(lessons, classes, teachers, rooms,
            List.of(new ClassConflictRule(), new TeacherConflictRule(), new RoomConflictRule()));

    @BeforeEach
    void addSchoolData() {
        when(classes.findById(anyInt())).thenReturn(Optional.of(new SchoolClass(1, "11А")));
        when(rooms.findById(anyInt())).thenReturn(Optional.of(new Room(1, "201")));
        when(teachers.findById(anyInt()))
                .thenReturn(Optional.of(new Teacher(1, "Иван", "Петров", Set.of(MATH))));
    }

    @Test
    void createsLessonWhenScheduleIsFree() {
        Lesson saved = service.create(lesson(null, 1, 1, 1, FIRST));

        assertEquals(List.of(saved), service.findAll());
    }

    @Test
    void allowsBackToBackLessons() {
        service.create(lesson(null, 1, 1, 1, FIRST));
        service.create(lesson(null, 1, 1, 1, SECOND));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void allowsDifferentClassTeacherAndRoomAtTheSameTime() {
        service.create(lesson(null, 1, 1, 1, FIRST));
        service.create(lesson(null, 2, 2, 2, FIRST));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void rejectsSecondLessonForBusyClass() {
        assertConflictWithFirstLesson(lesson(null, 1, 2, 2, FIRST), new ClassConflictRule().message());
    }

    @Test
    void rejectsSecondLessonForBusyTeacher() {
        assertConflictWithFirstLesson(lesson(null, 2, 1, 2, FIRST), new TeacherConflictRule().message());
    }

    @Test
    void rejectsSecondLessonInBusyRoom() {
        assertConflictWithFirstLesson(lesson(null, 2, 2, 1, FIRST), new RoomConflictRule().message());
    }

    @Test
    void updatingLessonDoesNotConflictWithItself() {
        Lesson saved = service.create(lesson(null, 1, 1, 1, FIRST));

        service.update(lesson(saved.getId(), 1, 1, 2, FIRST));

        assertEquals(2, service.findById(saved.getId()).getRoomId());
    }

    @Test
    void rejectsUpdateThatMovesLessonOverAnother() {
        service.create(lesson(null, 1, 1, 1, FIRST));
        Lesson second = service.create(lesson(null, 1, 1, 1, SECOND));
        Lesson moved = lesson(second.getId(), 1, 1, 1, FIRST);

        assertThrows(LessonConflictException.class, () -> service.update(moved));
    }

    @Test
    void rejectsSubjectThatTeacherDoesNotTeach() {
        Lesson physicsLesson = new Lesson(null, 1, 1, PHYSICS, 1, FIRST);

        assertThrows(InvalidDataException.class, () -> service.create(physicsLesson));
    }

    @Test
    void rejectsMissingRoom() {
        when(rooms.findById(MISSING_ID)).thenReturn(Optional.empty());

        assertThrows(InvalidDataException.class, () -> service.create(lesson(null, 1, 1, MISSING_ID, FIRST)));
    }

    @Test
    void rejectsUpdatingMissingLesson() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.update(lesson(MISSING_ID, 1, 1, 1, FIRST)));
    }

    private void assertConflictWithFirstLesson(Lesson conflicting, String expectedMessage) {
        service.create(lesson(null, 1, 1, 1, FIRST));

        LessonConflictException error =
                assertThrows(LessonConflictException.class, () -> service.create(conflicting));
        assertEquals(expectedMessage, error.getMessage());
        assertEquals(1, service.findAll().size());
    }

    private static Lesson lesson(Integer id, int classId, int teacherId, int roomId, TimeSlot timeSlot) {
        return new Lesson(id, classId, teacherId, MATH, roomId, timeSlot);
    }

    private static TimeSlot slot(String start, String end) {
        return new TimeSlot(DayOfWeek.MONDAY, LocalTime.parse(start), LocalTime.parse(end));
    }
}
