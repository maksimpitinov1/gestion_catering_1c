package es.ubu.lsi.model.catering;

import java.util.Set;
import javax.persistence.*;

/**
 * Entidad que representa un menú del catering.
 * Tabla: MENU
 *
 * El grafo "Menu.conComprasYClientes" carga de forma EAGER las compras
 * y, dentro de cada compra, el cliente asociado.
 *
 * @author Maksim Pitinov
 */
@Entity
@Table(name = "MENU")
@NamedEntityGraph(
    name = "Menu.conComprasYClientes",
    attributeNodes = {
        @NamedAttributeNode(value = "compras", subgraph = "compras.cliente")
    },
    subgraphs = {
        @NamedSubgraph(
            name  = "compras.cliente",
            attributeNodes = { @NamedAttributeNode("cliente") }
        )
    }
)
public class Menu {

    @Id
    @Column(name = "IDMENU")
    private Long idMenu;

    @Column(name = "DESCRIPCION", length = 30)
    private String descripcion;

    @Column(name = "PRECIO")
    private float precio;

    @OneToMany(mappedBy = "menu", fetch = FetchType.LAZY)
    private Set<Compra> compras;

    /** Constructor vacío requerido por JPA. */
    public Menu() {}

    public Long getIdMenu() { return idMenu; }
    public void setIdMenu(Long idMenu) { this.idMenu = idMenu; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public float getPrecio() { return precio; }
    public void setPrecio(float precio) { this.precio = precio; }

    public Set<Compra> getCompras() { return compras; }
    public void setCompras(Set<Compra> compras) { this.compras = compras; }

    @Override
    public String toString() {
        return "Menu [idMenu=" + idMenu
                + ", descripcion=" + descripcion
                + ", precio=" + precio + "]";
    }
}
