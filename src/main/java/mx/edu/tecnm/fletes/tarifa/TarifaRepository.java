package mx.edu.tecnm.fletes.tarifa;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import mx.edu.tecnm.fletes.unidad.TipoUnidad;

public interface TarifaRepository extends JpaRepository<Tarifa, Long> {

    @EntityGraph(attributePaths = "ruta")
    @Query("""
            select t from Tarifa t
            where (:rutaId is null or t.ruta.id = :rutaId)
              and (:tipoUnidad is null or t.tipoUnidad = :tipoUnidad)
            """)
    Page<Tarifa> buscar(@Param("rutaId") Long rutaId, @Param("tipoUnidad") TipoUnidad tipoUnidad, Pageable pageable);

    /** Tarifa vigente en una fecha: la de inicio de vigencia más reciente que no la supera. */
    @EntityGraph(attributePaths = "ruta")
    Optional<Tarifa> findFirstByRutaIdAndTipoUnidadAndVigenteDesdeLessThanEqualOrderByVigenteDesdeDesc(
            Long rutaId, TipoUnidad tipoUnidad, LocalDate fecha);

    boolean existsByRutaIdAndTipoUnidadAndVigenteDesde(Long rutaId, TipoUnidad tipoUnidad, LocalDate vigenteDesde);

    boolean existsByRutaIdAndTipoUnidadAndVigenteDesdeAndIdNot(Long rutaId, TipoUnidad tipoUnidad,
            LocalDate vigenteDesde, Long id);
}
