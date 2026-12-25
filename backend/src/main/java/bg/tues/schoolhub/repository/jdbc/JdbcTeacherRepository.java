package bg.tues.schoolhub.repository.jdbc;

import bg.tues.schoolhub.model.Teacher;
import bg.tues.schoolhub.repository.TeacherRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Промените в двете таблици са в една транзакция: или стават всички, или нито една. */
@Repository
public class JdbcTeacherRepository implements TeacherRepository {

    private static final String SELECT = """
            SELECT id, first_name, last_name,
                   ARRAY(SELECT subject_id FROM teacher_subjects WHERE teacher_id = teachers.id) AS subject_ids
            FROM teachers
            """;

    private final JdbcClient jdbc;

    public JdbcTeacherRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Teacher> findAll() {
        return jdbc.sql(SELECT + " ORDER BY first_name, last_name")
                .query(this::mapRow)
                .list();
    }

    @Override
    public Optional<Teacher> findById(int id) {
        return jdbc.sql(SELECT + " WHERE id = :id")
                .param("id", id)
                .query(this::mapRow)
                .optional();
    }

    @Override
    @Transactional
    public Teacher insert(Teacher teacher) {
        int id = jdbc.sql("""
                        INSERT INTO teachers (first_name, last_name)
                        VALUES (:firstName, :lastName)
                        RETURNING id
                        """)
                .param("firstName", teacher.getFirstName())
                .param("lastName", teacher.getLastName())
                .query(Integer.class)
                .single();
        for (int subjectId : teacher.getSubjectIds()) {
            addSubject(id, subjectId);
        }
        return new Teacher(id, teacher.getFirstName(), teacher.getLastName(), teacher.getSubjectIds());
    }

    @Override
    @Transactional
    public void update(Teacher teacher) {
        jdbc.sql("UPDATE teachers SET first_name = :firstName, last_name = :lastName WHERE id = :id")
                .param("firstName", teacher.getFirstName())
                .param("lastName", teacher.getLastName())
                .param("id", teacher.getId())
                .update();
        updateSubjects(teacher);
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        jdbc.sql("DELETE FROM teacher_subjects WHERE teacher_id = :id")
                .param("id", id)
                .update();
        jdbc.sql("DELETE FROM teachers WHERE id = :id")
                .param("id", id)
                .update();
    }

    /** Пипа само разликите, защото предмет с часове в разписанието не може да се изтрие и добави наново. */
    private void updateSubjects(Teacher teacher) {
        Set<Integer> oldSubjectIds = findSubjectIds(teacher.getId());
        for (int subjectId : oldSubjectIds) {
            if (!teacher.teaches(subjectId)) {
                removeSubject(teacher.getId(), subjectId);
            }
        }
        for (int subjectId : teacher.getSubjectIds()) {
            if (!oldSubjectIds.contains(subjectId)) {
                addSubject(teacher.getId(), subjectId);
            }
        }
    }

    private Set<Integer> findSubjectIds(int teacherId) {
        return jdbc.sql("SELECT subject_id FROM teacher_subjects WHERE teacher_id = :teacherId")
                .param("teacherId", teacherId)
                .query(Integer.class)
                .set();
    }

    private void addSubject(int teacherId, int subjectId) {
        jdbc.sql("INSERT INTO teacher_subjects (teacher_id, subject_id) VALUES (:teacherId, :subjectId)")
                .param("teacherId", teacherId)
                .param("subjectId", subjectId)
                .update();
    }

    private void removeSubject(int teacherId, int subjectId) {
        jdbc.sql("DELETE FROM teacher_subjects WHERE teacher_id = :teacherId AND subject_id = :subjectId")
                .param("teacherId", teacherId)
                .param("subjectId", subjectId)
                .update();
    }

    private Teacher mapRow(ResultSet row, int rowNumber) throws SQLException {
        Integer[] subjectIds = (Integer[]) row.getArray("subject_ids").getArray();
        return new Teacher(row.getInt("id"), row.getString("first_name"),
                row.getString("last_name"), Set.of(subjectIds));
    }
}
