package bg.tues.schoolhub.service.conflict;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bg.tues.schoolhub.model.Lesson;
import bg.tues.schoolhub.model.TimeSlot;
import java.time.DayOfWeek;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class LessonConflictRulesTest {

    private static final int SUBJECT = 1;

    private final Lesson existing = lesson(1, 1, 1);

    @Test
    void classRuleIsBrokenOnlyBySameClass() {
        LessonConflictRule rule = new ClassConflictRule();

        assertTrue(rule.isBroken(lesson(1, 2, 2), existing));
        assertFalse(rule.isBroken(lesson(2, 1, 1), existing));
    }

    @Test
    void teacherRuleIsBrokenOnlyBySameTeacher() {
        LessonConflictRule rule = new TeacherConflictRule();

        assertTrue(rule.isBroken(lesson(2, 1, 2), existing));
        assertFalse(rule.isBroken(lesson(1, 2, 1), existing));
    }

    @Test
    void roomRuleIsBrokenOnlyBySameRoom() {
        LessonConflictRule rule = new RoomConflictRule();

        assertTrue(rule.isBroken(lesson(2, 2, 1), existing));
        assertFalse(rule.isBroken(lesson(1, 1, 2), existing));
    }

    private static Lesson lesson(int classId, int teacherId, int roomId) {
        TimeSlot timeSlot = new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(8, 45));
        return new Lesson(null, classId, teacherId, SUBJECT, roomId, timeSlot);
    }
}
