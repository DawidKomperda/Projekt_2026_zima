package workshop.port;

import java.util.List;
import java.util.Optional;

/**
 * Generyczny port bazowy (Hexagonal Architecture) definiujący wspólny kontrakt CRUD bez zależności od SQL/JDBC.
 */
public interface CrudPort<T, ID> {
    T save(T item);

    List<T> findAll();

    Optional<T> findById(ID id);

    void deleteById(ID id);
}
