package utez.edu.mx.hotel_api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "habitaciones")
@Data
@NoArgsConstructor
public class Habitacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idHabitacion;

    private String numero;
    private String tipo;
    private Double precioNoche;
    private Integer capacidad;
    private String estado;
    @Column(length = 2000)
    private String fotoUri;

    public Habitacion(String numero, String tipo, Double precioNoche, Integer capacidad, String estado) {
        this.numero = numero;
        this.tipo = tipo;
        this.precioNoche = precioNoche;
        this.capacidad = capacidad;
        this.estado = estado;
    }
}
