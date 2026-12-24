package bg.tues.schoolhub.service;

import bg.tues.schoolhub.model.Room;
import bg.tues.schoolhub.repository.RoomRepository;
import org.springframework.stereotype.Service;

@Service
public class RoomService extends CrudService<Room> {

    public RoomService(RoomRepository repository) {
        super(repository);
    }
}
