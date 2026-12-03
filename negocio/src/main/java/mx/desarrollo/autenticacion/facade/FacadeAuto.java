package mx.desarrollo.autenticacion.facade;

import mx.desarrollo.autenticacion.delegate.DelegateAuto;
import mx.desarrollo.entity.Auto;
import mx.desarrollo.entity.AutoImagen;
import mx.desarrollo.entity.Gasto;

import java.math.BigDecimal;
import java.util.List;
import java.io.*;

public class FacadeAuto {

    private final DelegateAuto delegateAuto;

    public FacadeAuto() {
        this.delegateAuto = new DelegateAuto();
    }

    public void saveAuto(Auto auto, Integer administradorId) {
        delegateAuto.saveAuto(auto, administradorId);
    }

    public void deactivateAuto(String VIN){delegateAuto.deactivateAuto(VIN);}

    public void registrarVenta(String VIN){delegateAuto.registrarVenta(VIN);}

    public Auto lookForVIN(String VIN){return delegateAuto.lookForVIN(VIN);}

    public List<Auto> obtenerTodos() {
        return delegateAuto.obtenerTodos();
    }

    public List<AutoImagen> obtenerImagenes(String VIN) {
        return delegateAuto.obtenerImagenes(VIN);
    }

    public List<Auto> obtenerDisponibles(){ return delegateAuto.obtenerDisponibles();}

    public void guardarEquipamiento(String VIN, List<String> elementos){
        delegateAuto.guardarEquipamiento(VIN, elementos);
    }

    public void guardarSeguridad(String VIN, List<String> elementos){

        delegateAuto.guardarSeguridad(VIN, elementos);
    }

    public void registrarGasto(String VIN, String tipo, String descripcion, BigDecimal monto){
        delegateAuto.registrarGasto(VIN, tipo, descripcion, monto);
    }

    public void editarAuto(Auto datos){
        delegateAuto.editarAuto(datos);
    }

    public List<Gasto> obtenerGastos(String VIN){
        return delegateAuto.obtenerGastos(VIN);    }

    public BigDecimal totalGastos(String VIN){ return delegateAuto.totalGastos(VIN);}

    public void guardarImagen(String VIN, String nombre, InputStream contenido){
        delegateAuto.guardarImagen(VIN, nombre, contenido);
    }


}