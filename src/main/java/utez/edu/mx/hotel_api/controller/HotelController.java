package utez.edu.mx.hotel_api.controller;

import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.hotel_api.model.Habitacion;
import utez.edu.mx.hotel_api.model.Reservacion;
import utez.edu.mx.hotel_api.model.Usuario;
import utez.edu.mx.hotel_api.repository.HabitacionRepository;
import utez.edu.mx.hotel_api.repository.ReservacionRepository;
import utez.edu.mx.hotel_api.repository.UsuarioRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class HotelController {

    private final UsuarioRepository usuarioRepo;
    private final HabitacionRepository habitacionRepo;
    private final ReservacionRepository reservacionRepo;

    public HotelController(UsuarioRepository usuarioRepo,
                           HabitacionRepository habitacionRepo,
                           ReservacionRepository reservacionRepo) {
        this.usuarioRepo = usuarioRepo;
        this.habitacionRepo = habitacionRepo;
        this.reservacionRepo = reservacionRepo;
    }


    @GetMapping("/habitaciones")
    public List<Habitacion> obtenerHabitaciones() {
        return habitacionRepo.findAll();
    }


    @PostMapping("/habitaciones")
    public ResponseEntity<Habitacion> crearHabitacion(@RequestBody Habitacion habitacion) {
        habitacion.setIdHabitacion(null);
        if (habitacion.getEstado() == null || habitacion.getEstado().isBlank()) {
            habitacion.setEstado("DISPONIBLE");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(habitacionRepo.save(habitacion));
    }


    @PostMapping("/usuarios/registro")
    public ResponseEntity<Usuario> registrarUsuario(@RequestBody Usuario usuario) {
        usuario.setIdUsuario(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioRepo.save(usuario));
    }


    @PostMapping("/usuarios/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        String correo = credenciales.containsKey("correoElectronico")
                ? credenciales.get("correoElectronico")
                : credenciales.get("correo");
        String pass = credenciales.get("contrasena");

        if (correo == null || pass == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("mensaje", "Faltan credenciales"));
        }

        return usuarioRepo.findByCorreoElectronicoAndContrasena(correo.trim(), pass)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("mensaje", "Credenciales incorrectas")));
    }


    @PostMapping("/reservaciones")
    public ResponseEntity<Reservacion> crearReservacion(@RequestBody Reservacion reservacion) {
        reservacion.setIdReservacion(null);
        reservacion.setEstadoReserva("CONFIRMADA");
        Reservacion guardada = reservacionRepo.save(reservacion);

        habitacionRepo.findById(reservacion.getIdHabitacion()).ifPresent(hab -> {
            hab.setEstado("OCUPADA");
            habitacionRepo.save(hab);
        });

        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }


    @PutMapping("/reservaciones/{folio}/cancelar")
    public ResponseEntity<?> cancelarReservacion(@PathVariable String folio) {
        return reservacionRepo.findByFolioConfirmacion(folio)
                .<ResponseEntity<?>>map(res -> {
                    res.setEstadoReserva("CANCELADA");
                    reservacionRepo.save(res);
                    habitacionRepo.findById(res.getIdHabitacion()).ifPresent(hab -> {
                        hab.setEstado("DISPONIBLE");
                        habitacionRepo.save(hab);
                    });
                    return ResponseEntity.ok(res);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    @PutMapping("/habitaciones/{id}/checkout")
    public ResponseEntity<?> realizarCheckOut(@PathVariable Integer id) {
        return habitacionRepo.findById(id)
                .<ResponseEntity<?>>map(hab -> {
                    hab.setEstado("DISPONIBLE");
                    habitacionRepo.save(hab);
                    reservacionRepo.findFirstByIdHabitacionAndEstadoReserva(id, "CONFIRMADA")
                            .ifPresent(res -> {
                                res.setEstadoReserva("FINALIZADA");
                                reservacionRepo.save(res);
                            });
                    return ResponseEntity.ok(hab);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    @GetMapping("/estado")
    public Map<String, Object> estadoServidor() {
        return Map.of(
                "servidor", "Spring Boot 4 - Hotel Connect API",
                "habitaciones", habitacionRepo.findAll(),
                "reservaciones", reservacionRepo.findAll(),
                "usuarios", usuarioRepo.findAll()
        );
    }
    @DeleteMapping("/habitaciones/{id}")
    public ResponseEntity<?> eliminarHabitacion(@PathVariable Integer id) {
        if (habitacionRepo.existsById(id)) {
            habitacionRepo.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    @PutMapping("/usuarios/{id}")
    public ResponseEntity<Usuario> actualizarUsuario(@PathVariable Integer id, @RequestBody Usuario datos) {
        return usuarioRepo.findById(id).map(u -> {
            u.setNombreCompleto(datos.getNombreCompleto());
            u.setCorreoElectronico(datos.getCorreoElectronico());
            if (datos.getContrasena() != null && !datos.getContrasena().isBlank()) {
                u.setContrasena(datos.getContrasena());
            }
            u.setFotoPerfilUri(datos.getFotoPerfilUri());
            return ResponseEntity.ok(usuarioRepo.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }
}