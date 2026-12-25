package bg.tues.schoolhub.repository.jdbc;

import bg.tues.schoolhub.model.SchoolClass;
import bg.tues.schoolhub.repository.SchoolClassRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcSchoolClassRepository extends JdbcNamedRepository<SchoolClass> implements SchoolClassRepository {

    public JdbcSchoolClassRepository(JdbcClient jdbc) {
        super(jdbc, "classes");
    }

    @Override
    protected SchoolClass createEntity(int id, String name) {
        return new SchoolClass(id, name);
    }
}
