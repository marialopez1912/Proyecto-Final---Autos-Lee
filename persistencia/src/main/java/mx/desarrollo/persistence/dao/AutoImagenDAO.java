package mx.desarrollo.persistence.dao;

import jakarta.persistence.EntityManager;
import mx.desarrollo.entity.AutoImagen;
import mx.desarrollo.entity.AutoImagenId;
import mx.desarrollo.persistence.persistence.AbstractDAO;

import java.util.List;

public class AutoImagenDAO extends AbstractDAO<AutoImagen> {
    private final EntityManager entityManager;

    public AutoImagenDAO(EntityManager em) {
        super(AutoImagen.class);
        this.entityManager = em;
    }

    public List<AutoImagen> obtenerTodos() {
        return entityManager
                .createQuery("SELECT a FROM AutoImagen a", AutoImagen.class)
                .getResultList();
    }

    public List<AutoImagen> obtenerPorAuto(Integer idAuto){
        return entityManager
                .createQuery("SELECT a FROM AutoImagen a WHERE a.id.autoIdAutoSistema = :idAuto", AutoImagen.class)
                .setParameter("idAuto", idAuto).getResultList();
    }

    public void guardar(Integer idAuto, String archivo, byte[] contenido) {
        execute(em -> {
            AutoImagenId id = new AutoImagenId();
            id.setArchivo(archivo);
            id.setAutoIdAutoSistema(idAuto);

            AutoImagen nuevo = new AutoImagen();
            nuevo.setId(id);
            nuevo.setContenido(contenido);

            em.persist(nuevo);

            return null;
        });
    }

    @Override
    public EntityManager getEntityManager() {
        return entityManager;
    }
}

