package bg.tues.schoolhub.controller;

import bg.tues.schoolhub.controller.dto.NameRequest;
import bg.tues.schoolhub.model.Subject;
import bg.tues.schoolhub.service.SubjectService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController extends CrudController<Subject, NameRequest> {

    public SubjectController(SubjectService service) {
        super(service);
    }

    @Override
    protected Subject toModel(Integer id, NameRequest request) {
        return new Subject(id, request.name());
    }
}
