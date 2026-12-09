package mx.edu.tecnm.fletes.reporte;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import mx.edu.tecnm.fletes.factura.Factura;
import mx.edu.tecnm.fletes.seguimiento.Seguimiento;
import mx.edu.tecnm.fletes.servicio.EstadoServicio;
import mx.edu.tecnm.fletes.servicio.ServicioFlete;

/**
 * Consultas de solo lectura para los reportes. Las agregaciones por estado se
 * resuelven en la base de datos; las demás se calculan en el servicio.
 */
public interface ReporteRepository extends Repository<ServicioFlete, Long> {

    @Query("""
            select s.estado, count(s) from ServicioFlete s
            where s.fechaCarga >= :inicio and s.fechaCarga < :fin
            group by s.estado
            """)
    List<Object[]> contarServiciosPorEstado(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("""
            select f from Factura f join fetch f.servicio s join fetch s.cliente
            where f.fecha >= :inicio and f.fecha < :fin
            """)
    List<Factura> facturasDelPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("""
            select s from ServicioFlete s join fetch s.unidad join fetch s.cotizacion
            where s.estado in :estados and s.fechaCarga >= :inicio and s.fechaCarga < :fin
            """)
    List<ServicioFlete> serviciosRealizados(@Param("estados") Collection<EstadoServicio> estados,
            @Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("""
            select g from Seguimiento g
            where g.servicio.id in :servicioIds
              and g.evento = mx.edu.tecnm.fletes.seguimiento.TipoEventoSeguimiento.SALIDA
            """)
    List<Seguimiento> salidas(@Param("servicioIds") Collection<Long> servicioIds);
}
