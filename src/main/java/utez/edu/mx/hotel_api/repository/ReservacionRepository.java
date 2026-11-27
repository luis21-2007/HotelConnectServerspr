package utez.edu.mx.hotel_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import utez.edu.mx.hotel_api.model.Reservacion;
import java.util.Optional;

public interface ReservacionRepository extends JpaRepository<Reservacion, Integer> {
    Optional<Reservacion> findByFolioConfirmacion(String folioConfirmacion);
    Optional<Reservacion> findFirstByIdHabitacionAndEstadoReserva(Integer idHabitacion, String estadoReserva);
}