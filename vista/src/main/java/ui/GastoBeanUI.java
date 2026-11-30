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
    private List<Gasto> listaGastos = new ArrayList<>();
    private BigDecimal totalGastos = BigDecimal.ZERO;
    private BigDecimal precioVenta;

    public void buscar(){
        try{
            if(vin == null || vin.trim().isEmpty()){
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "Escribe un VIN"));
                return;
            }
            cargar();
        }catch(IllegalStateException e){
            listaGastos = new ArrayList<>();
            totalGastos = BigDecimal.ZERO;
            precioVenta = null;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", e.getMessage()));
        }catch(Exception e){
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron consultar los gastos"));
        }
    }

    public void registrar(){
        try{
            if(vin == null || vin.trim().isEmpty()){
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "Ingrese un VIN para buscar"));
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
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo regstrar el gasto"));
        }
    }

    public void cargar(){
        listaGastos = AutoHelper.obtenerGastos(vin.trim());
        totalGastos = AutoHelper.totalGastos(vin.trim());
        precioVenta = AutoHelper.lookForVIN(vin.trim()).getPrecioVenta();
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public List<Gasto> getListaGastos() {
        return listaGastos;
    }

    public void setListaGastos(List<Gasto> listaGastos) {
        this.listaGastos = listaGastos;
    }

    public BigDecimal getTotalGastos() {
        return totalGastos;
    }

    public void setTotalGastos(BigDecimal totalGastos) {
        this.totalGastos = totalGastos;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }
}
