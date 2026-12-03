package ui;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import mx.desarrollo.autenticacion.integration.ServiceFacadeLocator;
import mx.desarrollo.entity.Administrador;
import mx.desarrollo.entity.Auto;
import mx.desarrollo.entity.Cita;
import mx.desarrollo.entity.Usuario;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Named("adminCitasBean")
@ViewScoped
public class AdminCitasBean implements Serializable {

    @Inject
    private LoginBeanUI loginUI;

    private List<Usuario> clientes = new ArrayList<>();
    private List<Auto> autos = new ArrayList<>();
    private List<Cita> solicitudes = new ArrayList<>();
    private List<Cita> agenda = new ArrayList<>();
    private Integer clienteId;
    private Integer autoId;
    private Integer autoAdminId;
    private LocalDate fecha;
    private String hora;
    private String comentario;
    private Integer citaSeleccionada;
    private LocalDate nuevaFecha;
    private String nuevaHora;
    private String comentarioReprogramacion;

    @PostConstruct
    public void init() {
        fecha = LocalDate.now();
        cargarDatos();
    }

    public void cargarDatos() {
        Administrador administrador = loginUI.getAdministrador();
        if (administrador == null) {
            error("No hay una sesion de administrador activa.");
            return;
        }
        try {
            Integer administradorId = administrador.getId();
            autoAdminId = administradorId;
            clientes = ServiceFacadeLocator.getInstanceFacadeUsuario().obtenerTodos();
            autos = ServiceFacadeLocator.getInstanceFacadeAuto().obtenerDisponibles().stream()
                    .filter(a -> Objects.equals(a.getId().getAdministradorIdAdministrador(), administradorId))
                    .collect(Collectors.toList());
            agenda = ServiceFacadeLocator.getInstanceFacadeCita().obtenerPorAdministrador(administradorId);
            solicitudes = agenda.stream().filter(c -> "PENDIENTE".equalsIgnoreCase(c.getEstado()))
                    .collect(Collectors.toList());
        } catch (RuntimeException e) {
            error("No se pudo cargar la informacion: " + e.getMessage());
        }
    }

    public void registrarCita() {
        Administrador administrador = loginUI.getAdministrador();
        if (administrador == null) {
            error("No hay una sesion de administrador activa.");
            return;
        }
        if (clienteId == null || autoId == null) {
            error("Selecciona un cliente y un automovil.");
            return;
        }
        if (!fechaHoraValida(fecha, hora)) {
            error("Selecciona una fecha y un horario validos.");
            return;
        }
        try {
            Integer administradorId = administrador.getId();
            boolean autoValido = autos.stream().anyMatch(a ->
                    Objects.equals(a.getId().getIdAutoSistema(), autoId)
                            && Objects.equals(a.getId().getAdministradorIdAdministrador(), administradorId));
            if (!autoValido) {
                error("El automovil seleccionado no esta disponible.");
                return;
            }
            ServiceFacadeLocator.getInstanceFacadeCita().asignarCita(
                    clienteId, autoId, administradorId, fecha, LocalTime.parse(hora), comentario);
            info("La cita fue asignada y espera la respuesta del cliente.");
            limpiarFormulario();
            cargarDatos();
        } catch (RuntimeException e) {
            error("No se pudo asignar la cita: " + e.getMessage());
        }
    }

    public void confirmar(Integer citaId) {
        cambiarEstado(citaId, "CONFIRMADA");
    }

    public void cancelar(Integer citaId) {
        cambiarEstado(citaId, "CANCELADA");
    }

    private void cambiarEstado(Integer citaId, String estado) {
        Administrador administrador = loginUI.getAdministrador();
        if (administrador == null) {
            error("No hay una sesion de administrador activa.");
            return;
        }
        try {
            ServiceFacadeLocator.getInstanceFacadeCita().cambiarEstadoAdministrador(
                    citaId, administrador.getId(), estado, null);
            info("La cita se actualizo correctamente.");
            cargarDatos();
        } catch (RuntimeException e) {
            error(e.getMessage());
        }
    }

    public void prepararReprogramacion(Integer citaId) {
        citaSeleccionada = null;
        try {
            Cita cita = buscarCitaPropia(citaId);
            if (cita == null) {
                error("No se encontro la cita.");
                return;
            }
            citaSeleccionada = cita.getId();
            nuevaFecha = cita.getFecha();
            nuevaHora = cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm"));
            comentarioReprogramacion = null;
        } catch (RuntimeException e) {
            error(e.getMessage());
        }
    }

    public void guardarReprogramacion() {
        Administrador administrador = loginUI.getAdministrador();
        if (administrador == null || citaSeleccionada == null) {
            error("No hay una cita seleccionada o una sesion activa.");
            return;
        }
        if (!fechaHoraValida(nuevaFecha, nuevaHora)) {
            error("Selecciona una fecha y un horario validos.");
            return;
        }
        try {
            ServiceFacadeLocator.getInstanceFacadeCita().reprogramarAdministrador(
                    citaSeleccionada, administrador.getId(), nuevaFecha,
                    LocalTime.parse(nuevaHora), comentarioReprogramacion);
            info("La cita fue reprogramada y espera la respuesta del cliente.");
            citaSeleccionada = null;
            nuevaFecha = null;
            nuevaHora = null;
            comentarioReprogramacion = null;
            cargarDatos();
        } catch (RuntimeException e) {
            error("No se pudo reprogramar la cita: " + e.getMessage());
        }
    }

    public void eliminarCancelada(Integer citaId) {
        Administrador administrador = loginUI.getAdministrador();
        if (administrador == null) {
            error("No hay una sesion de administrador activa.");
            return;
        }
        try {
            ServiceFacadeLocator.getInstanceFacadeCita()
                    .eliminarCitaAdministrador(citaId, administrador.getId());
            info("La cita cancelada fue eliminada correctamente.");
            cargarDatos();
        } catch (RuntimeException e) {
            error(e.getMessage());
        }
    }

    private Cita buscarCitaPropia(Integer citaId) {
        Administrador administrador = loginUI.getAdministrador();
        if (administrador == null || citaId == null) {
            return null;
        }
        Cita cita = ServiceFacadeLocator.getInstanceFacadeCita().buscarPorId(citaId);
        if (cita == null || cita.getAdministradorIdAdministrador() == null
                || !Objects.equals(cita.getAdministradorIdAdministrador().getId(), administrador.getId())) {
            return null;
        }
        return cita;
    }

    private boolean fechaHoraValida(LocalDate fechaCita, String horaCita) {
        return fechaCita != null
                && !fechaCita.isBefore(LocalDate.now())
                && horaCita != null
                && horaCita.matches("([01][0-9]|2[0-3]):[0-5][0-9]");
    }

    public void limpiarFormulario() {
        clienteId = null;
        autoId = null;
        fecha = LocalDate.now();
        hora = null;
        comentario = null;
        if (loginUI.getAdministrador() != null) {
            autoAdminId = loginUI.getAdministrador().getId();
        }
    }

    private void info(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, mensaje, null));
    }

    private void error(String mensaje) {
        FacesContext.getCurrentInstance().validationFailed();
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, mensaje, null));
    }

    public List<Usuario> getClientes() { return clientes; }
    public List<Auto> getAutos() { return autos; }
    public List<Cita> getSolicitudes() { return solicitudes; }
    public List<Cita> getAgenda() { return agenda; }
    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }
    public Integer getAutoId() { return autoId; }
    public void setAutoId(Integer autoId) { this.autoId = autoId; }
    public Integer getAutoAdminId() { return autoAdminId; }
    public void setAutoAdminId(Integer autoAdminId) { this.autoAdminId = autoAdminId; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public Integer getCitaSeleccionada() { return citaSeleccionada; }
    public LocalDate getNuevaFecha() { return nuevaFecha; }
    public void setNuevaFecha(LocalDate nuevaFecha) { this.nuevaFecha = nuevaFecha; }
    public String getNuevaHora() { return nuevaHora; }
    public void setNuevaHora(String nuevaHora) { this.nuevaHora = nuevaHora; }
    public String getComentarioReprogramacion() { return comentarioReprogramacion; }
    public void setComentarioReprogramacion(String comentarioReprogramacion) {
        this.comentarioReprogramacion = comentarioReprogramacion;
    }
    public LocalDate getHoy() { return LocalDate.now(); }
}
