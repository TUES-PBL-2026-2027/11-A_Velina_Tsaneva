package bg.tues.schoolhub.controller;

import bg.tues.schoolhub.controller.dto.NameRequest;
import bg.tues.schoolhub.model.Room;
import bg.tues.schoolhub.service.RoomService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
public class RoomController extends CrudController<Room, NameRequest> {

    public RoomController(RoomService service) {
        super(service);
    }

    @Override
    protected Room toModel(Integer id, NameRequest request) {
        return new Room(id, request.name());
    }
}
