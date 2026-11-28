package cl.ipss.misionia.repository;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import cl.ipss.misionia.entity.Rol;
import cl.ipss.misionia.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByRol(Rol rol);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Usuario> findOneByCorreo(String correo);
}
