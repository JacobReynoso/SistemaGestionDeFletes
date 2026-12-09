package mx.edu.tecnm.fletes.factura;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FacturaRepository extends JpaRepository<Factura, Long> {

    @EntityGraph(attributePaths = {"servicio", "servicio.cliente"})
    @Query("""
            select f from Factura f
            where (:estado is null or f.estado = :estado)
              and (:clienteId is null or f.servicio.cliente.id = :clienteId)
            """)
    Page<Factura> buscar(@Param("estado") EstadoFactura estado, @Param("clienteId") Long clienteId,
            Pageable pageable);

    boolean existsByServicioId(Long servicioId);
}
