package ui;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import mx.desarrollo.autenticacion.integration.ServiceFacadeLocator;
import mx.desarrollo.entity.Auto;
import mx.desarrollo.entity.Cita;
import mx.desarrollo.entity.Usuario;
import java.io.Serializable;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import mx.desarrollo.entity.AutoImagen;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;

@Named("clienteCitasBean")
@ViewScoped
public class ClienteCitasBean implements Serializable {

    // AGREGAR NUMERO DE WHATSAPP AQUI ( Comentario de Jaime :3 )
    private static final String NUMERO_WHATSAPP_DESTINO = "6462109348";

    @Inject
    private LoginBeanUI loginUI;

    private List<Auto> autos = new ArrayList<>();
    private List<Cita> misCitas = new ArrayList<>();
    private Integer autoId;
    private Integer autoAdminId;
    private LocalDate fecha;
    private String horario;
    private String telefono;
    private String contacto = "WhatsApp";
    private String comentarios;
    private String whatsappUrl;
    private boolean solicitudEnviada;
    private Map<String, String> imagenesAutos = new HashMap<>();

    @PostConstruct
    public void init() {
        try {
            if (getUsuario() == null) {
                error("Tu sesion no esta activa.");
                return;
            }
            autos = ServiceFacadeLocator.getInstanceFacadeAuto().obtenerDisponibles();
            cargarImagenesAutos();
            cargarCitas();
        } catch (RuntimeException e) {
            error("No se pudieron cargar los datos: " + e.getMessage());
        }
    }

    public void cargarCitas() {
        Usuario usuario = getUsuario();
        if (usuario == null) {
            misCitas = new ArrayList<>();
            return;
        }
        misCitas = ServiceFacadeLocator.getInstanceFacadeCita()
                .obtenerPorUsuario(usuario.getId());
    }

    public void seleccionar(Integer id, Integer administradorId) {
        autoId = id;
        autoAdminId = administradorId;
        whatsappUrl = null;
        solicitudEnviada = false;
    }

    public Auto getAutoSeleccionado() {
        for (Auto auto : autos) {
            if (Objects.equals(auto.getId().getIdAutoSistema(), autoId)
                    && Objects.equals(auto.getId().getAdministradorIdAdministrador(), autoAdminId)) {
                return auto;
            }
        }
        return null;
    }

    public void enviarSolicitud() {
        whatsappUrl = null;
        solicitudEnviada = false;
        Usuario usuario = getUsuario();
        if (usuario == null) {
            error("Tu sesion no esta activa.");
            return;
        }
        if (getAutoSeleccionado() == null) {
            error("Selecciona un automovil.");
            return;
        }
        if (fecha == null || fecha.isBefore(LocalDate.now())
                || horario == null || !horario.matches("([01][0-9]|2[0-3]):[0-5][0-9]")) {
            error("Selecciona una fecha y un horario validos.");
            return;
        }
        if (telefono == null || !telefono.matches("[0-9 +()\\-]{8,20}")
                || telefono.replaceAll("\\D", "").length() < 8) {
            error("Ingresa un telefono valido.");
            return;
        }
        if (!List.of("WhatsApp", "Llamada", "Correo").contains(contacto == null ? "" : contacto)) {
            error("Selecciona un medio de contacto.");
            return;
        }
        String comentario = "Telefono: " + telefono + " | Contacto: " + contacto;
        if (comentarios != null && !comentarios.isBlank()) {
            comentario += " | Comentarios: " + comentarios.trim();
        }
        if (comentario.length() > 500) {
            error("El comentario supera los 500 caracteres.");
            return;
        }
        try {
            Cita cita = ServiceFacadeLocator.getInstanceFacadeCita().registrarSolicitud(
                    usuario.getId(), autoId, autoAdminId, fecha, LocalTime.parse(horario), comentario);
            solicitudEnviada = true;
            whatsappUrl = construirWhatsapp(cita);
            info("La solicitud de cita fue registrada correctamente.");
            if ("WhatsApp".equalsIgnoreCase(contacto) && whatsappUrl == null) {
                mostrarMensaje(FacesMessage.SEVERITY_WARN,
                        "La cita se guardo, pero el numero de WhatsApp no esta configurado.");
            }
            cargarCitas();
        } catch (RuntimeException e) {
            error("No se pudo completar la operacion: " + e.getMessage());
        }
    }

    private String construirWhatsapp(Cita cita) {
        if (!"WhatsApp".equalsIgnoreCase(contacto)) {
            return null;
        }
        Usuario usuario = cita.getUsuarioIdUsuario();
        Auto auto = cita.getAuto();
        if (usuario == null || auto == null) {
            return null;
        }
        String numero = NUMERO_WHATSAPP_DESTINO.replaceAll("\\D", "");
        if (numero.length() == 10) {
            numero = "52" + numero;
        }
        if (numero.length() != 12 || !numero.startsWith("52")) {
            return null;
        }
        String nombreCliente = usuario.getNombre() + " " + usuario.getApellidoPaterno();
        if (usuario.getApellidoMaterno() != null) {
            nombreCliente += " " + usuario.getApellidoMaterno();
        }
        String nombreAuto = auto.getMarca() + " " + auto.getModelo() + " " + auto.getVersion();
        String mensaje = "Hola, soy " + nombreCliente
                + ". He registrado una solicitud de cita en Autos Lee."
                + " Mi folio es: " + cita.getId()
                + ". Automovil: " + nombreAuto
                + ". Fecha propuesta: " + cita.getFecha()
                + ". Hora propuesta: " + cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm"))
                + ". Mi telefono de contacto es: " + telefono + ".";
        String mensajeCodificado = URLEncoder.encode(mensaje, StandardCharsets.UTF_8)
                .replace("+", "%20");
        return "https://wa.me/" + numero + "?text=" + mensajeCodificado;
    }

    public void aceptar(Integer citaId) {
        cambiarEstadoCliente(citaId, "CONFIRMADA");
    }

    public void rechazar(Integer citaId) {
        cambiarEstadoCliente(citaId, "RECHAZADA");
    }

    public void cancelar(Integer citaId) {
        cambiarEstadoCliente(citaId, "CANCELADA");
    }

    private void cambiarEstadoCliente(Integer citaId, String estado) {
        Usuario usuario = getUsuario();
        if (usuario == null) {
            error("Tu sesion no esta activa.");
            return;
        }
        try {
            ServiceFacadeLocator.getInstanceFacadeCita()
                    .cambiarEstadoCliente(citaId, usuario.getId(), estado, null);
            info("La cita se actualizo correctamente.");
            cargarCitas();
        } catch (RuntimeException e) {
            error(e.getMessage());
        }
    }

    public void limpiar() {
        autoId = null;
        autoAdminId = null;
        fecha = null;
        horario = null;
        telefono = null;
        contacto = "WhatsApp";
        comentarios = null;
        whatsappUrl = null;
        solicitudEnviada = false;
    }

    private void cargarImagenesAutos() {

        imagenesAutos.clear();

        for (Auto auto : autos) {
            try {
                List<AutoImagen> imagenes = ServiceFacadeLocator
                        .getInstanceFacadeAuto()
                        .obtenerImagenes(auto.getVin());

                for (AutoImagen imagen : imagenes) {

                    byte[] contenido = imagen.getContenido();

                    if (contenido != null && contenido.length > 0) {

                        String tipo = URLConnection.guessContentTypeFromStream(
                                new ByteArrayInputStream(contenido));

                        if (tipo != null && tipo.startsWith("image/")) {

                            String base64 = Base64.getEncoder()
                                    .encodeToString(contenido);

                            imagenesAutos.put(auto.getVin(),
                                    "data:" + tipo + ";base64," + base64);

                            break;
                        }
                    }
                }

            } catch (IOException | RuntimeException e) {
                System.err.println("No se pudo cargar la imagen: "
                        + e.getMessage());
            }
        }
    }

    private void info(String mensaje) {
        mostrarMensaje(FacesMessage.SEVERITY_INFO, mensaje);
    }

    private void error(String mensaje) {
        FacesContext.getCurrentInstance().validationFailed();
        mostrarMensaje(FacesMessage.SEVERITY_ERROR, mensaje);
    }

    private void mostrarMensaje(FacesMessage.Severity severity, String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, mensaje, null));
    }

    public Map<String, String> getImagenesAutos() {
        return imagenesAutos;
    }

    public Usuario getUsuario() { return loginUI.getUsuario(); }
    public List<Auto> getAutos() { return autos; }
    public List<Cita> getMisCitas() { return misCitas; }
    public Integer getAutoId() { return autoId; }
    public Integer getAutoAdminId() { return autoAdminId; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalDate getHoy() { return LocalDate.now(); }
    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }
    public String getComentarios() { return comentarios; }
    public void setComentarios(String comentarios) { this.comentarios = comentarios; }
    public String getNumeroWhatsappDestino() { return NUMERO_WHATSAPP_DESTINO; }
    public String getWhatsappUrl() { return whatsappUrl; }
    public boolean isSolicitudEnviada() { return solicitudEnviada; }
}
