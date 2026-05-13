package es.ubu.lsi.model.catering;

import java.util.Set;
import javax.persistence.*;

/**
 * Entidad que representa un cliente del catering.
 * Tabla: CLIENTE
 *
 * @author Maksim Pitinov
 */
@Entity
@Table(name = "CLIENTE")
public class Cliente {

    @Id
    @Column(name = "CIF", length = 10)
    private String cif;

    @Column(name = "DESCRIPCION", length = 100)
    private String descripcion;

    @Embedded
    private DireccionPostal direccionPostal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "IDBONOCLIENTE")
    private BonoCliente bonoCliente;

    @OneToMany(mappedBy = "cliente", fetch = FetchType.LAZY)
    private Set<Compra> compras;

    /** Constructor vacío requerido por JPA. */
    public Cliente() {}

    public String getCif() { return cif; }
    public void setCif(String cif) { this.cif = cif; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public DireccionPostal getDireccionPostal() { return direccionPostal; }
    public void setDireccionPostal(DireccionPostal dp) { this.direccionPostal = dp; }

    public BonoCliente getBonoCliente() { return bonoCliente; }
    public void setBonoCliente(BonoCliente bc) { this.bonoCliente = bc; }

    public Set<Compra> getCompras() { return compras; }
    public void setCompras(Set<Compra> compras) { this.compras = compras; }

    @Override
    public String toString() {
        return "Cliente [cif=" + cif
                + ", descripcion=" + descripcion
                + ", direccionPostal=" + direccionPostal + "]";
    }
}
