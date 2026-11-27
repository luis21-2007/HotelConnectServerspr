package utez.edu.mx.hotel_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import utez.edu.mx.hotel_api.model.Usuario;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByCorreoElectronicoAndContrasena(String correoElectronico, String contrasena);
}