package cl.aves.observaciones.repository;

import cl.aves.observaciones.model.Log;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogRepository extends JpaRepository<Log, Integer> {
    List<Log> findAllByOrderByFechaDescIdDesc();
}