package mx.edu.tecnm.fletes.cliente;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Page<Cliente> findByActivo(boolean activo, Pageable pageable);

    boolean existsByRfc(String rfc);

    boolean existsByRfcAndIdNot(String rfc, Long id);
}
