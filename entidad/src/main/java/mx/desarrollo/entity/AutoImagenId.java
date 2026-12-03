package mx.desarrollo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AutoImagenId implements Serializable {
    @Serial
    private static final long serialVersionUID = 4791518739224719846L;
    @Size(max = 255)
    @NotNull
    @Column(name = "Archivo", nullable = false)
    private String archivo;

    @NotNull
    @Column(name = "Auto_Id_Auto_Sistema", nullable = false)
    private Integer autoIdAutoSistema;

    public String getArchivo() {
        return archivo;
    }

    public void setArchivo(String archivo) {
        this.archivo = archivo;
    }

    public Integer getAutoIdAutoSistema() {
        return autoIdAutoSistema;
    }

    public void setAutoIdAutoSistema(Integer autoIdAutoSistema) {
        this.autoIdAutoSistema = autoIdAutoSistema;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AutoImagenId entity = (AutoImagenId) o;
        return Objects.equals(this.archivo, entity.archivo) &&
                Objects.equals(this.autoIdAutoSistema, entity.autoIdAutoSistema);
    }

    @Override
    public int hashCode() {
        return Objects.hash(archivo, autoIdAutoSistema);
    }
}