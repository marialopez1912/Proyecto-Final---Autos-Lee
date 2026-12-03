
package ui;

import helper.AutoHelper;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import mx.desarrollo.entity.AutoImagen;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named("AutoExtrasBeanUI")
@SessionScoped
public class AutoExtrasBeanUI implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private AutoBeanUI autoBeanUI;

    private List<String> opcionesEquipamiento;
    private List<String> equipamientoSeleccionado;
    private List<String> equipamientoExtra;

    private List<String> opcionesSeguridad;
    private List<String> seguridadSeleccionado;
    private List<String> seguridadExtra;

    private List<AutoImagen> imagenes = new ArrayList<>();

    @PostConstruct
    public void init() {

        opcionesEquipamiento = new ArrayList<>(List.of(
                "Aire Acondicionado",
                "Vidrios electricos",
                "Bluetooth",
                "Controles al volante",
                "Freno de emergencia",
                "Camara de reversa",
                "Pantallas tactiles"
        ));

        equipamientoSeleccionado = new ArrayList<>();
        equipamientoExtra = new ArrayList<>();

        opcionesSeguridad = new ArrayList<>(List.of(
                "Bolsas de aire",
                "Sistema de frenos",
                "Iluminacion",
                "Asistencia de conduccion",
                "Seguro para niños"
        ));

        seguridadSeleccionado = new ArrayList<>();
        seguridadExtra = new ArrayList<>();
    }

    private String obtenerVINActual() {

        if (autoBeanUI == null) {
            throw new IllegalStateException(
                    "No se pudo acceder a la información del automóvil"
            );
        }

        String vin = autoBeanUI.getVinRegistrado();

        if (vin == null || vin.trim().isEmpty()) {
            throw new IllegalStateException(
                    "No se ha encontrado un automóvil registrado"
            );
        }

        System.out.println(
                "VIN utilizado en AutoExtrasBeanUI: " + vin
        );

        return vin.trim();
    }

    public void guardarEquipamiento() {

        try {

            String vin = obtenerVINActual();

            List<String> listaEquipamiento = new ArrayList<>();

            if (equipamientoSeleccionado != null) {
                listaEquipamiento.addAll(equipamientoSeleccionado);
            }

            if (equipamientoExtra != null) {
                listaEquipamiento.addAll(equipamientoExtra);
            }

            if (listaEquipamiento.isEmpty()) {

                mostrarMensaje(
                        FacesMessage.SEVERITY_WARN,
                        "Aviso",
                        "Selecciona al menos un elemento de equipamiento"
                );

                return;
            }

            System.out.println("Guardando equipamiento para VIN: " + vin);
            System.out.println("Elementos: " + listaEquipamiento);

            AutoHelper.guardarEquipamiento(
                    vin,
                    listaEquipamiento
            );

            mostrarMensaje(
                    FacesMessage.SEVERITY_INFO,
                    "Éxito",
                    "Equipamiento registrado correctamente"
            );

            equipamientoSeleccionado = new ArrayList<>();
            equipamientoExtra = new ArrayList<>();

        } catch (IllegalStateException e) {

            e.printStackTrace();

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
                    "No se pudo guardar el equipamiento"
            );
        }
    }

    public void guardarSeguridad() {

        try {

            String vin = obtenerVINActual();

            List<String> listaSeguridad = new ArrayList<>();

            if (seguridadSeleccionado != null) {
                listaSeguridad.addAll(seguridadSeleccionado);
            }

            if (seguridadExtra != null) {
                listaSeguridad.addAll(seguridadExtra);
            }

            if (listaSeguridad.isEmpty()) {

                mostrarMensaje(
                        FacesMessage.SEVERITY_WARN,
                        "Aviso",
                        "Selecciona al menos un elemento de seguridad"
                );

                return;
            }

            System.out.println("Guardando seguridad para VIN: " + vin);
            System.out.println("Elementos: " + listaSeguridad);

            AutoHelper.guardarSeguridad(
                    vin,
                    listaSeguridad
            );

            mostrarMensaje(
                    FacesMessage.SEVERITY_INFO,
                    "Éxito",
                    "Equipamiento de seguridad registrado correctamente"
            );

            seguridadSeleccionado = new ArrayList<>();
            seguridadExtra = new ArrayList<>();

        } catch (IllegalStateException e) {

            e.printStackTrace();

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
                    "No se pudo guardar la seguridad"
            );
        }
    }

    public void subirImagen(FileUploadEvent event) {

        try {

            String vin = obtenerVINActual();

            UploadedFile archivo = event.getFile();

            if (archivo == null || archivo.getSize() == 0) {

                mostrarMensaje(
                        FacesMessage.SEVERITY_WARN,
                        "Aviso",
                        "Selecciona una imagen válida"
                );

                return;
            }

            System.out.println("Guardando imagen para VIN: " + vin);
            System.out.println("Nombre de imagen: " + archivo.getFileName());

            try (InputStream in = archivo.getInputStream()) {

                AutoHelper.guardarImagen(
                        vin,
                        archivo.getFileName(),
                        in
                );
            }

            imagenes = AutoHelper.obtenerImagenes(vin);

            mostrarMensaje(
                    FacesMessage.SEVERITY_INFO,
                    "Éxito",
                    "Imagen guardada correctamente: " + archivo.getFileName()
            );

        } catch (IllegalStateException e) {

            e.printStackTrace();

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
                    "No se pudo guardar la imagen"
            );
        }
    }

    public void cargarImagenes() {

        try {

            String vin = obtenerVINActual();

            imagenes = AutoHelper.obtenerImagenes(vin);

        } catch (Exception e) {

            e.printStackTrace();

            imagenes = new ArrayList<>();
        }
    }

    private void mostrarMensaje(
            FacesMessage.Severity severidad,
            String titulo,
            String detalle) {

        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(severidad, titulo, detalle)
        );
    }

    public List<String> getOpcionesEquipamiento() {
        return opcionesEquipamiento;
    }

    public void setOpcionesEquipamiento(List<String> opcionesEquipamiento) {
        this.opcionesEquipamiento = opcionesEquipamiento;
    }

    public List<String> getEquipamientoSeleccionado() {
        return equipamientoSeleccionado;
    }

    public void setEquipamientoSeleccionado(List<String> equipamientoSeleccionado) {
        this.equipamientoSeleccionado = equipamientoSeleccionado;
    }

    public List<String> getEquipamientoExtra() {
        return equipamientoExtra;
    }

    public void setEquipamientoExtra(List<String> equipamientoExtra) {
        this.equipamientoExtra = equipamientoExtra;
    }

    public List<String> getOpcionesSeguridad() {
        return opcionesSeguridad;
    }

    public void setOpcionesSeguridad(List<String> opcionesSeguridad) {
        this.opcionesSeguridad = opcionesSeguridad;
    }

    public List<String> getSeguridadSeleccionado() {
        return seguridadSeleccionado;
    }

    public void setSeguridadSeleccionado(List<String> seguridadSeleccionado) {
        this.seguridadSeleccionado = seguridadSeleccionado;
    }

    public List<String> getSeguridadExtra() {
        return seguridadExtra;
    }

    public void setSeguridadExtra(List<String> seguridadExtra) {
        this.seguridadExtra = seguridadExtra;
    }

    public List<AutoImagen> getImagenes() {
        return imagenes;
    }

    public void setImagenes(List<AutoImagen> imagenes) {
        this.imagenes = imagenes;
    }
}
