package bg.tues.schoolhub.repository;

import bg.tues.schoolhub.model.Student;
import java.util.List;

public interface StudentRepository extends CrudRepository<Student> {

    List<Student> findByClassId(int classId);
}
