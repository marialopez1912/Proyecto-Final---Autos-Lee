package mx.desarrollo.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "auto_seguridad")
public class AutoSeguridad {

    @EmbeddedId
    private AutoSeguridadId id;

    public AutoSeguridadId getId() {
        return id;
    }

    public void setId(AutoSeguridadId id) {
        this.id = id;
    }
}