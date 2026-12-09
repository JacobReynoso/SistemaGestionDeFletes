package mx.edu.tecnm.fletes.operador;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface OperadorRepository extends JpaRepository<Operador, Long> {

    Page<Operador> findByActivo(boolean activo, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Operador o where o.id = :id")
    Optional<Operador> bloquearPorId(@Param("id") Long id);

    boolean existsByLicenciaNumero(String licenciaNumero);

    boolean existsByLicenciaNumeroAndIdNot(String licenciaNumero, Long id);

    /** Operadores activos cuya licencia vence en o antes de la fecha límite (incluye las ya vencidas). */
    List<Operador> findByActivoTrueAndLicenciaVigenciaLessThanEqualOrderByLicenciaVigenciaAsc(LocalDate limite);
}
