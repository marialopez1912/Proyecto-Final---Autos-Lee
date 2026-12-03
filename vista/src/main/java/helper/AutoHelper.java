package helper;

import mx.desarrollo.autenticacion.integration.ServiceFacadeLocator;
import mx.desarrollo.entity.Auto;
import mx.desarrollo.entity.AutoImagen;
import mx.desarrollo.entity.Gasto;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;


public class AutoHelper {

    public static void saveAuto(Auto auto, Integer administradorId) {
        ServiceFacadeLocator.getInstanceFacadeAuto()
                .saveAuto(auto, administradorId);
    }

    public static void deactivateAuto(String VIN){
        ServiceFacadeLocator.getInstanceFacadeAuto().deactivateAuto(VIN);
    }

    public static void registrarVenta(String VIN){ServiceFacadeLocator.getInstanceFacadeAuto().registrarVenta(VIN);}

    public static Auto lookForVIN(String VIN){ return ServiceFacadeLocator.getInstanceFacadeAuto().lookForVIN(VIN);}

    public static List<Auto> obtenerTodos() {
        return ServiceFacadeLocator.getInstanceFacadeAuto().obtenerTodos();
    }

    public static List<Auto> obtenerDisponibles(){ return ServiceFacadeLocator.getInstanceFacadeAuto().obtenerDisponibles();}

    public static List<AutoImagen> obtenerImagenes(String VIN) {
        return ServiceFacadeLocator.getInstanceFacadeAuto()
                .obtenerImagenes(VIN);
    }
    public static void guardarEquipamiento(String VIN, List<String> elementos){
        ServiceFacadeLocator.getInstanceFacadeAuto().guardarEquipamiento(VIN, elementos);
    }

    public static void guardarSeguridad(String VIN, List<String> elementos){
        ServiceFacadeLocator.getInstanceFacadeAuto().guardarSeguridad(VIN, elementos);
    }

    public static void registrarGasto(String VIN, String tipo, String descripcion, BigDecimal monto){
        ServiceFacadeLocator.getInstanceFacadeAuto().registrarGasto(VIN, tipo, descripcion, monto);
    }

    public static List<Gasto> obtenerGastos(String VIN){
        return ServiceFacadeLocator.getInstanceFacadeAuto().obtenerGastos(VIN);
    }

    public static BigDecimal totalGastos(String VIN){
        return ServiceFacadeLocator.getInstanceFacadeAuto().totalGastos(VIN);
    }

    public static void editarAuto(Auto datos){
        ServiceFacadeLocator.getInstanceFacadeAuto().editarAuto(datos);
    }

    public static void guardarImagen(String VIN, String nombre, InputStream contenido){
        ServiceFacadeLocator.getInstanceFacadeAuto().guardarImagen(VIN, nombre, contenido);
    }
}