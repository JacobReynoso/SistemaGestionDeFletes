package mx.edu.tecnm.fletes.servicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import mx.edu.tecnm.fletes.unidad.TipoUnidad;
import mx.edu.tecnm.fletes.unidad.Unidad;

public interface ServicioRepository extends JpaRepository<ServicioFlete, Long> {

    /** Estados en los que un servicio ocupa su unidad y su operador. */
    List<EstadoServicio> OCUPAN_RECURSOS = List.of(EstadoServicio.ASIGNADO, EstadoServicio.EN_TRANSITO,
            EstadoServicio.INCIDENCIA);

    @EntityGraph(attributePaths = {"cliente", "cotizacion", "cotizacion.ruta", "unidad", "operador"})
    @Query("""
            select s from ServicioFlete s
            where (:clienteId is null or s.cliente.id = :clienteId)
              and (:operadorId is null or s.operador.id = :operadorId)
              and (:estado is null or s.estado = :estado)
            """)
    Page<ServicioFlete> buscar(@Param("clienteId") Long clienteId, @Param("operadorId") Long operadorId,
            @Param("estado") EstadoServicio estado, Pageable pageable);

    /** Otro servicio activo de la unidad cuyo periodo [carga, entrega estimada) se cruza con el indicado. */
    @Query("""
            select case when count(s) > 0 then true else false end from ServicioFlete s
            where s.unidad.id = :unidadId and s.id <> :servicioId and s.estado in :estados
              and s.fechaCarga < :fin and s.fechaEntregaEstimada > :inicio
            """)
    boolean unidadOcupada(@Param("unidadId") Long unidadId, @Param("servicioId") Long servicioId,
            @Param("estados") Collection<EstadoServicio> estados, @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);

    @Query("""
            select case when count(s) > 0 then true else false end from ServicioFlete s
            where s.operador.id = :operadorId and s.id <> :servicioId and s.estado in :estados
              and s.fechaCarga < :fin and s.fechaEntregaEstimada > :inicio
            """)
    boolean operadorOcupado(@Param("operadorId") Long operadorId, @Param("servicioId") Long servicioId,
            @Param("estados") Collection<EstadoServicio> estados, @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);

    /**
     * Disponibilidad de unidades (RF-19): activas, fuera de taller, sin servicio
     * activo que se cruce con el periodo y sin mantenimiento programado en esas fechas.
     */
    @Query("""
            select u from Unidad u
            where u.estatus not in (mx.edu.tecnm.fletes.unidad.EstatusUnidad.BAJA,
                                    mx.edu.tecnm.fletes.unidad.EstatusUnidad.EN_MANTENIMIENTO)
              and (:tipo is null or u.tipo = :tipo)
              and (:pesoKg is null or u.capacidadKg >= :pesoKg)
              and not exists (
                  select 1 from ServicioFlete s
                  where s.unidad = u and s.estado in :estados
                    and s.fechaCarga < :fin and s.fechaEntregaEstimada > :inicio)
              and not exists (
                  select 1 from Mantenimiento m
                  where m.unidad = u
                    and m.estado in (mx.edu.tecnm.fletes.mantenimiento.EstadoMantenimiento.PROGRAMADO,
                                     mx.edu.tecnm.fletes.mantenimiento.EstadoMantenimiento.EN_PROCESO)
                    and m.fechaProgramada between :desde and :hasta)
            order by u.capacidadKg, u.numEconomico
            """)
    List<Unidad> unidadesDisponibles(@Param("tipo") TipoUnidad tipo, @Param("pesoKg") BigDecimal pesoKg,
            @Param("estados") Collection<EstadoServicio> estados, @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin, @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @EntityGraph(attributePaths = {"cotizacion", "cotizacion.ruta"})
    Optional<ServicioFlete> findByFolio(String folio);

    @Query(value = "select nextval('servicio_folio_seq')", nativeQuery = true)
    long siguienteFolio();
}
