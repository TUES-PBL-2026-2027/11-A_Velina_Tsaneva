package bg.tues.schoolhub.repository.jdbc;

import bg.tues.schoolhub.model.Student;
import bg.tues.schoolhub.repository.StudentRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcStudentRepository implements StudentRepository {

    private static final String SELECT = "SELECT id, first_name, last_name, class_id FROM students";
    private static final String ORDER = " ORDER BY first_name, last_name";

    private final JdbcClient jdbc;

    public JdbcStudentRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Student> findAll() {
        return jdbc.sql(SELECT + ORDER)
                .query(this::mapRow)
                .list();
    }

    @Override
    public List<Student> findByClassId(int classId) {
        return jdbc.sql(SELECT + " WHERE class_id = :classId" + ORDER)
                .param("classId", classId)
                .query(this::mapRow)
                .list();
    }

    @Override
    public Optional<Student> findById(int id) {
        return jdbc.sql(SELECT + " WHERE id = :id")
                .param("id", id)
                .query(this::mapRow)
                .optional();
    }

    @Override
    public Student insert(Student student) {
        int id = jdbc.sql("""
                        INSERT INTO students (first_name, last_name, class_id)
                        VALUES (:firstName, :lastName, :classId)
                        RETURNING id
                        """)
                .param("firstName", student.getFirstName())
                .param("lastName", student.getLastName())
                .param("classId", student.getClassId())
                .query(Integer.class)
                .single();
        return new Student(id, student.getFirstName(), student.getLastName(), student.getClassId());
    }

    @Override
    public void update(Student student) {
        jdbc.sql("""
                        UPDATE students
                        SET first_name = :firstName, last_name = :lastName, class_id = :classId
                        WHERE id = :id
                        """)
                .param("firstName", student.getFirstName())
                .param("lastName", student.getLastName())
                .param("classId", student.getClassId())
                .param("id", student.getId())
                .update();
    }

    @Override
    public void deleteById(int id) {
        jdbc.sql("DELETE FROM students WHERE id = :id")
                .param("id", id)
                .update();
    }

    private Student mapRow(ResultSet row, int rowNumber) throws SQLException {
        return new Student(row.getInt("id"), row.getString("first_name"),
                row.getString("last_name"), row.getInt("class_id"));
    }
}
