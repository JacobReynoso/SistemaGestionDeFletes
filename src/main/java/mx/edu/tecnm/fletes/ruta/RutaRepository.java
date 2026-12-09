package mx.edu.tecnm.fletes.ruta;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RutaRepository extends JpaRepository<Ruta, Long> {

    Page<Ruta> findByActivo(boolean activo, Pageable pageable);

    Optional<Ruta> findByOrigenIgnoreCaseAndDestinoIgnoreCase(String origen, String destino);
}
