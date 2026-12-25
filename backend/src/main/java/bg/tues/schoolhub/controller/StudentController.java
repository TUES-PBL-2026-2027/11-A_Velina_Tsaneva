package bg.tues.schoolhub.controller;

import bg.tues.schoolhub.controller.dto.StudentRequest;
import bg.tues.schoolhub.model.Student;
import bg.tues.schoolhub.service.StudentService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentController extends CrudController<Student, StudentRequest> {

    private final StudentService service;

    public StudentController(StudentService service) {
        super(service);
        this.service = service;
    }

    @GetMapping(params = "classId")
    public List<Student> findByClassId(@RequestParam int classId) {
        return service.findByClassId(classId);
    }

    @Override
    protected Student toModel(Integer id, StudentRequest request) {
        return new Student(id, request.firstName(), request.lastName(), request.classId());
    }
}
