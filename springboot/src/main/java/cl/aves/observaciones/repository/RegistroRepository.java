package cl.aves.observaciones.repository;

import cl.aves.observaciones.model.Registro;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RegistroRepository extends JpaRepository<Registro, Integer> {
    @EntityGraph(attributePaths = {"avistamiento", "avistamiento.voluntario", "avistamiento.voluntario.comuna"})
    @Query("SELECT r FROM Registro r WHERE r.eliminado = false "
            + "ORDER BY r.avistamiento.fechaHora DESC, r.id DESC")
    List<Registro> buscarVigentesOrdenados();

    long countByEliminadoFalse();

    long countByEliminadoTrue();
}