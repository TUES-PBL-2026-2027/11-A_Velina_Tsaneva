package bg.tues.schoolhub.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bg.tues.schoolhub.exception.InvalidDataException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class TimeSlotTest {

    private final TimeSlot firstLesson = slot(DayOfWeek.MONDAY, "08:00", "08:45");

    @Test
    void overlapsWhenOneLessonStartsBeforeTheOtherEnds() {
        assertTrue(firstLesson.overlaps(slot(DayOfWeek.MONDAY, "08:40", "09:25")));
    }

    @Test
    void overlapsWhenOneLessonIsInsideTheOther() {
        assertTrue(firstLesson.overlaps(slot(DayOfWeek.MONDAY, "08:10", "08:20")));
    }

    @Test
    void doesNotOverlapWhenLessonsAreBackToBack() {
        TimeSlot secondLesson = slot(DayOfWeek.MONDAY, "08:45", "09:30");

        assertFalse(firstLesson.overlaps(secondLesson));
        assertFalse(secondLesson.overlaps(firstLesson));
    }

    @Test
    void doesNotOverlapOnDifferentDays() {
        assertFalse(firstLesson.overlaps(slot(DayOfWeek.TUESDAY, "08:00", "08:45")));
    }

    @Test
    void rejectsEndBeforeStart() {
        assertThrows(InvalidDataException.class, () -> slot(DayOfWeek.MONDAY, "09:00", "08:00"));
    }

    @Test
    void rejectsLessonWithNoDuration() {
        assertThrows(InvalidDataException.class, () -> slot(DayOfWeek.MONDAY, "08:00", "08:00"));
    }

    @Test
    void rejectsWeekend() {
        assertThrows(InvalidDataException.class, () -> slot(DayOfWeek.SATURDAY, "08:00", "08:45"));
    }

    @Test
    void rejectsMissingDay() {
        assertThrows(InvalidDataException.class, () -> slot(null, "08:00", "08:45"));
    }

    private static TimeSlot slot(DayOfWeek day, String start, String end) {
        return new TimeSlot(day, LocalTime.parse(start), LocalTime.parse(end));
    }
}
