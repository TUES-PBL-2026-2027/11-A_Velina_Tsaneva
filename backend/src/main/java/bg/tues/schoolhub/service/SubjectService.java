package bg.tues.schoolhub.service;

import bg.tues.schoolhub.model.Subject;
import bg.tues.schoolhub.repository.SubjectRepository;
import org.springframework.stereotype.Service;

@Service
public class SubjectService extends CrudService<Subject> {

    public SubjectService(SubjectRepository repository) {
        super(repository);
    }
}
