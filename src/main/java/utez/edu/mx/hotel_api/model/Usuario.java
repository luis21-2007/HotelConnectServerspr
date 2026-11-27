package utez.edu.mx.hotel_api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idUsuario;

    private String nombreCompleto;
    private String correoElectronico;
    private String contrasena;
    private String rol;

    @Column(length = 1000)
    private String fotoPerfilUri;

    public Usuario(String nombreCompleto, String correoElectronico, String contrasena, String rol, String fotoPerfilUri) {
        this.nombreCompleto = nombreCompleto;
        this.correoElectronico = correoElectronico;
        this.contrasena = contrasena;
        this.rol = rol;
        this.fotoPerfilUri = fotoPerfilUri;
    }
}
