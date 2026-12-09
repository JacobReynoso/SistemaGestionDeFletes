package mx.edu.tecnm.fletes.mantenimiento;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MantenimientoRepository extends JpaRepository<Mantenimiento, Long> {

    @EntityGraph(attributePaths = "unidad")
    Page<Mantenimiento> findByUnidadId(Long unidadId, Pageable pageable);

    @EntityGraph(attributePaths = "unidad")
    List<Mantenimiento> findByEstadoAndFechaProgramadaLessThanEqualOrderByFechaProgramadaAsc(
            EstadoMantenimiento estado, LocalDate limite);

    boolean existsByUnidadIdAndEstadoInAndFechaProgramadaBetween(Long unidadId,
            Collection<EstadoMantenimiento> estados, LocalDate desde, LocalDate hasta);

    boolean existsByUnidadIdAndEstadoAndIdNot(Long unidadId, EstadoMantenimiento estado, Long id);
}
