package mx.desarrollo.persistence.dao;

import jakarta.persistence.EntityManager;
import mx.desarrollo.entity.Gasto;
import mx.desarrollo.persistence.persistence.AbstractDAO;

import java.math.BigDecimal;
import java.util.List;

public class GastoDAO extends AbstractDAO<Gasto> {
    private final EntityManager entityManager;

    public GastoDAO(EntityManager em) {
        super(Gasto.class);
        this.entityManager = em;
    }

    public List<Gasto> obtenerTodos() {
        return entityManager
                .createQuery("SELECT a FROM Gasto a", Gasto.class)
                .getResultList();
    }

    public List<Gasto> obtenerPorAuto(Integer idAuto){
        return entityManager
                .createQuery("SELECT a FROM Gasto a WHERE a.id.autoIdAutoSistema = :idAuto", Gasto.class)
                .setParameter("idAuto", idAuto).getResultList();
    }
/*
    public void guardar(Integer idAuto, Integer Administrador_Id_Administrador, String descripcion, String tipo, BigDecimal monto){

        execute(em -> {
            em.persist(gasto);
            }
            return null;
        });
    }
*/

    public void guardar(Gasto gasto){
        execute(em ->{
            em.persist(gasto);
            em.flush();
            em.detach(gasto);
            return null;
        });
    }

    public BigDecimal sumarPorAuto(Integer idAuto){
        BigDecimal total = entityManager
                .createQuery("SELECT SUM(a.monto) FROM Gasto a WHERE a.id.autoIdAutoSistema = :idAuto", BigDecimal.class)
                .setParameter("idAuto", idAuto).getSingleResult();
        return total == null ? BigDecimal.ZERO : total;

    }


    @Override
    public EntityManager getEntityManager() {
        return entityManager;
    }
}

