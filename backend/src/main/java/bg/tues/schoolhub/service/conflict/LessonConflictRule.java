package bg.tues.schoolhub.service.conflict;

import bg.tues.schoolhub.model.Lesson;

/** Едно правило за два часа, които се провеждат по едно и също време. */
public interface LessonConflictRule {

    boolean isBroken(Lesson lesson, Lesson existing);

    String message();
}
