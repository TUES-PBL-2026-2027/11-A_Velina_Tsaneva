package bg.tues.schoolhub.service.conflict;

import bg.tues.schoolhub.model.Lesson;
import org.springframework.stereotype.Component;

@Component
public class TeacherConflictRule implements LessonConflictRule {

    @Override
    public boolean isBroken(Lesson lesson, Lesson existing) {
        return lesson.getTeacherId() == existing.getTeacherId();
    }

    @Override
    public String message() {
        return "Учителят вече има час по това време.";
    }
}
