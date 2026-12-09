package mx.edu.tecnm.fletes.unidad;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RemolqueRepository extends JpaRepository<Remolque, Long> {

    boolean existsByNumEconomico(String numEconomico);

    boolean existsByNumEconomicoAndIdNot(String numEconomico, Long id);

    Optional<Remolque> findByUnidadId(Long unidadId);
}
