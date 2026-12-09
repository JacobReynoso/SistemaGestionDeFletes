package mx.edu.tecnm.fletes.cotizacion;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.cliente.Cliente;
import mx.edu.tecnm.fletes.cliente.ClienteService;
import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.common.SolicitudInvalidaException;
import mx.edu.tecnm.fletes.ruta.Ruta;
import mx.edu.tecnm.fletes.ruta.RutaService;
import mx.edu.tecnm.fletes.security.UsuarioActual;
import mx.edu.tecnm.fletes.security.UsuarioActualService;
import mx.edu.tecnm.fletes.servicio.ServicioResponse;
import mx.edu.tecnm.fletes.servicio.ServicioService;
import mx.edu.tecnm.fletes.tarifa.Tarifa;
import mx.edu.tecnm.fletes.usuario.Rol;

@Service
@Transactional(readOnly = true)
public class CotizacionService {

    private final CotizacionRepository repository;
    private final ClienteService clienteService;
    private final RutaService rutaService;
    private final SelectorTipoUnidad selectorTipoUnidad;
    private final ServicioService servicioService;
    private final UsuarioActualService usuarioActualService;
    private final Clock clock;

    public CotizacionService(CotizacionRepository repository, ClienteService clienteService, RutaService rutaService,
            SelectorTipoUnidad selectorTipoUnidad, ServicioService servicioService,
            UsuarioActualService usuarioActualService, Clock clock) {
        this.repository = repository;
        this.clienteService = clienteService;
        this.rutaService = rutaService;
        this.selectorTipoUnidad = selectorTipoUnidad;
        this.servicioService = servicioService;
        this.usuarioActualService = usuarioActualService;
        this.clock = clock;
    }

    /**
     * Solicitud de cotización (RF-05) con cálculo automático del monto (RF-06):
     * busca la ruta, elige la tarifa vigente y genera el folio COT-AAAA-NNN.
     */
    @Transactional
    public CotizacionResponse cotizar(CotizacionRequest req) {
        Cliente cliente = clienteService.buscar(resolverClienteId(req.clienteId()));
        if (!cliente.isActivo()) {
            throw new ReglaNegocioException("El cliente " + cliente.getRazonSocial() + " está desactivado");
        }
        Ruta ruta = rutaService.buscarActiva(req.origen(), req.destino());
        LocalDateTime ahora = LocalDateTime.now(clock);
        Tarifa tarifa = selectorTipoUnidad.seleccionar(ruta.getId(), req.tipoUnidad(), req.pesoKg(), ahora.toLocalDate());
        String folio = String.format("COT-%d-%03d", ahora.getYear(), repository.siguienteFolio());
        Cotizacion cotizacion = new Cotizacion(folio, cliente, ruta, tarifa, req.tipoCarga(), req.pesoKg(), ahora);
        return CotizacionResponse.de(repository.save(cotizacion));
    }

    /** Historial de cotizaciones (RF-07). Un CLIENTE solo ve las suyas. */
    public Page<CotizacionResponse> listar(Long clienteId, EstadoCotizacion estado, Pageable pageable) {
        UsuarioActual actual = usuarioActualService.obtener();
        Long filtroCliente = actual.es(Rol.CLIENTE) ? actual.clienteId() : clienteId;
        return repository.buscar(filtroCliente, estado, pageable).map(CotizacionResponse::de);
    }

    public CotizacionResponse obtener(Long id) {
        return CotizacionResponse.de(buscarAccesible(id));
    }

    /**
     * Confirmación por el despachador (RF-08, CU-03): la cotización queda
     * CONFIRMADA y se crea el servicio en estado CONFIRMADO, todo en una transacción.
     */
    @Transactional
    public ServicioResponse confirmar(Long id, ConfirmarCotizacionRequest req) {
        Cotizacion cotizacion = buscar(id);
        if (!req.fechaCarga().isAfter(LocalDateTime.now(clock))) {
            throw new SolicitudInvalidaException("La fecha de carga debe ser posterior a la fecha y hora actuales");
        }
        if (!cotizacion.getCliente().isActivo()) {
            throw new ReglaNegocioException("El cliente " + cotizacion.getCliente().getRazonSocial() + " está desactivado");
        }
        cotizacion.confirmar();
        return servicioService.respuesta(servicioService.crearDesdeCotizacion(cotizacion, req.fechaCarga()));
    }

    /** El cliente (las suyas) o el despachador pueden cancelar una cotización pendiente. */
    @Transactional
    public CotizacionResponse cancelar(Long id) {
        Cotizacion cotizacion = buscarAccesible(id);
        cotizacion.cancelar();
        return CotizacionResponse.de(cotizacion);
    }

    /** El despachador indica el cliente; para un usuario CLIENTE siempre es el de su cuenta. */
    private Long resolverClienteId(Long clienteIdSolicitado) {
        UsuarioActual actual = usuarioActualService.obtener();
        if (actual.es(Rol.CLIENTE)) {
            if (clienteIdSolicitado != null && !clienteIdSolicitado.equals(actual.clienteId())) {
                throw new AccessDeniedException("Un cliente solo puede cotizar a su nombre");
            }
            return actual.clienteId();
        }
        if (clienteIdSolicitado == null) {
            throw new SolicitudInvalidaException("clienteId es obligatorio cuando cotiza el despachador");
        }
        return clienteIdSolicitado;
    }

    private Cotizacion buscarAccesible(Long id) {
        Cotizacion cotizacion = buscar(id);
        UsuarioActual actual = usuarioActualService.obtener();
        if (actual.es(Rol.CLIENTE) && !cotizacion.getCliente().getId().equals(actual.clienteId())) {
            throw new AccessDeniedException("La cotización no pertenece al cliente");
        }
        return cotizacion;
    }

    private Cotizacion buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cotización", id));
    }
}
