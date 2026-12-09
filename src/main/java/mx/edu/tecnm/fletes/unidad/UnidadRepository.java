package mx.edu.tecnm.fletes.unidad;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    boolean existsByNumEconomico(String numEconomico);

    boolean existsByNumEconomicoAndIdNot(String numEconomico, Long id);

    boolean existsByPlacas(String placas);

    boolean existsByPlacasAndIdNot(String placas, Long id);
}
