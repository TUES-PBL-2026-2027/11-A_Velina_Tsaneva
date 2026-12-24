package bg.tues.schoolhub.service.conflict;

import bg.tues.schoolhub.model.Lesson;
import org.springframework.stereotype.Component;

@Component
public class ClassConflictRule implements LessonConflictRule {

    @Override
    public boolean isBroken(Lesson lesson, Lesson existing) {
        return lesson.getClassId() == existing.getClassId();
    }

    @Override
    public String message() {
        return "Класът вече има час по това време.";
    }
}
