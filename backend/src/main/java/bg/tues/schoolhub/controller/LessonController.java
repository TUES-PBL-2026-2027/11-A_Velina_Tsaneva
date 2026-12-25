package bg.tues.schoolhub.controller;

import bg.tues.schoolhub.controller.dto.LessonRequest;
import bg.tues.schoolhub.model.Lesson;
import bg.tues.schoolhub.model.TimeSlot;
import bg.tues.schoolhub.service.LessonService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lessons")
public class LessonController extends CrudController<Lesson, LessonRequest> {

    private final LessonService service;

    public LessonController(LessonService service) {
        super(service);
        this.service = service;
    }

    @GetMapping(params = "classId")
    public List<Lesson> findByClassId(@RequestParam int classId) {
        return service.findByClassId(classId);
    }

    @GetMapping(params = "teacherId")
    public List<Lesson> findByTeacherId(@RequestParam int teacherId) {
        return service.findByTeacherId(teacherId);
    }

    @Override
    protected Lesson toModel(Integer id, LessonRequest request) {
        TimeSlot timeSlot = new TimeSlot(request.day(), request.start(), request.end());
        return new Lesson(id, request.classId(), request.teacherId(),
                request.subjectId(), request.roomId(), timeSlot);
    }
}
