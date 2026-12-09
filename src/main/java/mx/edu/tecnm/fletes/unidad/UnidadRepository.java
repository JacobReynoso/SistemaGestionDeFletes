package mx.edu.tecnm.fletes.unidad;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface UnidadRepository extends JpaRepository<Unidad, Long> {

    @Query("""
            select u from Unidad u
            where (:tipo is null or u.tipo = :tipo)
              and (:estatus is null or u.estatus = :estatus)
            """)
    Page<Unidad> buscar(@Param("tipo") TipoUnidad tipo, @Param("estatus") EstatusUnidad estatus, Pageable pageable);

    /** ¿Hay alguna unidad de ese tipo, no dada de baja, con capacidad suficiente? */
    boolean existsByTipoAndCapacidadKgGreaterThanEqualAndEstatusNot(TipoUnidad tipo, BigDecimal pesoKg,
            EstatusUnidad estatus);

    /** Bloquea la fila de la unidad para que dos asignaciones simultáneas no la tomen a la vez. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Unidad u where u.id = :id")
    Optional<Unidad> bloquearPorId(@Param("id") Long id);

    boolean existsByNumEconomico(String numEconomico);

    boolean existsByNumEconomicoAndIdNot(String numEconomico, Long id);

    boolean existsByPlacas(String placas);

    boolean existsByPlacasAndIdNot(String placas, Long id);
}
