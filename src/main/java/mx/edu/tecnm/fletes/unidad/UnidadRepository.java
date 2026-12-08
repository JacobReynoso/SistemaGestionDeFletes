package mx.edu.tecnm.fletes.unidad;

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

    boolean existsByNumEconomico(String numEconomico);

    boolean existsByNumEconomicoAndIdNot(String numEconomico, Long id);

    boolean existsByPlacas(String placas);

    boolean existsByPlacasAndIdNot(String placas, Long id);
}
