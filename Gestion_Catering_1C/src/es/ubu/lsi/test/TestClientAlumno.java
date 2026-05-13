package es.ubu.lsi.test;

import java.text.SimpleDateFormat;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.ubu.lsi.model.catering.Menu;
import es.ubu.lsi.service.PersistenceException;
import es.ubu.lsi.service.catering.IncidentError;
import es.ubu.lsi.service.catering.IncidentException;
import es.ubu.lsi.service.catering.Service;
import es.ubu.lsi.service.catering.ServiceImpl;
import es.ubu.lsi.test.util.ExecuteScript;

/**
 * Tests adicionales del alumno para la gestión de catering.
 * Extienden los tests de {@link TestClient} con casos de prueba extra.
 *
 * @author Maksim Pitinov
 */
public class TestClientAlumno {

    /** Logger. */
    private static final Logger logger = LoggerFactory.getLogger(TestClientAlumno.class);

    /** Path del script SQL. */
    private static final String SCRIPT_PATH = "sql/";

    /** Formato de fecha. */
    private static SimpleDateFormat dateformat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    /**
     * Main: ejecuta todos los tests adicionales.
     *
     * @param args argumentos (no usados)
     */
    public static void main(String[] args) {
        try {
            System.out.println("=== Tests adicionales del alumno ===");
            TestClient.init();
            ExecuteScript.run(SCRIPT_PATH + "script.sql");

            Service service = new ServiceImpl();

            testInsertarCompraConCifNulo(service);
            testInsertarCompraPersonasNegativas(service);
            testInsertarCompraPersonasCero(service);
            testQuitarDescuentoClienteSinDescuento(service);
            testConsultarMenuTodosLosMenus(service);
            testInsertarYConsultarMenuConGrafo(service);

            System.out.println("=== FIN tests adicionales ===");
        } catch (Exception e) {
            logger.error("Error grave en tests adicionales: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    // -----------------------------------------------------------------------
    // Tests adicionales insertarCompra
    // -----------------------------------------------------------------------

    /**
     * Intenta insertar compra con CIF nulo — debe detectar cliente inexistente.
     */
    private static void testInsertarCompraConCifNulo(Service service) {
        try {
            System.out.println("--- Test: insertarCompra con CIF nulo ---");
            service.insertarCompra(dateformat.parse("10/10/2025 10:00"), null, 1, 10);
            System.out.println("\tERROR: no lanzó excepción con CIF nulo");
        } catch (IncidentException ex) {
            if (ex.getError() == IncidentError.NOT_EXISTS_CLIENT) {
                System.out.println("\tOK detecta correctamente CIF nulo -> cliente inexistente");
            } else {
                System.out.println("\tERROR error diferente al esperado: " + ex.getError());
            }
        } catch (Exception ex) {
            System.out.println("\tERROR inesperado: " + ex.getMessage());
        }
    }

    /**
     * Intenta insertar compra con personas negativas (-5).
     */
    private static void testInsertarCompraPersonasNegativas(Service service) {
        try {
            System.out.println("--- Test: insertarCompra con personas negativas (-5) ---");
            service.insertarCompra(dateformat.parse("10/10/2025 10:00"), "B10000000", 1, -5);
            System.out.println("\tERROR: no lanzó excepción con personas negativas");
        } catch (IncidentException ex) {
            if (ex.getError() == IncidentError.NEGATIVE_OR_ZERO_PEOPLE) {
                System.out.println("\tOK detecta correctamente personas negativas");
            } else {
                System.out.println("\tERROR error diferente al esperado: " + ex.getError());
            }
        } catch (Exception ex) {
            System.out.println("\tERROR inesperado: " + ex.getMessage());
        }
    }

    /**
     * Intenta insertar compra con personas = 0.
     */
    private static void testInsertarCompraPersonasCero(Service service) {
        try {
            System.out.println("--- Test: insertarCompra con personas = 0 ---");
            service.insertarCompra(dateformat.parse("11/10/2025 10:00"), "B10000000", 1, 0);
            System.out.println("\tERROR: no lanzó excepción con personas = 0");
        } catch (IncidentException ex) {
            if (ex.getError() == IncidentError.NEGATIVE_OR_ZERO_PEOPLE) {
                System.out.println("\tOK detecta correctamente personas = 0");
            } else {
                System.out.println("\tERROR error diferente al esperado: " + ex.getError());
            }
        } catch (Exception ex) {
            System.out.println("\tERROR inesperado: " + ex.getMessage());
        }
    }

    // -----------------------------------------------------------------------
    // Tests adicionales quitarDescuento
    // -----------------------------------------------------------------------

    /**
     * Quita descuento a cliente B10000000 que ya tiene descuento = 0 (BONO 1).
     * El importe devuelto debe ser 0 (no se aplicó descuento).
     */
    private static void testQuitarDescuentoClienteSinDescuento(Service service) {
        try {
            System.out.println("--- Test: quitarDescuento a cliente sin descuento (B10000000, bono 0%) ---");
            float devuelto = service.quitarDescuento("B10000000");
            if (Math.abs(devuelto) < 0.01f) {
                System.out.println("\tOK importe devuelto es 0 (sin descuento previo): " + devuelto);
            } else {
                System.out.println("\tERROR importe devuelto incorrecto: " + devuelto + " (esperado ~0)");
            }
        } catch (PersistenceException ex) {
            System.out.println("\tERROR inesperado: " + ex.getMessage());
        }
    }

    // -----------------------------------------------------------------------
    // Tests adicionales consultarMenu
    // -----------------------------------------------------------------------

    /**
     * Consulta un menú existente (idMenu=2) y verifica que se obtiene correctamente.
     */
    private static void testConsultarMenuTodosLosMenus(Service service) {
        try {
            System.out.println("--- Test: consultarMenu con idMenu existente (2) ---");
            List<Menu> menus = service.consultarMenu(2);
            if (menus != null && !menus.isEmpty()) {
                System.out.println("\tOK menú encontrado: " + menus.get(0).getDescripcion());
            } else {
                System.out.println("\tERROR lista vacía o nula para idMenu=2");
            }
        } catch (PersistenceException ex) {
            System.out.println("\tERROR inesperado: " + ex.getMessage());
        }
    }

    /**
     * Inserta una compra válida y luego la consulta a través del grafo de entidades
     * para verificar que el grafo carga compras y clientes correctamente.
     */
    private static void testInsertarYConsultarMenuConGrafo(Service service) {
        try {
            System.out.println("--- Test: insertarCompra y luego consultarMenu con grafo ---");
            // Insertar una compra para menú 2
            service.insertarCompra(dateformat.parse("01/01/2030 09:00"), "B10000000", 2, 10);
            System.out.println("\tCompra insertada correctamente");

            // Consultar menú 2 con grafo completo
            List<Menu> menus = service.consultarMenu(2);
            if (menus == null || menus.isEmpty()) {
                System.out.println("\tERROR no se obtuvo el menú 2");
                return;
            }
            Menu menu = menus.get(0);
            boolean compraEncontrada = menu.getCompras().stream()
                    .anyMatch(c -> "B10000000".equals(c.getId().getCif()));
            if (compraEncontrada) {
                System.out.println("\tOK grafo carga correctamente: compra de B10000000 encontrada en menu 2");
            } else {
                System.out.println("\tERROR compra no encontrada en el grafo del menú 2");
            }
        } catch (Exception ex) {
            System.out.println("\tERROR inesperado: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
