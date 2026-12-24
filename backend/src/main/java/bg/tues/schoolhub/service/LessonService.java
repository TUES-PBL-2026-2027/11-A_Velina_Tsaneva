package bg.tues.schoolhub.service;

import bg.tues.schoolhub.exception.InvalidDataException;
import bg.tues.schoolhub.exception.LessonConflictException;
import bg.tues.schoolhub.model.Lesson;
import bg.tues.schoolhub.model.Teacher;
import bg.tues.schoolhub.repository.LessonRepository;
import bg.tues.schoolhub.repository.RoomRepository;
import bg.tues.schoolhub.repository.SchoolClassRepository;
import bg.tues.schoolhub.repository.TeacherRepository;
import bg.tues.schoolhub.service.conflict.LessonConflictRule;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LessonService extends CrudService<Lesson> {

    private final LessonRepository lessons;
    private final SchoolClassRepository classes;
    private final TeacherRepository teachers;
    private final RoomRepository rooms;
    private final List<LessonConflictRule> conflictRules;

    public LessonService(LessonRepository lessons, SchoolClassRepository classes, TeacherRepository teachers,
                         RoomRepository rooms, List<LessonConflictRule> conflictRules) {
        super(lessons);
        this.lessons = lessons;
        this.classes = classes;
        this.teachers = teachers;
        this.rooms = rooms;
        this.conflictRules = conflictRules;
    }

    public List<Lesson> findByClassId(int classId) {
        return lessons.findByClassId(classId);
    }

    public List<Lesson> findByTeacherId(int teacherId) {
        return lessons.findByTeacherId(teacherId);
    }

    @Override
    protected void checkRules(Lesson lesson) {
        requireExisting(classes, lesson.getClassId(), "клас");
        requireExisting(rooms, lesson.getRoomId(), "кабинет");
        checkTeacherTeachesSubject(lesson);
        checkConflicts(lesson);
    }

    private void checkTeacherTeachesSubject(Lesson lesson) {
        Teacher teacher = requireExisting(teachers, lesson.getTeacherId(), "учител");
        if (!teacher.teaches(lesson.getSubjectId())) {
            throw new InvalidDataException("Учителят не преподава избрания предмет.");
        }
    }

    private void checkConflicts(Lesson lesson) {
        for (Lesson existing : lessons.findByDay(lesson.getTimeSlot().day())) {
            if (!isSameLesson(lesson, existing) && lesson.getTimeSlot().overlaps(existing.getTimeSlot())) {
                checkConflictRules(lesson, existing);
            }
        }
    }

    /** При редакция старият запис на същия час не е конфликт. */
    private boolean isSameLesson(Lesson lesson, Lesson existing) {
        return existing.getId().equals(lesson.getId());
    }

    private void checkConflictRules(Lesson lesson, Lesson existing) {
        for (LessonConflictRule rule : conflictRules) {
            if (rule.isBroken(lesson, existing)) {
                throw new LessonConflictException(rule.message());
            }
        }
    }
}
