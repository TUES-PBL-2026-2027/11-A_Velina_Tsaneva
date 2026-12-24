package bg.tues.schoolhub.service.conflict;

import bg.tues.schoolhub.model.Lesson;
import org.springframework.stereotype.Component;

@Component
public class RoomConflictRule implements LessonConflictRule {

    @Override
    public boolean isBroken(Lesson lesson, Lesson existing) {
        return lesson.getRoomId() == existing.getRoomId();
    }

    @Override
    public String message() {
        return "Кабинетът вече е зает по това време.";
    }
}
