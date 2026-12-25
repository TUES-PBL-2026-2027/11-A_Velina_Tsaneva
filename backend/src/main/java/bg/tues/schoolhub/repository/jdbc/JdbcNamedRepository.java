package bg.tues.schoolhub.repository.jdbc;

import bg.tues.schoolhub.model.NamedEntity;
import bg.tues.schoolhub.repository.CrudRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Общият SQL за таблиците, които имат само номер и име. */
abstract class JdbcNamedRepository<T extends NamedEntity> implements CrudRepository<T> {

    private final JdbcClient jdbc;
    private final String table;

    /** Името на таблицата идва само от нашия код, никога от потребителя. */
    protected JdbcNamedRepository(JdbcClient jdbc, String table) {
        this.jdbc = jdbc;
        this.table = table;
    }

    protected abstract T createEntity(int id, String name);

    @Override
    public List<T> findAll() {
        return jdbc.sql("SELECT id, name FROM " + table + " ORDER BY name")
                .query(this::mapRow)
                .list();
    }

    @Override
    public Optional<T> findById(int id) {
        return jdbc.sql("SELECT id, name FROM " + table + " WHERE id = :id")
                .param("id", id)
                .query(this::mapRow)
                .optional();
    }

    @Override
    public T insert(T entity) {
        int id = jdbc.sql("INSERT INTO " + table + " (name) VALUES (:name) RETURNING id")
                .param("name", entity.getName())
                .query(Integer.class)
                .single();
        return createEntity(id, entity.getName());
    }

    @Override
    public void update(T entity) {
        jdbc.sql("UPDATE " + table + " SET name = :name WHERE id = :id")
                .param("name", entity.getName())
                .param("id", entity.getId())
                .update();
    }

    @Override
    public void deleteById(int id) {
        jdbc.sql("DELETE FROM " + table + " WHERE id = :id")
                .param("id", id)
                .update();
    }

    private T mapRow(ResultSet row, int rowNumber) throws SQLException {
        return createEntity(row.getInt("id"), row.getString("name"));
    }
}
