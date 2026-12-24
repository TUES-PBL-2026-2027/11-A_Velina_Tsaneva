package bg.tues.schoolhub.service;

import bg.tues.schoolhub.exception.InvalidDataException;
import bg.tues.schoolhub.exception.ResourceNotFoundException;
import bg.tues.schoolhub.model.Identifiable;
import bg.tues.schoolhub.repository.CrudRepository;
import java.util.List;

/** Общите действия за всички обекти. Наследниците добавят само своите правила. */
public abstract class CrudService<T extends Identifiable> {

    private final CrudRepository<T> repository;

    protected CrudService(CrudRepository<T> repository) {
        this.repository = repository;
    }

    public List<T> findAll() {
        return repository.findAll();
    }

    public T findById(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Няма запис с номер " + id + "."));
    }

    public T create(T entity) {
        checkRules(entity);
        return repository.insert(entity);
    }

    public void update(T entity) {
        findById(entity.getId());
        checkRules(entity);
        repository.update(entity);
    }

    public void delete(int id) {
        findById(id);
        repository.deleteById(id);
    }

    /** По подразбиране няма допълнителни правила. */
    protected void checkRules(T entity) {
    }

    protected <R extends Identifiable> R requireExisting(CrudRepository<R> others, int id, String label) {
        return others.findById(id)
                .orElseThrow(() -> new InvalidDataException("Не съществува " + label + " с номер " + id + "."));
    }
}
