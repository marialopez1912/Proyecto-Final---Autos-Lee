package mx.desarrollo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "auto_imagen")
public class AutoImagen {
    @EmbeddedId
    private AutoImagenId id;


    public AutoImagenId getId() {
        return id;
    }

    public void setId(AutoImagenId id) {
        this.id = id;
    }

}