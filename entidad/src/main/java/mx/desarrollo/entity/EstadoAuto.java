package mx.desarrollo.entity;

public enum EstadoAuto {
    DISPONIBLE("A la venta"), APARTADO("Apartado"),
    BAJA("Dado de baja"), VENDIDO("Vendido");

    private final String etiqueta;
    EstadoAuto(String etiqueta){this.etiqueta = etiqueta;}
    public String getEtiqueta(){return etiqueta;}


}
