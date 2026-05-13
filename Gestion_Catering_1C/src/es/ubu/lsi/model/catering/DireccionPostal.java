package es.ubu.lsi.model.catering;

import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 * Tipo embebido que agrupa los campos de dirección postal de un cliente.
 *
 * @author Maksim Pitinov
 */
@Embeddable
public class DireccionPostal {

    @Column(name = "DIRECCION")
    private String direccion;

    @Column(name = "CP")
    private String codigoPostal;

    @Column(name = "CIUDAD")
    private String ciudad;

    /** Constructor vacío requerido por JPA. */
    public DireccionPostal() {}

    public DireccionPostal(String direccion, String codigoPostal, String ciudad) {
        this.direccion = direccion;
        this.codigoPostal = codigoPostal;
        this.ciudad = ciudad;
    }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCodigoPostal() { return codigoPostal; }
    public void setCodigoPostal(String codigoPostal) { this.codigoPostal = codigoPostal; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    @Override
    public String toString() {
        return "DireccionPostal [direccion=" + direccion
                + ", codigoPostal=" + codigoPostal
                + ", ciudad=" + ciudad + "]";
    }
}
