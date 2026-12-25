package bg.tues.schoolhub.controller;

import bg.tues.schoolhub.controller.dto.TeacherRequest;
import bg.tues.schoolhub.model.Teacher;
import bg.tues.schoolhub.service.TeacherService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController extends CrudController<Teacher, TeacherRequest> {

    public TeacherController(TeacherService service) {
        super(service);
    }

    @Override
    protected Teacher toModel(Integer id, TeacherRequest request) {
        return new Teacher(id, request.firstName(), request.lastName(), request.subjectIds());
    }
}
