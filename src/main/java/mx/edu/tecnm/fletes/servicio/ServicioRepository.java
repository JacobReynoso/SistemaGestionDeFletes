package mx.edu.tecnm.fletes.servicio;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServicioRepository extends JpaRepository<ServicioFlete, Long> {

    @EntityGraph(attributePaths = {"cliente", "cotizacion", "cotizacion.ruta"})
    @Query("""
            select s from ServicioFlete s
            where (:clienteId is null or s.cliente.id = :clienteId)
              and (:estado is null or s.estado = :estado)
            """)
    Page<ServicioFlete> buscar(@Param("clienteId") Long clienteId, @Param("estado") EstadoServicio estado,
            Pageable pageable);

    @Query(value = "select nextval('servicio_folio_seq')", nativeQuery = true)
    long siguienteFolio();
}
