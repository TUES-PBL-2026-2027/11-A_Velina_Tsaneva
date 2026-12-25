package bg.tues.schoolhub.repository.jdbc;

import bg.tues.schoolhub.model.Lesson;
import bg.tues.schoolhub.model.TimeSlot;
import bg.tues.schoolhub.repository.LessonRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcLessonRepository implements LessonRepository {

    private static final String SELECT = """
            SELECT id, class_id, teacher_id, subject_id, room_id, day_of_week, start_time, end_time
            FROM lessons
            """;
    private static final String ORDER = " ORDER BY day_of_week, start_time, class_id";

    private final JdbcClient jdbc;

    public JdbcLessonRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Lesson> findAll() {
        return jdbc.sql(SELECT + ORDER)
                .query(this::mapRow)
                .list();
    }

    @Override
    public Optional<Lesson> findById(int id) {
        return jdbc.sql(SELECT + " WHERE id = :id")
                .param("id", id)
                .query(this::mapRow)
                .optional();
    }

    @Override
    public List<Lesson> findByDay(DayOfWeek day) {
        return findWhere("day_of_week", day.getValue());
    }

    @Override
    public List<Lesson> findByClassId(int classId) {
        return findWhere("class_id", classId);
    }

    @Override
    public List<Lesson> findByTeacherId(int teacherId) {
        return findWhere("teacher_id", teacherId);
    }

    @Override
    public Lesson insert(Lesson lesson) {
        int id = withLessonParams("""
                INSERT INTO lessons (class_id, teacher_id, subject_id, room_id, day_of_week, start_time, end_time)
                VALUES (:classId, :teacherId, :subjectId, :roomId, :day, :start, :end)
                RETURNING id
                """, lesson)
                .query(Integer.class)
                .single();
        return new Lesson(id, lesson.getClassId(), lesson.getTeacherId(),
                lesson.getSubjectId(), lesson.getRoomId(), lesson.getTimeSlot());
    }

    @Override
    public void update(Lesson lesson) {
        withLessonParams("""
                UPDATE lessons
                SET class_id = :classId, teacher_id = :teacherId, subject_id = :subjectId, room_id = :roomId,
                    day_of_week = :day, start_time = :start, end_time = :end
                WHERE id = :id
                """, lesson)
                .param("id", lesson.getId())
                .update();
    }

    @Override
    public void deleteById(int id) {
        jdbc.sql("DELETE FROM lessons WHERE id = :id")
                .param("id", id)
                .update();
    }

    /** Името на колоната идва само от методите по-горе, никога от потребителя. */
    private List<Lesson> findWhere(String column, int value) {
        return jdbc.sql(SELECT + " WHERE " + column + " = :value" + ORDER)
                .param("value", value)
                .query(this::mapRow)
                .list();
    }

    private JdbcClient.StatementSpec withLessonParams(String sql, Lesson lesson) {
        return jdbc.sql(sql)
                .param("classId", lesson.getClassId())
                .param("teacherId", lesson.getTeacherId())
                .param("subjectId", lesson.getSubjectId())
                .param("roomId", lesson.getRoomId())
                .param("day", lesson.getTimeSlot().day().getValue())
                .param("start", lesson.getTimeSlot().start())
                .param("end", lesson.getTimeSlot().end());
    }

    private Lesson mapRow(ResultSet row, int rowNumber) throws SQLException {
        TimeSlot timeSlot = new TimeSlot(
                DayOfWeek.of(row.getInt("day_of_week")),
                row.getObject("start_time", LocalTime.class),
                row.getObject("end_time", LocalTime.class));
        return new Lesson(row.getInt("id"), row.getInt("class_id"), row.getInt("teacher_id"),
                row.getInt("subject_id"), row.getInt("room_id"), timeSlot);
    }
}
