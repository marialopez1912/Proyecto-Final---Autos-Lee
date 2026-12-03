package mx.desarrollo.autenticacion.delegate;

import mx.desarrollo.persistence.dao.CitaDAO;
import mx.desarrollo.entity.Cita;
import mx.desarrollo.persistence.integration.ServiceLocator;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class DelegateCita {

    private final CitaDAO citaDAO;

    public DelegateCita() {
        this.citaDAO = ServiceLocator.getInstanceCitaDAO();
    }

    public void guardar(Cita cita) {
        citaDAO.guardar(cita);
    }

    public Cita buscarPorId(Integer id) {
        return citaDAO.buscarPorId(id);
    }

    public List<Cita> obtenerTodas() {
        return citaDAO.obtenerTodas();
    }

    public List<Cita> obtenerPorUsuario(Integer usuarioId) {
        return citaDAO.obtenerPorUsuario(usuarioId);
    }

    public List<Cita> obtenerPorAdministrador(Integer administradorId) {
        return citaDAO.obtenerPorAdministrador(administradorId);
    }

    public boolean hayConflicto(LocalDate fecha, LocalTime hora) {
        return citaDAO.hayConflicto(fecha, hora);
    }

    public boolean hayConflicto(LocalDate fecha, LocalTime hora, Integer citaExcluir) {
        return citaDAO.hayConflicto(fecha, hora, citaExcluir);
    }

    public Cita actualizar(Cita cita) {
        return citaDAO.actualizar(cita);
    }

    public Cita registrarSolicitud(Integer usuarioId, Integer autoSistemaId, Integer autoAdminId,
                                   LocalDate fecha, LocalTime hora, String comentario) {
        return citaDAO.registrarSolicitud(usuarioId, autoSistemaId, autoAdminId, fecha, hora, comentario);
    }

    public Cita asignarCita(Integer usuarioId, Integer autoSistemaId, Integer administradorId,
                            LocalDate fecha, LocalTime hora, String comentario) {
        return citaDAO.asignarCita(usuarioId, autoSistemaId, administradorId, fecha, hora, comentario);
    }

    public void cambiarEstado(Integer id, String estado, String comentario) {
        citaDAO.cambiarEstado(id, estado, comentario);
    }

    public void cambiarEstadoCliente(Integer citaId, Integer usuarioId, String nuevoEstado,
                                     String comentario) {
        citaDAO.cambiarEstadoCliente(citaId, usuarioId, nuevoEstado, comentario);
    }

    public void cambiarEstadoAdministrador(Integer citaId, Integer administradorId, String nuevoEstado,
                                           String comentario) {
        citaDAO.cambiarEstadoAdministrador(citaId, administradorId, nuevoEstado, comentario);
    }

    public void reprogramarAdministrador(Integer citaId, Integer administradorId, LocalDate fecha,
                                         LocalTime hora, String comentario) {
        citaDAO.reprogramarAdministrador(citaId, administradorId, fecha, hora, comentario);
    }

    public void eliminarCitaAdministrador(Integer citaId, Integer administradorId) {
        citaDAO.eliminarCitaAdministrador(citaId, administradorId);
    }
}
