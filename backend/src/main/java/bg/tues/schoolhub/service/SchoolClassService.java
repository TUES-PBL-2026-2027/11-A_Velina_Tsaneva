package bg.tues.schoolhub.service;

import bg.tues.schoolhub.model.SchoolClass;
import bg.tues.schoolhub.repository.SchoolClassRepository;
import org.springframework.stereotype.Service;

@Service
public class SchoolClassService extends CrudService<SchoolClass> {

    public SchoolClassService(SchoolClassRepository repository) {
        super(repository);
    }
}
