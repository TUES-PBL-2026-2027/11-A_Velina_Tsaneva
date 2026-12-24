package bg.tues.schoolhub.repository;

import bg.tues.schoolhub.model.Lesson;
import java.time.DayOfWeek;
import java.util.List;

public interface LessonRepository extends CrudRepository<Lesson> {

    List<Lesson> findByDay(DayOfWeek day);

    List<Lesson> findByClassId(int classId);

    List<Lesson> findByTeacherId(int teacherId);
}
