package cl.ipss.misionia.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import cl.ipss.misionia.entity.PracticaFortalecimiento;

public interface PracticaFortalecimientoRepository extends JpaRepository<PracticaFortalecimiento, UUID> {
    Optional<PracticaFortalecimiento> findByIdAndPropietarioCorreo(UUID id, String correo);

    Optional<PracticaFortalecimiento> findFirstByDiagnosticoIdAndPropietarioCorreoOrderByRondaDesc(
            UUID diagnosticoId, String correo);

    List<PracticaFortalecimiento> findAllByDiagnosticoIdAndPropietarioCorreoOrderByRondaAsc(UUID diagnosticoId, String correo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PracticaFortalecimiento> findOneByIdAndPropietarioCorreo(UUID id, String correo);
}
