package mx.desarrollo.autenticacion.facade;

import mx.desarrollo.autenticacion.delegate.DelegateCita;
import mx.desarrollo.entity.Cita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class FacadeCita {

    private final DelegateCita delegateCita;

    public FacadeCita() {
        this.delegateCita = new DelegateCita();
    }

    public void guardar(Cita cita) {
        delegateCita.guardar(cita);
    }

    public Cita buscarPorId(Integer id) {
        return delegateCita.buscarPorId(id);
    }

    public List<Cita> obtenerTodas() {
        return delegateCita.obtenerTodas();
    }

    public List<Cita> obtenerPorUsuario(Integer usuarioId) {
        return delegateCita.obtenerPorUsuario(usuarioId);
    }

    public List<Cita> obtenerPorAdministrador(Integer administradorId) {
        return delegateCita.obtenerPorAdministrador(administradorId);
    }

    public boolean hayConflicto(LocalDate fecha, LocalTime hora) {
        return delegateCita.hayConflicto(fecha, hora);
    }

    public boolean hayConflicto(LocalDate fecha, LocalTime hora, Integer citaExcluir) {
        return delegateCita.hayConflicto(fecha, hora, citaExcluir);
    }

    public Cita actualizar(Cita cita) {
        return delegateCita.actualizar(cita);
    }

    public Cita registrarSolicitud(Integer usuarioId, Integer autoSistemaId, Integer autoAdminId,
                                   LocalDate fecha, LocalTime hora, String comentario) {
        Cita cita = delegateCita.registrarSolicitud(usuarioId, autoSistemaId, autoAdminId, fecha, hora, comentario);
        if (cita == null || cita.getId() == null) {
            throw new IllegalStateException("No se pudo registrar la cita.");
        }
        Cita citaCompleta = delegateCita.buscarPorId(cita.getId());
        if (citaCompleta == null) {
            throw new IllegalStateException("No se pudo recuperar la cita registrada.");
        }
        return citaCompleta;
    }

    public Cita asignarCita(Integer usuarioId, Integer autoSistemaId, Integer administradorId,
                            LocalDate fecha, LocalTime hora, String comentario) {
        Cita cita = delegateCita.asignarCita(usuarioId, autoSistemaId, administradorId, fecha, hora, comentario);
        if (cita == null || cita.getId() == null) {
            throw new IllegalStateException("No se pudo registrar la cita.");
        }
        Cita citaCompleta = delegateCita.buscarPorId(cita.getId());
        if (citaCompleta == null) {
            throw new IllegalStateException("No se pudo recuperar la cita registrada.");
        }
        return citaCompleta;
    }

    public void cambiarEstado(Integer id, String estado, String comentario) {
        delegateCita.cambiarEstado(id, estado, comentario);
    }

    public void cambiarEstadoCliente(Integer citaId, Integer usuarioId, String nuevoEstado,
                                     String comentario) {
        delegateCita.cambiarEstadoCliente(citaId, usuarioId, nuevoEstado, comentario);
    }

    public void cambiarEstadoAdministrador(Integer citaId, Integer administradorId, String nuevoEstado,
                                           String comentario) {
        delegateCita.cambiarEstadoAdministrador(citaId, administradorId, nuevoEstado, comentario);
    }

    public void reprogramarAdministrador(Integer citaId, Integer administradorId, LocalDate fecha,
                                         LocalTime hora, String comentario) {
        delegateCita.reprogramarAdministrador(citaId, administradorId, fecha, hora, comentario);
    }

    public void eliminarCitaAdministrador(Integer citaId, Integer administradorId) {
        delegateCita.eliminarCitaAdministrador(citaId, administradorId);
    }
}
