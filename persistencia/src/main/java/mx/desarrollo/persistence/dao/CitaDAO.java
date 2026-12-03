package mx.desarrollo.persistence.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import mx.desarrollo.entity.Cita;
import mx.desarrollo.persistence.persistence.HibernateUtil;
import mx.desarrollo.entity.Administrador;
import mx.desarrollo.entity.Auto;
import mx.desarrollo.entity.AutoId;
import mx.desarrollo.entity.Usuario;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Function;

public class CitaDAO {

    private <R> R ejecutarConsulta(Function<EntityManager, R> consulta) {
        EntityManager em = HibernateUtil.getEntityManager();

        try {
            return consulta.apply(em);
        } finally {
            em.close();
        }
    }

    private <R> R ejecutarTransaccion(Function<EntityManager, R> operacion) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            R resultado = operacion.apply(em);
            tx.commit();
            return resultado;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void guardar(Cita cita) {
        ejecutarTransaccion(em -> {
            if (cita.getFechaCreacion() == null) {
                cita.setFechaCreacion(Instant.now());
            }
            cita.setFechaActualizacion(Instant.now());
            em.persist(cita);
            return null;
        });
    }

    public Cita buscarPorId(Integer id) {
        return ejecutarConsulta(em -> {
            List<Cita> resultados = em.createQuery(
                            "SELECT c FROM Cita c " +
                                    "JOIN FETCH c.usuarioIdUsuario " +
                                    "JOIN FETCH c.auto " +
                                    "JOIN FETCH c.administradorIdAdministrador " +
                                    "WHERE c.id = :id", Cita.class)
                    .setParameter("id", id)
                    .getResultList();

            return resultados.isEmpty() ? null : resultados.get(0);
        });
    }

    public List<Cita> obtenerTodas() {
        return ejecutarConsulta(em -> em.createQuery(
                        "SELECT c FROM Cita c " +
                                "JOIN FETCH c.usuarioIdUsuario " +
                                "JOIN FETCH c.auto " +
                                "JOIN FETCH c.administradorIdAdministrador " +
                                "ORDER BY c.fecha DESC, c.hora DESC",
                        Cita.class)
                .getResultList());
    }

    public List<Cita> obtenerPorUsuario(Integer usuarioId) {
        return ejecutarConsulta(em -> em.createQuery(
                        "SELECT c FROM Cita c " +
                                "JOIN FETCH c.usuarioIdUsuario " +
                                "JOIN FETCH c.auto " +
                                "JOIN FETCH c.administradorIdAdministrador " +
                                "WHERE c.usuarioIdUsuario.id = :usuarioId " +
                                "ORDER BY c.fecha DESC, c.hora DESC",
                        Cita.class)
                .setParameter("usuarioId", usuarioId)
                .getResultList());
    }

    public List<Cita> obtenerPorAdministrador(Integer administradorId) {
        return ejecutarConsulta(em -> em.createQuery(
                        "SELECT c FROM Cita c " +
                                "JOIN FETCH c.usuarioIdUsuario " +
                                "JOIN FETCH c.auto " +
                                "JOIN FETCH c.administradorIdAdministrador " +
                                "WHERE c.administradorIdAdministrador.id = :administradorId " +
                                "ORDER BY c.fecha DESC, c.hora DESC",
                        Cita.class)
                .setParameter("administradorId", administradorId)
                .getResultList());
    }

    public boolean hayConflicto(LocalDate fecha, LocalTime hora) {
        return hayConflicto(fecha, hora, null);
    }

    public boolean hayConflicto(LocalDate fecha, LocalTime hora, Integer citaExcluir) {
        return ejecutarConsulta(em -> {
            String jpql =
                    "SELECT COUNT(c) FROM Cita c " +
                            "WHERE c.fecha = :fecha " +
                            "AND c.hora = :hora " +
                            "AND LOWER(c.estado) NOT IN " +
                            "('rechazada', 'cancelada', 'completada')";

            if (citaExcluir != null) {
                jpql += " AND c.id <> :citaExcluir";
            }

            var consulta = em.createQuery(jpql, Long.class)
                    .setParameter("fecha", fecha)
                    .setParameter("hora", hora);

            if (citaExcluir != null) {
                consulta.setParameter("citaExcluir", citaExcluir);
            }

            return consulta.getSingleResult() > 0;
        });
    }

    public Cita actualizar(Cita cita) {
        return ejecutarTransaccion(em -> {
            cita.setFechaActualizacion(Instant.now());
            return em.merge(cita);
        });
    }



    public Cita registrarSolicitud(Integer usuarioId, Integer autoSistemaId,
                                   Integer autoAdminId, LocalDate fecha,
                                   LocalTime hora, String comentario) {
        return registrarCita(usuarioId, autoSistemaId, autoAdminId, fecha, hora,
                comentario, null);
    }

    public Cita asignarCita(Integer usuarioId, Integer autoSistemaId,
                            Integer administradorId, LocalDate fecha,
                            LocalTime hora, String comentario) {
        if (administradorId == null) {
            throw new IllegalStateException("No hay un administrador activo.");
        }
        return registrarCita(usuarioId, autoSistemaId, administradorId,
                fecha, hora, comentario, administradorId);
    }

    private Cita registrarCita(Integer usuarioId, Integer autoSistemaId,
                               Integer autoAdminId, LocalDate fecha,
                               LocalTime hora, String comentario,
                               Integer administradorAsignador) {
        return ejecutarTransaccion(em -> {

            if (fecha == null || hora == null || fecha.isBefore(LocalDate.now())) {
                throw new IllegalStateException(
                        "La fecha y hora no son validas.");
            }

            Long conflictos = em.createQuery(
                            "SELECT COUNT(c) FROM Cita c " +
                                    "WHERE c.fecha = :fecha " +
                                    "AND c.hora = :hora " +
                                    "AND LOWER(c.estado) NOT IN " +
                                    "('rechazada', 'cancelada', 'completada')",
                            Long.class)
                    .setParameter("fecha", fecha)
                    .setParameter("hora", hora)
                    .getSingleResult();

            if (conflictos > 0) {
                throw new IllegalStateException(
                        "El horario seleccionado ya esta ocupado.");
            }

            Usuario usuario = em.find(Usuario.class, usuarioId);

            AutoId idAuto = new AutoId();
            idAuto.setIdAutoSistema(autoSistemaId);
            idAuto.setAdministradorIdAdministrador(autoAdminId);

            Auto auto = em.find(Auto.class, idAuto);

            if (usuario == null || auto == null) {
                throw new IllegalStateException(
                        "No se encontro el usuario o el automovil.");
            }

            if (auto.getEstado() == null ||
                    !auto.getEstado().name().equals("DISPONIBLE")) {
                throw new IllegalStateException(
                        "El automovil ya no esta disponible.");
            }

            Integer responsableId =
                    auto.getId().getAdministradorIdAdministrador();

            Administrador administrador =
                    em.find(Administrador.class, responsableId);

            if (administrador == null) {
                throw new IllegalStateException(
                        "No se encontro al administrador responsable del automovil.");
            }

            Cita cita = new Cita();

            cita.setUsuarioIdUsuario(usuario);
            cita.setAuto(auto);
            cita.setAdministradorIdAdministrador(administrador);
            cita.setFecha(fecha);
            cita.setHora(hora);
            cita.setEstado(administradorAsignador == null
                    ? "PENDIENTE" : "ESPERANDO_RESPUESTA");
            cita.setComentario(comentario);

            if (cita.getFechaCreacion() == null) {
                cita.setFechaCreacion(Instant.now());
            }
            cita.setFechaActualizacion(Instant.now());
            em.persist(cita);

            return cita;
        });
    }


    public void cambiarEstado(Integer id, String estado, String comentario) {

        ejecutarTransaccion(em -> {

            Cita cita = em.find(Cita.class, id);

            if (cita == null) {
                throw new IllegalStateException("No se encontró la cita.");
            }

            cita.setEstado(estado);
            cita.setFechaActualizacion(Instant.now());

            if (comentario != null) {
                cita.setComentario(comentario);
            }

            return null;
        });
    }

    public void cambiarEstadoCliente(
            Integer citaId,
            Integer usuarioId,
            String nuevoEstado,
            String comentario) {

        ejecutarTransaccion(em -> {

            Cita cita = em.find(Cita.class, citaId);

            if (cita == null) {
                throw new IllegalStateException(
                        "No se encontró la cita."
                );
            }

            // Comprobar que la cita pertenece al cliente.
            if (cita.getUsuarioIdUsuario() == null
                    || !cita.getUsuarioIdUsuario().getId().equals(usuarioId)) {

                throw new IllegalStateException(
                        "No tienes permiso para modificar esta cita."
                );
            }

            String estadoActual = cita.getEstado().toUpperCase(Locale.ROOT);

            boolean cambioPermitido = false;

            if ("CONFIRMADA".equals(nuevoEstado)
                    || "RECHAZADA".equals(nuevoEstado)) {

                cambioPermitido =
                        "ESPERANDO_RESPUESTA".equals(estadoActual);

            } else if ("CANCELADA".equals(nuevoEstado)) {

                cambioPermitido =
                        "PENDIENTE".equals(estadoActual)
                                || "CONFIRMADA".equals(estadoActual);
            }

            if (!cambioPermitido) {
                throw new IllegalStateException(
                        "No puedes realizar esta acción con el estado actual de la cita."
                );
            }

            cita.setEstado(nuevoEstado);
            cita.setFechaActualizacion(Instant.now());

            if (comentario != null) {
                cita.setComentario(comentario);
            }

            return null;
        });
    }


    public void cambiarEstadoAdministrador(
            Integer citaId,
            Integer administradorId,
            String nuevoEstado,
            String comentario) {

        ejecutarTransaccion(em -> {

            Cita cita = em.find(Cita.class, citaId);

            if (cita == null) {
                throw new IllegalStateException("No se encontró la cita.");
            }

            if (cita.getAdministradorIdAdministrador() == null
                    || !cita.getAdministradorIdAdministrador()
                    .getId().equals(administradorId)) {
                throw new IllegalStateException(
                        "No tienes permiso para modificar esta cita.");
            }

            String estadoActual = cita.getEstado().toUpperCase(Locale.ROOT);
            boolean permitido = false;

            if ("CONFIRMADA".equals(nuevoEstado)) {
                permitido = "PENDIENTE".equals(estadoActual);
            } else if ("ESPERANDO_RESPUESTA".equals(nuevoEstado)) {
                permitido = "PENDIENTE".equals(estadoActual);
            } else if ("CANCELADA".equals(nuevoEstado)) {
                permitido = "PENDIENTE".equals(estadoActual)
                        || "CONFIRMADA".equals(estadoActual)
                        || "ESPERANDO_RESPUESTA".equals(estadoActual);
            }

            if (!permitido) {
                throw new IllegalStateException(
                        "No puedes realizar esta acción con el estado actual de la cita.");
            }

            cita.setEstado(nuevoEstado);
            cita.setFechaActualizacion(Instant.now());

            if (comentario != null) {
                cita.setComentario(comentario);
            }

            return null;
        });
    }


    public void reprogramarAdministrador(
            Integer citaId,
            Integer administradorId,
            LocalDate fecha,
            LocalTime hora,
            String comentario) {

        ejecutarTransaccion(em -> {

            Cita cita = em.find(Cita.class, citaId);

            if (cita == null) {
                throw new IllegalStateException("No se encontró la cita.");
            }

            if (cita.getAdministradorIdAdministrador() == null
                    || !cita.getAdministradorIdAdministrador()
                    .getId().equals(administradorId)) {
                throw new IllegalStateException(
                        "No tienes permiso para modificar esta cita.");
            }

            String estadoActual = cita.getEstado().toUpperCase(Locale.ROOT);

            if (!"PENDIENTE".equals(estadoActual)
                    && !"CONFIRMADA".equals(estadoActual)
                    && !"ESPERANDO_RESPUESTA".equals(estadoActual)) {
                throw new IllegalStateException(
                        "No puedes reprogramar una cita con este estado.");
            }

            if (fecha == null || hora == null
                    || fecha.isBefore(LocalDate.now())) {
                throw new IllegalStateException(
                        "La fecha seleccionada no es válida.");
            }

            Long conflictos = em.createQuery(
                            "SELECT COUNT(c) FROM Cita c "
                                    + "WHERE c.fecha = :fecha "
                                    + "AND c.hora = :hora "
                                    + "AND c.id <> :citaId "
                                    + "AND LOWER(c.estado) NOT IN "
                                    + "('rechazada', 'cancelada', 'completada')",
                            Long.class)
                    .setParameter("fecha", fecha)
                    .setParameter("hora", hora)
                    .setParameter("citaId", citaId)
                    .getSingleResult();

            if (conflictos > 0) {
                throw new IllegalStateException(
                        "Ya existe otra cita en esa fecha y hora.");
            }

            cita.setFecha(fecha);
            cita.setHora(hora);
            cita.setEstado("ESPERANDO_RESPUESTA");
            cita.setFechaActualizacion(Instant.now());

            if (comentario != null && !comentario.trim().isEmpty()) {
                String anterior = cita.getComentario();
                String nuevo = anterior == null || anterior.isBlank()
                        ? comentario.trim()
                        : anterior + " | Reprogramacion: " + comentario.trim();
                if (nuevo.length() > 500) {
                    throw new IllegalStateException("El comentario supera los 500 caracteres.");
                }
                cita.setComentario(nuevo);
            }

            return null;
        });
    }


    public void eliminarCitaAdministrador(
            Integer citaId,
            Integer administradorId) {

        ejecutarTransaccion(em -> {

            Cita cita = em.find(Cita.class, citaId);

            if (cita == null) {
                throw new IllegalStateException(
                        "No se encontró la cita.");
            }

            if (cita.getAdministradorIdAdministrador() == null
                    || administradorId == null
                    || !administradorId.equals(
                    cita.getAdministradorIdAdministrador().getId())) {

                throw new IllegalStateException(
                        "No tienes permiso para eliminar esta cita.");
            }

            if (!"CANCELADA".equals(cita.getEstado())
                    && !"RECHAZADA".equals(cita.getEstado())) {

                throw new IllegalStateException(
                        "Solo puedes eliminar citas canceladas o rechazadas.");
            }

            em.remove(cita);

            return null;
        });
    }

}
