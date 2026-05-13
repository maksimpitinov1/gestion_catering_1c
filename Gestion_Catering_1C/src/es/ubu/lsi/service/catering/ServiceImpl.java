package es.ubu.lsi.service.catering;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.ubu.lsi.dao.catering.ClienteDAO;
import es.ubu.lsi.dao.catering.CompraDAO;
import es.ubu.lsi.dao.catering.MenuDAO;
import es.ubu.lsi.model.catering.Cliente;
import es.ubu.lsi.model.catering.Compra;
import es.ubu.lsi.model.catering.CompraPK;
import es.ubu.lsi.model.catering.Menu;
import es.ubu.lsi.service.PersistenceException;
import es.ubu.lsi.service.PersistenceService;

/**
 * Implementación del servicio de gestión de catering con JPA.
 *
 * @author Maksim Pitinov
 */
public class ServiceImpl extends PersistenceService implements Service {

    /** Logger. */
    private static final Logger logger = LoggerFactory.getLogger(ServiceImpl.class);

    // -----------------------------------------------------------------------
    // 1. insertarCompra
    // -----------------------------------------------------------------------

    /**
     * Inserta una nueva compra asociada a un menú y a un cliente.
     *
     * <p>Validaciones previas (en este orden):
     * <ol>
     *   <li>fecha no nula</li>
     *   <li>personas > 0</li>
     *   <li>cliente existe en BD</li>
     *   <li>menú existe en BD</li>
     *   <li>compra (fecha+cif) no duplicada</li>
     *   <li>importe calculado > 0</li>
     * </ol>
     *
     * @param fecha    fecha de la compra
     * @param cif      CIF del cliente
     * @param idMenu   id del menú
     * @param personas número de personas (debe ser > 0)
     * @throws PersistenceException si falla alguna validación o la persistencia
     */
    @Override
    public void insertarCompra(Date fecha, String cif, long idMenu, long personas)
            throws PersistenceException {

        EntityManager em = null;
        try {
            em = createSession();
            beginTransaction(em);

            // --- Validación: fecha no nula ---
            if (fecha == null) {
                throw new IncidentException("fecha pasada por parámetro nula",
                        IncidentError.ERROR_IN_DATE);
            }

            // --- Validación: personas > 0 ---
            if (personas <= 0) {
                throw new IncidentException(IncidentError.NEGATIVE_OR_ZERO_PEOPLE);
            }

            // --- Validación: cliente existe ---
            ClienteDAO clienteDAO = new ClienteDAO(em);
            Cliente cliente = clienteDAO.findByIdWithBono(cif);
            if (cliente == null) {
                throw new IncidentException(IncidentError.NOT_EXISTS_CLIENT);
            }

            // --- Validación: menú existe ---
            MenuDAO menuDAO = new MenuDAO(em);
            Menu menu = menuDAO.findById(idMenu);
            if (menu == null) {
                throw new IncidentException(IncidentError.NOT_EXISTS_MENU);
            }

            // --- Validación: compra duplicada (misma fecha + cif) ---
            Timestamp ts = new Timestamp(fecha.getTime());
            CompraPK pk = new CompraPK(ts, cif);
            CompraDAO compraDAO = new CompraDAO(em);
            Compra existente = compraDAO.findById(pk);
            if (existente != null) {
                throw new IncidentException(IncidentError.EXISTS_PURCHASE);
            }

            // --- Cálculo del importe ---
            float descuento = cliente.getBonoCliente() != null
                    ? cliente.getBonoCliente().getDescuento()
                    : 0f;
            float precioMenu = menu.getPrecio();
            float bruto = personas * precioMenu;
            float importe = bruto - (bruto * descuento / 100f);

            // --- Validación: importe > 0 ---
            if (importe <= 0) {
                throw new IncidentException(IncidentError.NEGATIVE_OR_ZERO_IMPORT);
            }

            // --- Persistencia ---
            Compra compra = new Compra();
            compra.setId(pk);
            compra.setPersonas((int) personas);
            compra.setImporte(importe);
            compra.setMenu(menu);
            compraDAO.persist(compra);

            commitTransaction(em);

        } catch (IncidentException ex) {
            if (em != null) rollbackTransaction(em);
            logger.error("Error de transacción clasificado: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            if (em != null) rollbackTransaction(em);
            logger.error("Error grave en insertarCompra: {}", ex.getMessage());
            throw new PersistenceException("Error grave en insertarCompra", ex);
        } finally {
            if (em != null && em.isOpen()) close(em);
        }
    }

    // -----------------------------------------------------------------------
    // 2. quitarDescuento
    // -----------------------------------------------------------------------

    /**
     * Actualiza todas las compras del cliente indicado como si su descuento
     * fuera 0, y devuelve el importe total que se había descontado de más.
     *
     * @param cif CIF del cliente
     * @return importe extra que se le aplicó por el descuento (diferencia total)
     * @throws PersistenceException si el cliente no existe o se produce otro error
     */
    @Override
    public float quitarDescuento(String cif) throws PersistenceException {

        EntityManager em = null;
        try {
            em = createSession();
            beginTransaction(em);

            // --- Validación: cliente existe ---
            ClienteDAO clienteDAO = new ClienteDAO(em);
            Cliente cliente = clienteDAO.findById(cif);
            if (cliente == null) {
                throw new IncidentException(IncidentError.NOT_EXISTS_CLIENT);
            }

            // --- Recalcular importes sin descuento ---
            CompraDAO compraDAO = new CompraDAO(em);
            float totalDiferencia = compraDAO.recalcularImporteSinDescuento(cif,
                    cliente.getBonoCliente() != null
                            ? cliente.getBonoCliente().getDescuento()
                            : 0f);

            commitTransaction(em);
            return totalDiferencia;

        } catch (IncidentException ex) {
            if (em != null) rollbackTransaction(em);
            logger.error("Error de transacción clasificado: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            if (em != null) rollbackTransaction(em);
            logger.error("Error grave en quitarDescuento: {}", ex.getMessage());
            throw new PersistenceException("Error grave en quitarDescuento", ex);
        } finally {
            if (em != null && em.isOpen()) close(em);
        }
    }

    // -----------------------------------------------------------------------
    // 3. consultarMenu
    // -----------------------------------------------------------------------

    /**
     * Devuelve la lista de menús cuyo idMenu coincide con el parámetro,
     * cargando de forma completa las compras y clientes asociados mediante
     * el grafo de entidades "Menu.conComprasYClientes".
     *
     * @param idMenu identificador del menú a consultar
     * @return lista con el menú encontrado (un único elemento)
     * @throws PersistenceException si el menú no existe o se produce otro error
     */
    @Override
    public List<Menu> consultarMenu(long idMenu) throws PersistenceException {

        EntityManager em = null;
        try {
            em = createSession();
            beginTransaction(em);

            MenuDAO menuDAO = new MenuDAO(em);
            List<Menu> menus = menuDAO.findByIdConGrafo(idMenu);

            if (menus == null || menus.isEmpty()) {
                throw new IncidentException(IncidentError.NOT_EXISTS_MENU);
            }

            commitTransaction(em);
            return menus;

        } catch (IncidentException ex) {
            if (em != null) rollbackTransaction(em);
            logger.error("Error de transacción clasificado: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            if (em != null) rollbackTransaction(em);
            logger.error("Error grave en consultarMenu: {}", ex.getMessage());
            throw new PersistenceException("Error grave en consultarMenu", ex);
        } finally {
            if (em != null && em.isOpen()) close(em);
        }
    }
}
