package ui;

import helper.AutoHelper;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import mx.desarrollo.entity.Auto;
import mx.desarrollo.entity.Gasto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Named("GastoBeanUI")
@SessionScoped
public class GastoBeanUI implements Serializable {
    private String vin;
    private String tipo;
    private String descripcion;
    private BigDecimal monto;
    private Auto auto;
    private List<Gasto> listaGastos = new ArrayList<>();
    private BigDecimal totalGastos = BigDecimal.ZERO;
    private BigDecimal precioVenta;

    public void buscar(){
        try{
            if(vin == null || vin.trim().isEmpty()){
                limpiar();
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "Escribe un VIN"));
                return;
            }
            cargar();
        }catch(IllegalStateException e){
            limpiar();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", e.getMessage()));
        }catch(Exception e){
            e.printStackTrace();
            limpiar();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron consultar los gastos"));
        }
    }

    public void registrar(){
        try{
            if(auto == null || vin == null || vin.trim().isEmpty()){
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "Busca un auto por VIN primero"));
                return;
            }
            AutoHelper.registrarGasto(vin.trim(), tipo, descripcion, monto);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Exito", "Gasto registrado"));
            tipo = null;
            descripcion = null;
            monto = null;
            cargar();

        }catch(IllegalStateException e){
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", e.getMessage()));

        }catch(Exception e){
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo registrar el gasto"));
        }
    }

    public void cargar(){
        String v = vin.trim();
        // Si el VIN no existe, lookForVIN debería lanzar IllegalStateException
        // (como ya lo manejas en buscar()). Si en cambio devuelve null, lo tratamos igual.
        Auto encontrado = AutoHelper.lookForVIN(v);
        if (encontrado == null) {
            throw new IllegalStateException("No existe un auto con el VIN " + v);
        }
        auto = encontrado;
        listaGastos = AutoHelper.obtenerGastos(v);
        totalGastos = AutoHelper.totalGastos(v);
        precioVenta = auto.getPrecioVenta();
    }

    private void limpiar(){
        auto = null;
        listaGastos = new ArrayList<>();
        totalGastos = BigDecimal.ZERO;
        precioVenta = null;
    }

    public Auto getAuto() { return auto; }
    public void setAuto(Auto auto) { this.auto = auto; }

    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public List<Gasto> getListaGastos() { return listaGastos; }
    public void setListaGastos(List<Gasto> listaGastos) { this.listaGastos = listaGastos; }

    public BigDecimal getTotalGastos() { return totalGastos; }
    public void setTotalGastos(BigDecimal totalGastos) { this.totalGastos = totalGastos; }

    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }
}