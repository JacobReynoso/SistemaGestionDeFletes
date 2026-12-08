package mx.edu.tecnm.fletes.operador;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperadorRepository extends JpaRepository<Operador, Long> {

    Page<Operador> findByActivo(boolean activo, Pageable pageable);

    boolean existsByLicenciaNumero(String licenciaNumero);

    boolean existsByLicenciaNumeroAndIdNot(String licenciaNumero, Long id);

    /** Operadores activos cuya licencia vence en o antes de la fecha límite (incluye las ya vencidas). */
    List<Operador> findByActivoTrueAndLicenciaVigenciaLessThanEqualOrderByLicenciaVigenciaAsc(LocalDate limite);
}
