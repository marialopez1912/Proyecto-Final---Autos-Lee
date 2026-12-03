package mx.desarrollo.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "auto_equipamiento")
public class AutoEquipamiento {

    @EmbeddedId
    private AutoEquipamientoId id;

    public AutoEquipamientoId getId() {
        return id;
    }

    public void setId(AutoEquipamientoId id) {
        this.id = id;
    }
}