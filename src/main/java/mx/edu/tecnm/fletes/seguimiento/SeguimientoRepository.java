package mx.edu.tecnm.fletes.seguimiento;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SeguimientoRepository extends JpaRepository<Seguimiento, Long> {

    List<Seguimiento> findByServicioIdOrderByFechaHoraAscIdAsc(Long servicioId);
}
