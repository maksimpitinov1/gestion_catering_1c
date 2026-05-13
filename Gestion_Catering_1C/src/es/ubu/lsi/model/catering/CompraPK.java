package es.ubu.lsi.model.catering;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Objects;
import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 * Clave primaria compuesta de Compra: FECHA + CIF.
 *
 * @author Maksim Pitinov
 */
@Embeddable
public class CompraPK implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "FECHA")
    private Timestamp fecha;

    @Column(name = "CIF", length = 10)
    private String cif;

    /** Constructor vacío requerido por JPA. */
    public CompraPK() {}

    public CompraPK(Timestamp fecha, String cif) {
        this.fecha = fecha;
        this.cif = cif;
    }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }

    public String getCif() { return cif; }
    public void setCif(String cif) { this.cif = cif; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CompraPK)) return false;
        CompraPK pk = (CompraPK) o;
        return Objects.equals(fecha, pk.fecha) && Objects.equals(cif, pk.cif);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fecha, cif);
    }

    @Override
    public String toString() {
        return "CompraPK [fecha=" + fecha + ", cif=" + cif + "]";
    }
}
