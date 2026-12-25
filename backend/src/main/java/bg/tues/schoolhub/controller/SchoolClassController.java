package bg.tues.schoolhub.controller;

import bg.tues.schoolhub.controller.dto.NameRequest;
import bg.tues.schoolhub.model.SchoolClass;
import bg.tues.schoolhub.service.SchoolClassService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/classes")
public class SchoolClassController extends CrudController<SchoolClass, NameRequest> {

    public SchoolClassController(SchoolClassService service) {
        super(service);
    }

    @Override
    protected SchoolClass toModel(Integer id, NameRequest request) {
        return new SchoolClass(id, request.name());
    }
}
