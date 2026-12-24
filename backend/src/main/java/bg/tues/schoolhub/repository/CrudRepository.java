package bg.tues.schoolhub.repository;

import bg.tues.schoolhub.model.Identifiable;
import java.util.List;
import java.util.Optional;

public interface CrudRepository<T extends Identifiable> {

    List<T> findAll();

    Optional<T> findById(int id);

    /** Връща записания обект заедно с номера, който базата му е дала. */
    T insert(T entity);

    void update(T entity);

    void deleteById(int id);
}
