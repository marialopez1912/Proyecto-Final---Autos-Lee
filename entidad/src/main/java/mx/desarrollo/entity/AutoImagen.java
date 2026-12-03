package mx.desarrollo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "auto_imagen")
public class AutoImagen {

    @EmbeddedId
    private AutoImagenId id;

    @Lob
    @Column(name = "Contenido", columnDefinition = "LONGBLOB")
    private byte[] contenido;

    public AutoImagenId getId() {
        return id;
    }

    public void setId(AutoImagenId id) {
        this.id = id;
    }

    public byte[] getContenido() {
        return contenido;
    }

    public void setContenido(byte[] contenido) {
        this.contenido = contenido;
    }
}