package ar.edu.turnos.domain.port;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BaseRepository<T, ID> {
    Optional<T> findById(ID id);
    T save(T entity);
    void delete(T entity);
    List<T> findAll();
}
