package es.ubu.lsi.model.catering;

import javax.persistence.*;

/**
 * Entidad que representa una compra de catering.
 * Tabla: COMPRA  —  PK compuesta: FECHA + CIF
 *
 * @author Maksim Pitinov
 */
@Entity
@Table(name = "COMPRA")
public class Compra {

    @EmbeddedId
    private CompraPK id;

    @Column(name = "PERSONAS")
    private int personas;

    @Column(name = "IMPORTE")
    private float importe;

    /** FK IDMENU -> MENU. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "IDMENU")
    private Menu menu;

    /**
     * FK CIF -> CLIENTE.
     * La columna CIF ya forma parte de la PK compuesta (CompraPK),
     * por eso se declara insertable=false/updatable=false para evitar
     * que Hibernate intente escribirla dos veces.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CIF", insertable = false, updatable = false)
    private Cliente cliente;

    /** Constructor vacío requerido por JPA. */
    public Compra() {}

    public CompraPK getId() { return id; }
    public void setId(CompraPK id) { this.id = id; }

    public int getPersonas() { return personas; }
    public void setPersonas(int personas) { this.personas = personas; }

    public float getImporte() { return importe; }
    public void setImporte(float importe) { this.importe = importe; }

    public Menu getMenu() { return menu; }
    public void setMenu(Menu menu) { this.menu = menu; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    @Override
    public String toString() {
        return "Compra [id=" + id
                + ", personas=" + personas
                + ", importe=" + importe
                + ", menu=" + menu
                + ", cliente=" + cliente + "]";
    }
}
