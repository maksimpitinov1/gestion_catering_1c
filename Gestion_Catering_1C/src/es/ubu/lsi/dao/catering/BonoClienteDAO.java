package es.ubu.lsi.dao.catering;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

import es.ubu.lsi.dao.JpaDAO;
import es.ubu.lsi.model.catering.BonoCliente;

/**
 * DAO para la entidad BonoCliente.
 *
 * @author Maksim Pitinov
 */
public class BonoClienteDAO extends JpaDAO<BonoCliente, Long> {

    public BonoClienteDAO(EntityManager em) {
        super(em);
    }

    /**
     * Devuelve todos los bonos de cliente.
     *
     * @return lista de todos los bonos
     */
    @Override
    public List<BonoCliente> findAll() {
        TypedQuery<BonoCliente> q = entityManager.createQuery(
                "SELECT b FROM BonoCliente b", BonoCliente.class);
        return q.getResultList();
    }
}
