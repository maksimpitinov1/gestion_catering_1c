package es.ubu.lsi.dao.catering;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

import es.ubu.lsi.dao.JpaDAO;
import es.ubu.lsi.model.catering.Cliente;

/**
 * DAO para la entidad Cliente.
 *
 * @author Maksim Pitinov
 */
public class ClienteDAO extends JpaDAO<Cliente, String> {

    public ClienteDAO(EntityManager em) {
        super(em);
    }

    /**
     * Devuelve todos los clientes.
     *
     * @return lista de todos los clientes
     */
    @Override
    public List<Cliente> findAll() {
        TypedQuery<Cliente> q = entityManager.createQuery(
                "SELECT c FROM Cliente c", Cliente.class);
        return q.getResultList();
    }

    /**
     * Busca un cliente por CIF junto con su bono (JOIN FETCH para evitar N+1).
     *
     * @param cif cif del cliente
     * @return cliente con bonoCliente cargado, o null si no existe
     */
    public Cliente findByIdWithBono(String cif) {
        List<Cliente> result = entityManager.createQuery(
                "SELECT c FROM Cliente c LEFT JOIN FETCH c.bonoCliente WHERE c.cif = :cif",
                Cliente.class)
                .setParameter("cif", cif)
                .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    /**
     * Busca un cliente con sus compras cargadas.
     *
     * @param cif cif del cliente
     * @return cliente con compras, o null si no existe
     */
    public Cliente findByIdWithCompras(String cif) {
        List<Cliente> result = entityManager.createQuery(
                "SELECT c FROM Cliente c LEFT JOIN FETCH c.compras WHERE c.cif = :cif",
                Cliente.class)
                .setParameter("cif", cif)
                .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }
}
