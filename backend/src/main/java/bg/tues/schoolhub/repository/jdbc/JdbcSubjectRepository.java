package bg.tues.schoolhub.repository.jdbc;

import bg.tues.schoolhub.model.Subject;
import bg.tues.schoolhub.repository.SubjectRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcSubjectRepository extends JdbcNamedRepository<Subject> implements SubjectRepository {

    public JdbcSubjectRepository(JdbcClient jdbc) {
        super(jdbc, "subjects");
    }

    @Override
    protected Subject createEntity(int id, String name) {
        return new Subject(id, name);
    }
}
