package utez.edu.mx.hotel_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import utez.edu.mx.hotel_api.model.Habitacion;

public interface HabitacionRepository extends JpaRepository<Habitacion, Integer> {
}
