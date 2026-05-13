package es.ubu.lsi.dao.catering;

import java.util.List;
import javax.persistence.EntityGraph;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

import es.ubu.lsi.dao.JpaDAO;
import es.ubu.lsi.model.catering.Menu;

/**
 * DAO para la entidad Menu.
 *
 * @author Maksim Pitinov
 */
public class MenuDAO extends JpaDAO<Menu, Long> {

    public MenuDAO(EntityManager em) {
        super(em);
    }

    /**
     * Devuelve todos los menús (sin cargar asociaciones).
     *
     * @return lista de todos los menús
     */
    @Override
    public List<Menu> findAll() {
        TypedQuery<Menu> q = entityManager.createQuery(
                "SELECT m FROM Menu m", Menu.class);
        return q.getResultList();
    }

    /**
     * Devuelve el menú con el idMenu indicado, cargando también sus compras
     * y los clientes de cada compra mediante el grafo de entidades definido
     * en {@link Menu} ("Menu.conComprasYClientes").
     *
     * @param idMenu identificador del menú
     * @return lista con el menú encontrado (0 o 1 elementos)
     */
    public List<Menu> findByIdConGrafo(long idMenu) {
        EntityGraph<?> graph = entityManager.getEntityGraph("Menu.conComprasYClientes");
        TypedQuery<Menu> q = entityManager.createQuery(
                "SELECT m FROM Menu m WHERE m.idMenu = :idMenu", Menu.class)
                .setParameter("idMenu", idMenu)
                .setHint("javax.persistence.fetchgraph", graph);
        return q.getResultList();
    }
}
