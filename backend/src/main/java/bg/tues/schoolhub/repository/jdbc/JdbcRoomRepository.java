package bg.tues.schoolhub.repository.jdbc;

import bg.tues.schoolhub.model.Room;
import bg.tues.schoolhub.repository.RoomRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcRoomRepository extends JdbcNamedRepository<Room> implements RoomRepository {

    public JdbcRoomRepository(JdbcClient jdbc) {
        super(jdbc, "rooms");
    }

    @Override
    protected Room createEntity(int id, String name) {
        return new Room(id, name);
    }
}
