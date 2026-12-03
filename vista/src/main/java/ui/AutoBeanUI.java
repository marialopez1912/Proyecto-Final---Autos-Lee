
package ui;

import helper.AutoHelper;
import helper.LoginHelper;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import mx.desarrollo.entity.*;

import org.primefaces.PrimeFaces;
import org.primefaces.event.FlowEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

import java.io.ByteArrayInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Named("AutoBeanUI")
@SessionScoped
public class AutoBeanUI implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private LoginBeanUI loginUI;

    private LoginHelper loginHelper;

    private Auto auto;
    private List<Auto> listaAutos;
    private String vinBusqueda;
    private Auto autoSeleccionado;
    private String vinRegistrado;
    private boolean autoGuardado;

    private BigDecimal ganancia = BigDecimal.ZERO;
    private BigDecimal precioVenta = BigDecimal.ZERO;

    private List<Auto> autosFiltrados;
    private Auto autoEditado;

    private List<AutoImagen> imagenesAuto = new ArrayList<>();

    public AutoBeanUI() {
        loginHelper = new LoginHelper();
    }

    @PostConstruct
    public void init() {
        auto = new Auto();
        auto.setId(new AutoId());

        autoEditado = new Auto();

        listaAutos = new ArrayList<>();
        autosFiltrados = null;
        imagenesAuto = new ArrayList<>();

        // Cargar los vehículos disponibles para el catálogo.
        consultarAutosDisponibles();
    }

    private void mostrarMensaje(
            FacesMessage.Severity severidad,
            String titulo,
            String detalle) {

        FacesContext context = FacesContext.getCurrentInstance();

        if (context != null) {
            context.addMessage(
                    null,
                    new FacesMessage(severidad, titulo, detalle)
            );
        }
    }


    public String onFlowProcess(FlowEvent event) {
        if ("confirmacion".equals(event.getNewStep())) {
            calcular();
        }

        return event.getNewStep();
    }

    private void calcular() {

        if (auto == null || auto.getPrecioCompra() == null) {
            ganancia = BigDecimal.ZERO;
            precioVenta = BigDecimal.ZERO;
            return;
        }

        BigDecimal porcentaje = auto.getPorcentajeGanancia() == null
                ? BigDecimal.ZERO
                : auto.getPorcentajeGanancia();

        ganancia = auto.getPrecioCompra()
                .multiply(porcentaje)
                .divide(
                        BigDecimal.valueOf(100),
                        2,
                        RoundingMode.HALF_UP
                );

        precioVenta = auto.getPrecioCompra().add(ganancia);

        auto.setPrecioVenta(precioVenta);
    }

    public BigDecimal getGananciaCalculada() {
        return ganancia;
    }

    public BigDecimal getPrecioVentaCalculado() {
        return precioVenta;
    }

    public void guardar() {

        try {

            Administrador administrador = loginUI.getAdministrador();

            if (administrador == null) {
                mostrarMensaje(
                        FacesMessage.SEVERITY_ERROR,
                        "Error",
                        "No se encontró el administrador que inició sesión"
                );
                return;
            }

            Integer administradorId = administrador.getId();

            if (auto.getId() == null) {
                auto.setId(new AutoId());
            }

            calcular();

            AutoHelper.saveAuto(auto, administradorId);

            vinRegistrado = auto.getVin();
            autoGuardado = true;

            mostrarMensaje(
                    FacesMessage.SEVERITY_INFO,
                    "Auto registrado",
                    "Se guardó correctamente"
            );

            auto = new Auto();
            auto.setId(new AutoId());

            ganancia = BigDecimal.ZERO;
            precioVenta = BigDecimal.ZERO;

            consultarAutosDisponibles();

        } catch (IllegalStateException e) {

            e.printStackTrace();

            mostrarMensaje(
                    FacesMessage.SEVERITY_ERROR,
                    "Error",
                    e.getMessage()
            );

            if (auto == null) {
                auto = new Auto();
            }

            auto.setId(new AutoId());

            ganancia = BigDecimal.ZERO;
            precioVenta = BigDecimal.ZERO;

        } catch (Exception e) {

            e.printStackTrace();

            mostrarMensaje(
                    FacesMessage.SEVERITY_ERROR,
                    "Error",
                    "No se pudo registrar el automóvil"
            );
        }
    }

    public void nuevoRegistro() {
        autoGuardado = false;
        vinRegistrado = null;
    }

    public void consultarAutos() {

        autosFiltrados = null;
        listaAutos = new ArrayList<>();

        try {

            List<Auto> resultado = AutoHelper.obtenerTodos();

            if (resultado != null) {
                listaAutos = resultado;
            }

            if (listaAutos.isEmpty()) {
                mostrarMensaje(
                        FacesMessage.SEVERITY_INFO,
                        "Consulta",
                        "No hay autos registrados"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            mostrarMensaje(
                    FacesMessage.SEVERITY_ERROR,
                    "Error",
                    "No se pudieron consultar los autos"
            );
        }
    }

    public void consultarAutosDisponibles() {

        autosFiltrados = null;
        autoSeleccionado = null;
        imagenesAuto = new ArrayList<>();
        listaAutos = new ArrayList<>();

        try {

            List<Auto> resultado = AutoHelper.obtenerDisponibles();

            if (resultado != null) {
                listaAutos = resultado;
            }

            if (listaAutos.isEmpty()) {
                mostrarMensaje(
                        FacesMessage.SEVERITY_INFO,
                        "Consulta",
                        "No hay autos registrados a la venta"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            mostrarMensaje(
                    FacesMessage.SEVERITY_ERROR,
                    "Error",
                    "No se pudieron consultar los autos disponibles"
            );
        }
    }


    public void cargarDetalleAuto() {

        FacesContext context = FacesContext.getCurrentInstance();

        if (context == null) {
            return;
        }

        String vin = context.getExternalContext()
                .getRequestParameterMap()
                .get("vin");

        if (vin == null || vin.trim().isEmpty()) {

            autoSeleccionado = null;
            imagenesAuto = new ArrayList<>();

            mostrarMensaje(
                    FacesMessage.SEVERITY_WARN,
                    "Aviso",
                    "No se recibió el VIN del automóvil"
            );

            return;
        }

        try {

            Auto encontrado = AutoHelper.lookForVIN(vin.trim());

            if (encontrado == null) {

                autoSeleccionado = null;
                imagenesAuto = new ArrayList<>();

                mostrarMensaje(
                        FacesMessage.SEVERITY_WARN,
                        "Aviso",
                        "No se encontró el automóvil solicitado"
                );

                return;
            }

            autoSeleccionado = encontrado;

            cargarImagenes();

        } catch (Exception e) {

            e.printStackTrace();

            autoSeleccionado = null;
            imagenesAuto = new ArrayList<>();

            mostrarMensaje(
                    FacesMessage.SEVERITY_ERROR,
                    "Error",
                    "No se pudieron cargar los detalles del automóvil"
            );
        }
    }


    public void cargarImagenes() {

        imagenesAuto = new ArrayList<>();

        if (autoSeleccionado == null
                || autoSeleccionado.getVin() == null) {
            return;
        }

        try {

            List<AutoImagen> resultado =
                    AutoHelper.obtenerImagenes(autoSeleccionado.getVin());

            if (resultado != null) {
                imagenesAuto = resultado;
            }

        } catch (Exception e) {

            e.printStackTrace();

            mostrarMensaje(
                    FacesMessage.SEVERITY_ERROR,
                    "Error",
                    "No se pudieron cargar las imágenes"
            );
        }
    }

    public List<AutoImagen> getImagenesAuto() {
        return imagenesAuto;
    }

    private AutoImagen obtenerPrimeraImagenConContenido() {

        if (imagenesAuto == null) {
            return null;
        }

        for (AutoImagen imagen : imagenesAuto) {

            if (imagen != null
                    && imagen.getContenido() != null
                    && imagen.getContenido().length > 0) {

                return imagen;
            }
        }

        return null;
    }

    public boolean isTieneImagen() {
        return obtenerPrimeraImagenConContenido() != null;
    }

    public StreamedContent getImagenAuto() {

        AutoImagen imagen = obtenerPrimeraImagenConContenido();

        if (imagen == null || imagen.getId() == null
                || imagen.getId().getArchivo() == null) {
            return null;
        }

        byte[] bytes = imagen.getContenido();

        String archivo = imagen.getId()
                .getArchivo()
                .toLowerCase();

        String tipo = "image/jpeg";

        if (archivo.endsWith(".png")) {
            tipo = "image/png";
        } else if (archivo.endsWith(".gif")) {
            tipo = "image/gif";
        } else if (archivo.endsWith(".webp")) {
            tipo = "image/webp";
        }

        return DefaultStreamedContent.builder()
                .name(imagen.getId().getArchivo())
                .contentType(tipo)
                .stream(() -> new ByteArrayInputStream(bytes))
                .build();
    }


    public void buscar() {

        autosFiltrados = null;

        try {

            if (vinBusqueda == null
                    || vinBusqueda.trim().isEmpty()) {

                consultarAutos();

            } else {

                Auto encontrado =
                        AutoHelper.lookForVIN(vinBusqueda.trim());

                listaAutos = new ArrayList<>();

                if (encontrado == null) {

                    mostrarMensaje(
                            FacesMessage.SEVERITY_WARN,
                            "Aviso",
                            "No se encontró el automóvil"
                    );

                } else {

                    listaAutos.add(encontrado);
                }
            }

            autoSeleccionado = null;
            imagenesAuto = new ArrayList<>();

        } catch (Exception e) {

            e.printStackTrace();

            mostrarMensaje(
                    FacesMessage.SEVERITY_ERROR,
                    "Error",
                    "No se pudo realizar la búsqueda"
            );
        }
    }


    public void darDeBajaAuto() {

        try {

            if (autoSeleccionado == null) {

                mostrarMensaje(
                        FacesMessage.SEVERITY_WARN,
                        "Aviso",
                        "Seleccione un auto primero"
                );

            } else if (autoSeleccionado.getEstado()
                    == EstadoAuto.BAJA) {

                mostrarMensaje(
                        FacesMessage.SEVERITY_INFO,
                        "Aviso",
                        "El auto ya está dado de baja"
                );

            } else {

                AutoHelper.deactivateAuto(
                        autoSeleccionado.getVin()
                );

                mostrarMensaje(
                        FacesMessage.SEVERITY_INFO,
                        "Éxito",
                        "Auto dado de baja"
                );

                buscar();
            }

        } catch (Exception e) {

            e.printStackTrace();

            mostrarMensaje(
                    FacesMessage.SEVERITY_ERROR,
                    "Error",
                    "Error al realizar la operación"
            );
        }
    }


    public void registrarVenta() {

        try {

            if (autoSeleccionado == null) {

                mostrarMensaje(
                        FacesMessage.SEVERITY_WARN,
                        "Aviso",
                        "Seleccione un auto primero"
                );

            } else if (autoSeleccionado.getEstado()
                    == EstadoAuto.BAJA) {

                mostrarMensaje(
                        FacesMessage.SEVERITY_INFO,
                        "Aviso",
                        "El auto ya ha sido vendido o dado de baja"
                );

            } else {

                AutoHelper.registrarVenta(
                        autoSeleccionado.getVin()
                );

                mostrarMensaje(
                        FacesMessage.SEVERITY_INFO,
                        "Éxito",
                        "Venta registrada"
                );

                buscar();
            }

        } catch (Exception e) {

            e.printStackTrace();

            mostrarMensaje(
                    FacesMessage.SEVERITY_ERROR,
                    "Error",
                    "Error al realizar la operación"
            );
        }
    }


    public void prepararEdicion() {

        if (autoSeleccionado == null) {

            mostrarMensaje(
                    FacesMessage.SEVERITY_WARN,
                    "Aviso",
                    "Seleccione un auto"
            );

            return;
        }

        autoEditado = copiar(autoSeleccionado);

        PrimeFaces.current().executeScript(
                "PF('dlgEditar').show()"
        );
    }

    private Auto copiar(Auto origen) {

        Auto copia = new Auto();

        copia.setVin(origen.getVin());
        copia.setMarca(origen.getMarca());
        copia.setModelo(origen.getModelo());
        copia.setVersion(origen.getVersion());
        copia.setAnio(origen.getAnio());
        copia.setPlaca(origen.getPlaca());
        copia.setCarroceria(origen.getCarroceria());
        copia.setTipoMotor(origen.getTipoMotor());
        copia.setTipoCombustible(origen.getTipoCombustible());
        copia.setCilindros(origen.getCilindros());
        copia.setPotenciaMaxima(origen.getPotenciaMaxima());
        copia.setTransmision(origen.getTransmision());
        copia.setFrenos(origen.getFrenos());
        copia.setSuspension(origen.getSuspension());

        return copia;
    }

    public void guardarEdicion() {

        try {

            AutoHelper.editarAuto(autoEditado);

            mostrarMensaje(
                    FacesMessage.SEVERITY_INFO,
                    "Éxito",
                    "Auto actualizado"
            );

            PrimeFaces.current().executeScript(
                    "PF('dlgEditar').hide()"
            );

            buscar();

        } catch (IllegalStateException e) {

            mostrarMensaje(
                    FacesMessage.SEVERITY_WARN,
                    "Aviso",
                    e.getMessage()
            );

        } catch (Exception e) {

            e.printStackTrace();

            mostrarMensaje(
                    FacesMessage.SEVERITY_ERROR,
                    "Error",
                    "No se pudo actualizar el auto"
            );
        }
    }


    public List<String> getMarcas() {

        if (listaAutos == null) {
            return new ArrayList<>();
        }

        return listaAutos.stream()
                .map(Auto::getMarca)
                .filter(marca -> marca != null && !marca.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Auto> getAutosFiltrados() {
        return autosFiltrados;
    }

    public void setAutosFiltrados(List<Auto> autosFiltrados) {
        this.autosFiltrados = autosFiltrados;
    }

    public Auto getAutoEditado() {
        return autoEditado;
    }

    public void setAutoEditado(Auto autoEditado) {
        this.autoEditado = autoEditado;
    }

    public List<Auto> getListaAutos() {
        return listaAutos;
    }

    public Auto getAuto() {
        return auto;
    }

    public void setAuto(Auto auto) {
        this.auto = auto;
    }

    public String getVinBusqueda() {
        return vinBusqueda;
    }

    public void setVinBusqueda(String vinBusqueda) {
        this.vinBusqueda = vinBusqueda;
    }

    public Auto getAutoSeleccionado() {
        return autoSeleccionado;
    }

    public void setAutoSeleccionado(Auto autoSeleccionado) {
        this.autoSeleccionado = autoSeleccionado;
    }

    public String getVinRegistrado() {
        return vinRegistrado;
    }

    public boolean isAutoGuardado() {
        return autoGuardado;
    }
}
