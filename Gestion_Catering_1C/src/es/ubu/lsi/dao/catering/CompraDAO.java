package es.ubu.lsi.dao.catering;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

import es.ubu.lsi.dao.JpaDAO;
import es.ubu.lsi.model.catering.Compra;
import es.ubu.lsi.model.catering.CompraPK;

/**
 * DAO para la entidad Compra.
 *
 * @author Maksim Pitinov
 */
public class CompraDAO extends JpaDAO<Compra, CompraPK> {

    public CompraDAO(EntityManager em) {
        super(em);
    }

    /**
     * Devuelve todas las compras.
     *
     * @return lista de todas las compras
     */
    @Override
    public List<Compra> findAll() {
        TypedQuery<Compra> q = entityManager.createQuery(
                "SELECT c FROM Compra c", Compra.class);
        return q.getResultList();
    }

    /**
     * Devuelve todas las compras de un cliente dado su CIF.
     *
     * @param cif cif del cliente
     * @return lista de compras del cliente
     */
    public List<Compra> findByCif(String cif) {
        return entityManager.createQuery(
                "SELECT c FROM Compra c WHERE c.id.cif = :cif", Compra.class)
                .setParameter("cif", cif)
                .getResultList();
    }

    /**
     * Actualiza el importe de todas las compras de un cliente como si su
     * descuento fuera 0, es decir: importe = personas * precio(menu).
     * Devuelve el importe extra que se descontó en total.
     *
     * @param cif      cif del cliente
     * @param descuento porcentaje de descuento que tenía aplicado (0-100)
     * @return importe total que se le quitó de más (suma de descuentos)
     */
    public float recalcularImporteSinDescuento(String cif, float descuento) {
        List<Compra> compras = findByCif(cif);
        float totalDiferencia = 0f;
        for (Compra c : compras) {
            float precioMenu = c.getMenu().getPrecio();
            int personas = c.getPersonas();
            float importeSinDescuento = personas * precioMenu;
            float importeActual = c.getImporte();
            totalDiferencia += (importeSinDescuento - importeActual);
            c.setImporte(importeSinDescuento);
        }
        return totalDiferencia;
    }
}
