package bg.tues.schoolhub.repository;

import bg.tues.schoolhub.model.Lesson;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Пази часовете в паметта, за да вървят тестовете без истинска база. */
public class InMemoryLessonRepository implements LessonRepository {

    private final Map<Integer, Lesson> lessons = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public List<Lesson> findAll() {
        return new ArrayList<>(lessons.values());
    }

    @Override
    public Optional<Lesson> findById(int id) {
        return Optional.ofNullable(lessons.get(id));
    }

    @Override
    public List<Lesson> findByDay(DayOfWeek day) {
        return findAll().stream().filter(lesson -> lesson.getTimeSlot().day() == day).toList();
    }

    @Override
    public List<Lesson> findByClassId(int classId) {
        return findAll().stream().filter(lesson -> lesson.getClassId() == classId).toList();
    }

    @Override
    public List<Lesson> findByTeacherId(int teacherId) {
        return findAll().stream().filter(lesson -> lesson.getTeacherId() == teacherId).toList();
    }

    @Override
    public Lesson insert(Lesson lesson) {
        Lesson saved = new Lesson(nextId, lesson.getClassId(), lesson.getTeacherId(),
                lesson.getSubjectId(), lesson.getRoomId(), lesson.getTimeSlot());
        lessons.put(nextId, saved);
        nextId++;
        return saved;
    }

    @Override
    public void update(Lesson lesson) {
        lessons.put(lesson.getId(), lesson);
    }

    @Override
    public void deleteById(int id) {
        lessons.remove(id);
    }
}
