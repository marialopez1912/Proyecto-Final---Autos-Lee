package mx.desarrollo.autenticacion.delegate;

import mx.desarrollo.entity.*;
import mx.desarrollo.persistence.integration.ServiceLocator;
import org.eclipse.persistence.sessions.coordination.ServiceId;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class DelegateAuto {

    public void saveAuto(Auto auto, Integer administradorId) {

        ServiceLocator.getInstanceAutoDAO()
                .guardarAuto(auto, administradorId);
    }

    public Auto lookForVIN(String VIN){
        return ServiceLocator.getInstanceAutoDAO()
                .buscarPorVIN(VIN);
    }


    public void deactivateAuto(String VIN){
        ServiceLocator.getInstanceAutoDAO().darDeBajaAuto(VIN);
    }

    public void registrarVenta(String VIN){ServiceLocator.getInstanceAutoDAO().registrarVenta(VIN);}

    public List<Auto> obtenerTodos() {
        return ServiceLocator.getInstanceAutoDAO().obtenerTodos();
    }

    public List<Auto> obtenerDisponibles(){ return ServiceLocator.getInstanceAutoDAO().obtenerDisponibles();}

    public void guardarEquipamiento(String VIN, List<String> elementos) {
        Auto auto = ServiceLocator.getInstanceAutoDAO().buscarPorVIN(VIN);
        if(auto == null){
            throw new  IllegalStateException("No se encontro el auto");
        }
        Integer idAuto = auto.getId().getIdAutoSistema();

        if(elementos == null || elementos.isEmpty()) {
            return;
        }
        List<AutoEquipamiento> existentes = ServiceLocator.getInstanceAutoEquipamientoDAO().obtenerPorAuto(idAuto);
        List<String> listaNueva = new ArrayList<>();

        for(String texto : elementos){
            if(texto == null){
                continue;
            }

            String textoLimpio = texto.trim();
            if(textoLimpio.isEmpty()){
                continue;
            }

            boolean repetido = listaNueva.stream().anyMatch(t -> t.equalsIgnoreCase(textoLimpio));

            boolean yaExiste = existentes.stream().anyMatch(x -> x.getId().getEquipamiento().equalsIgnoreCase(textoLimpio));

            if(repetido || yaExiste){
                continue;
            }

            listaNueva.add(textoLimpio);


        }
        if(!listaNueva.isEmpty()){
            ServiceLocator.getInstanceAutoEquipamientoDAO().guardar(idAuto, listaNueva);
        }
    }


    public void guardarSeguridad(String VIN, List<String> elementos) {
        Auto auto = ServiceLocator.getInstanceAutoDAO().buscarPorVIN(VIN);
        if(auto == null){
            throw new  IllegalStateException("No se encontro el auto");
        }
        Integer idAuto = auto.getId().getIdAutoSistema();

        if(elementos == null || elementos.isEmpty()) {
            return;
        }
        List<AutoSeguridad> existentes = ServiceLocator.getInstanceAutoSeguridadDAO().obtenerPorAuto(idAuto);
        List<String> listaNueva = new ArrayList<>();

        for(String texto : elementos){
            if(texto == null){
                continue;
            }

            String textoLimpio = texto.trim();
            if(textoLimpio.isEmpty()){
                continue;
            }

            boolean repetido = listaNueva.stream().anyMatch(t -> t.equalsIgnoreCase(textoLimpio));

            boolean yaExiste = existentes.stream().anyMatch(x -> x.getId().getSistemaSeguridad().equalsIgnoreCase(textoLimpio));

            if(repetido || yaExiste){
                continue;
            }

            listaNueva.add(textoLimpio);


        }
        if(!listaNueva.isEmpty()){
            ServiceLocator.getInstanceAutoSeguridadDAO().guardar(idAuto, listaNueva);
        }
    }

    public BigDecimal calcularPrecioVenta(BigDecimal precioCompra, BigDecimal porcentaje){
        return calcularPrecioVenta(precioCompra, porcentaje, BigDecimal.ZERO);
    }

    public BigDecimal calcularPrecioVenta(BigDecimal precioCompra, BigDecimal porcentaje, BigDecimal totalGastos){
        if(precioCompra == null || porcentaje == null){
            return null;
        }
        BigDecimal gastos = (totalGastos == null) ? BigDecimal.ZERO : totalGastos;
        BigDecimal costosTotal = precioCompra.add(gastos);
        return costosTotal
                .multiply(BigDecimal.ONE.add(porcentaje.divide(BigDecimal.valueOf(100))))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void registrarGasto(String VIN, String tipo, String descripcion, BigDecimal monto){
        Auto auto = ServiceLocator.getInstanceAutoDAO().buscarPorVIN(VIN);
        if(auto == null){
            throw new IllegalStateException("No se encontro el auto");
        }
        if(EstadoAuto.VENDIDO.equals(auto.getEstado())){
            throw new IllegalStateException("El auto ya fue vendido. No se puede modificar");
        }
        if(EstadoAuto.APARTADO.equals(auto.getEstado())){
            throw new IllegalStateException("El auto esta apartado. No se puede modificar");
        }
        if(descripcion == null || descripcion.trim().isEmpty()){
            throw new IllegalStateException("Escriba la descripcion");
        }
        if(monto == null || monto.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalStateException("El monto debe ser mayor a 0");
        }
        if(tipo == null || !(tipo.equals("Mecanico") || tipo.equals("Estetico"))){
            throw new IllegalStateException("Seleccione un tipo");
        }


        GastoId id = new GastoId();
        id.setAutoIdAutoSistema(auto.getId().getIdAutoSistema());
        id.setAutoAdministradorIdAdministrador(auto.getId().getAdministradorIdAdministrador());

        Gasto gasto = new Gasto();
        gasto.setId(id);
        gasto.setTipo(tipo);
        gasto.setDescripcion(descripcion.trim());
        gasto.setMonto(monto);
        ServiceLocator.getInstanceGastoDAO().guardar(gasto);

        recalcularPrecio(auto);
    }

    private void recalcularPrecio(Auto auto){
        BigDecimal totalGastos = ServiceLocator.getInstanceGastoDAO()
                .sumarPorAuto(auto.getId().getIdAutoSistema());
        auto.setPrecioVenta(calcularPrecioVenta(auto.getPrecioCompra(),
                auto.getPorcentajeGanancia(), totalGastos));
        ServiceLocator.getInstanceAutoDAO().update(auto);
    }

    public List<Gasto> obtenerGastos(String VIN){
        Auto auto = ServiceLocator.getInstanceAutoDAO().buscarPorVIN(VIN);
        if(auto == null){
            throw new IllegalStateException("No se encontro el auto");
        }
        return ServiceLocator.getInstanceGastoDAO().obtenerPorAuto(auto.getId().getIdAutoSistema());
    }

    public BigDecimal totalGastos(String VIN){
        Auto auto = ServiceLocator.getInstanceAutoDAO().buscarPorVIN(VIN);
        if(auto == null){
            throw new IllegalStateException("No se encontro el auto");
        }
        return ServiceLocator.getInstanceGastoDAO().sumarPorAuto(auto.getId().getIdAutoSistema());
    }
}