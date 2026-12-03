/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ui;

import helper.AutoHelper;
import helper.LoginHelper;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.inject.Inject;
import mx.desarrollo.entity.Administrador;
import mx.desarrollo.entity.Auto;
import mx.desarrollo.entity.AutoId;
import mx.desarrollo.entity.EstadoAuto;
import org.primefaces.PrimeFaces;
import org.primefaces.event.FlowEvent;
import java.util.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;


@Named("AutoBeanUI")
@SessionScoped
public class AutoBeanUI implements Serializable {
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

    public AutoBeanUI() {
        loginHelper = new LoginHelper();
    }

    /**
     * Metodo postconstructor todo lo que este dentro de este metodo
     * sera la primero que haga cuando cargue la pagina
     */

    @PostConstruct
    public void init() {
        auto = new Auto();
        auto.setId(new AutoId());
        autoEditado = new Auto();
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
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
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
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(
                                FacesMessage.SEVERITY_ERROR,
                                "Error",
                                "No se encontró el administrador que inició sesión"
                        ));
                return;
            }

            Integer administradorId = administrador.getId();

            if (auto.getId() == null) {
                auto.setId(new AutoId());
            }

            if (auto.getId() == null) {
                auto.setId(new AutoId());
            }

            calcular();

            AutoHelper.saveAuto(auto, administradorId);

            vinRegistrado = auto.getVin();
            autoGuardado = true;

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_INFO,
                            "Auto registrado",
                            "Se guardó correctamente"
                    ));

            auto = new Auto();
            auto.setId(new AutoId());

        } catch (IllegalStateException e) {
            e.printStackTrace();

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Error",
                            e.getMessage()
                    ));

            auto.setId(new AutoId());
            ganancia = BigDecimal.ZERO;
            precioVenta = BigDecimal.ZERO;
        }
    }

    public void nuevoRegistro(){
        autoGuardado = false;
        vinRegistrado = null;

    }

    public void consultarAutos() {
        autosFiltrados = null;
        try {
            listaAutos = AutoHelper.obtenerTodos();

            if (listaAutos.isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(
                                FacesMessage.SEVERITY_INFO,
                                "Consulta",
                                "No hay autos registrados"
                        ));
            }

        } catch (Exception e) {
            e.printStackTrace();

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Error",
                            "No se pudieron consultar los autos"
                    ));
        }
    }


    public void consultarAutosDisponibles() {
        try {
            listaAutos = AutoHelper.obtenerDisponibles();

            if (listaAutos.isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(
                                FacesMessage.SEVERITY_INFO,
                                "Consulta",
                                "No hay autos registrados a la venta"
                        ));
            }

        } catch (Exception e) {
            e.printStackTrace();

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Error",
                            "No se pudieron consultar los autos disponibles"
                    ));
        }
    }

    public void buscar() {
        autosFiltrados = null;
        System.out.println("Entro a buscar"); //solo para asegurar q funciona pq no quiere funcionar
        try {
            if (vinBusqueda == null || vinBusqueda.trim().isEmpty()) {
                listaAutos = AutoHelper.obtenerTodos();
            } else {
                Auto encontrado = AutoHelper.lookForVIN(vinBusqueda.trim());
                listaAutos = new ArrayList<>();

                if (encontrado == null) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN,
                                    "Error", "No se encontro el auto"));
                } else {
                    listaAutos.add(encontrado);
                }
            }

            autoSeleccionado = null;

        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "No se pudo realizar la busqueda"));
        }
    }


    public void darDeBajaAuto(){
        System.out.println("Intento de dar de baja");
        try{
            if(autoSeleccionado == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Error",
                                "Seleccione un auto primero"));
            }else if(autoSeleccionado.getEstado() == EstadoAuto.BAJA){
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Error",
                                "El auto ya esta dado de baja"));
            }else{
                AutoHelper.deactivateAuto(autoSeleccionado.getVin());
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Exito",
                                "Auto dado de baja"));
                buscar();
            }



        }catch(Exception e){
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Error al realizar la operacion"));
        }

    }

    public void registrarVenta(){
        System.out.println("Intento de registrar la venta");
        try{
            if(autoSeleccionado == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Error",
                                "Seleccione un auto primero"));
            }else if(autoSeleccionado.getEstado() == EstadoAuto.BAJA){
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Error",
                                "El auto ya ha sido vendido"));
            }else{
                AutoHelper.registrarVenta(autoSeleccionado.getVin());
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Exito",
                                "Venta registrada"));
                buscar();
            }



        }catch(Exception e){
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Error al realizar la operacion"));
        }

    }

    public void prepararEdicion(){
        System.out.print("Entro a editar");
        if(autoSeleccionado == null){
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso",
                            "Seleccione un auto"));
            return;
        }
        autoEditado = copiar(autoSeleccionado);
        PrimeFaces.current().executeScript("PF('dlgEditar').show()");
    }

    private Auto copiar(Auto origen){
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

    public void guardarEdicion(){
        try{
            AutoHelper.editarAuto(autoEditado);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Exito",
                            "Auto actualizado"));
            PrimeFaces.current().executeScript("PF('dlgEditar').hide()");
            buscar();
        }catch(IllegalStateException e){
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso",
                            e.getMessage()));
        }catch(Exception e){
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "No se pudo actualizar el auto"));
        }
    }

    public List<String> getMarcas(){
        if(listaAutos == null) return new ArrayList<>();
        return listaAutos.stream().map(Auto::getMarca).distinct().sorted().toList();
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
    public Auto getAuto() { return auto; }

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

    public String getVinRegistrado(){return vinRegistrado;}

    public boolean isAutoGuardado(){ return autoGuardado;}
}