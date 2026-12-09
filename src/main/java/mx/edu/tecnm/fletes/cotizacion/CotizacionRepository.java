package mx.edu.tecnm.fletes.cotizacion;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {

    @EntityGraph(attributePaths = {"cliente", "ruta"})
    @Query("""
            select c from Cotizacion c
            where (:clienteId is null or c.cliente.id = :clienteId)
              and (:estado is null or c.estado = :estado)
            """)
    Page<Cotizacion> buscar(@Param("clienteId") Long clienteId, @Param("estado") EstadoCotizacion estado,
            Pageable pageable);

    @Query(value = "select nextval('cotizacion_folio_seq')", nativeQuery = true)
    long siguienteFolio();
}
