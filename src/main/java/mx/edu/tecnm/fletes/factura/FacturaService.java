package mx.edu.tecnm.fletes.factura;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.common.SolicitudInvalidaException;
import mx.edu.tecnm.fletes.servicio.ServicioFlete;
import mx.edu.tecnm.fletes.servicio.ServicioService;

@Service
@Transactional(readOnly = true)
public class FacturaService {

    private final FacturaRepository repository;
    private final ServicioService servicioService;
    private final Clock clock;

    public FacturaService(FacturaRepository repository, ServicioService servicioService, Clock clock) {
        this.repository = repository;
        this.servicioService = servicioService;
        this.clock = clock;
    }

    /**
     * RF-22 / CU-12: factura un servicio ENTREGADO y lo pasa a FACTURADO en la
     * misma transacción. El timbrado ante el SAT está fuera del alcance, por eso el
     * folio fiscal es un UUID generado por el sistema.
     */
    @Transactional
    public FacturaResponse facturar(FacturaRequest req) {
        ServicioFlete servicio = servicioService.buscarAccesible(req.servicioId());
        if (repository.existsByServicioId(servicio.getId())) {
            throw new ReglaNegocioException("El servicio " + servicio.getFolio() + " ya está facturado");
        }
        servicio.marcarFacturado();
        String folioFiscal = UUID.randomUUID().toString().toUpperCase(Locale.ROOT);
        return FacturaResponse.de(repository.save(new Factura(folioFiscal, servicio, LocalDateTime.now(clock))));
    }

    public Page<FacturaResponse> listar(EstadoFactura estado, Long clienteId, Pageable pageable) {
        return repository.buscar(estado, clienteId, pageable).map(FacturaResponse::de);
    }

    public FacturaResponse obtener(Long id) {
        return FacturaResponse.de(buscar(id));
    }

    /** RF-23: registra el pago por el total (transferencia o efectivo). */
    @Transactional
    public FacturaResponse registrarPago(Long id, PagoRequest req) {
        Factura factura = buscar(id);
        String referencia = req.referencia() == null || req.referencia().isBlank() ? null : req.referencia().trim();
        if (req.formaPago() == FormaPago.TRANSFERENCIA && referencia == null) {
            throw new SolicitudInvalidaException("Un pago por transferencia requiere la referencia bancaria");
        }
        LocalDateTime ahora = LocalDateTime.now(clock);
        LocalDateTime fechaPago = req.fechaPago() == null ? ahora : req.fechaPago();
        if (fechaPago.isAfter(ahora)) {
            throw new SolicitudInvalidaException("La fecha de pago no puede ser futura");
        }
        if (fechaPago.isBefore(factura.getFecha())) {
            throw new SolicitudInvalidaException("La fecha de pago no puede ser anterior a la factura");
        }
        factura.registrarPago(req.formaPago(), fechaPago, referencia);
        return FacturaResponse.de(factura);
    }

    private Factura buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Factura", id));
    }
}
