package mx.edu.tecnm.fletes.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @InjectMocks
    private ClienteService service;

    private final ClienteRequest request = new ClienteRequest("Comercializadora del Sur", " cds850101ab1 ",
            "Pedro Ruiz", "3411234567", "ventas@cds.mx", TipoCliente.EMPRESA);

    @Test
    void crearNormalizaElRfcAMayusculas() {
        when(repository.existsByRfc("CDS850101AB1")).thenReturn(false);
        when(repository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        ClienteResponse respuesta = service.crear(request);

        assertThat(respuesta.rfc()).isEqualTo("CDS850101AB1");
        assertThat(respuesta.activo()).isTrue();
    }

    @Test
    void crearConRfcDuplicadoLanzaReglaNegocio() {
        when(repository.existsByRfc("CDS850101AB1")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(request))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("CDS850101AB1");
        verify(repository, never()).save(any());
    }

    @Test
    void actualizarConRfcDeOtroClienteLanzaReglaNegocio() {
        Cliente existente = new Cliente("X", "XXX850101AB1", null, null, null, TipoCliente.EMPRESA);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByRfcAndIdNot("CDS850101AB1", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.actualizar(1L, request)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void obtenerInexistenteLanzaNoEncontrado() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(7L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Cliente con id 7 no encontrado");
    }

    @Test
    void desactivarMarcaElClienteComoInactivo() {
        Cliente cliente = new Cliente("X", "XXX850101AB1", null, null, null, TipoCliente.PARTICULAR);
        when(repository.findById(3L)).thenReturn(Optional.of(cliente));

        service.desactivar(3L);

        assertThat(cliente.isActivo()).isFalse();
    }
}
