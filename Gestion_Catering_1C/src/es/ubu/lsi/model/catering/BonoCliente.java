package es.ubu.lsi.model.catering;

import java.util.Set;
import javax.persistence.*;

/**
 * Entidad que representa un bono de descuento para clientes.
 * Tabla: BONOCLIENTE
 *
 * @author Maksim Pitinov
 */
@Entity
@Table(name = "BONOCLIENTE")
public class BonoCliente {

    @Id
    @Column(name = "IDBONOCLIENTE")
    private Long idBonoCliente;

    @Column(name = "BONO", length = 50)
    private String bono;

    @Column(name = "DESCUENTO")
    private float descuento;

    @OneToMany(mappedBy = "bonoCliente", fetch = FetchType.LAZY)
    private Set<Cliente> clientes;

    /** Constructor vacío requerido por JPA. */
    public BonoCliente() {}

    public Long getIdBonoCliente() { return idBonoCliente; }
    public void setIdBonoCliente(Long idBonoCliente) { this.idBonoCliente = idBonoCliente; }

    public String getBono() { return bono; }
    public void setBono(String bono) { this.bono = bono; }

    public float getDescuento() { return descuento; }
    public void setDescuento(float descuento) { this.descuento = descuento; }

    public Set<Cliente> getClientes() { return clientes; }
    public void setClientes(Set<Cliente> clientes) { this.clientes = clientes; }

    @Override
    public String toString() {
        return "BonoCliente [idBonoCliente=" + idBonoCliente
                + ", bono=" + bono
                + ", descuento=" + descuento + "]";
    }
}
