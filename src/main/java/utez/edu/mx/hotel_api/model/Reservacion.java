package utez.edu.mx.hotel_api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reservaciones")
@Data
@NoArgsConstructor
public class Reservacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idReservacion;

    private String folioConfirmacion;
    private Integer idCliente;
    private Integer idHabitacion;
    private String fechaCheckIn;
    private String fechaCheckOut;
    private String estadoReserva = "CONFIRMADA";
    private Double total;
}