package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;

public class MovimientoReciente {

    @SerializedName("idMovimiento")
    public int idMovimiento;

    @SerializedName("folio")
    public String folio;

    @SerializedName("tipoMovimiento")
    public String tipoMovimiento; // "entrada" | "salida"

    @SerializedName("fecha")
    public String fecha;

    @SerializedName("hora")
    public String hora;

    @SerializedName("cantidad")
    public int cantidad;

    @SerializedName("precioUnitario")
    public double precioUnitario;

    @SerializedName("total")
    public double total;

    @SerializedName("nombreProducto")
    public String nombreProducto;

    @SerializedName("nombreUsuario")
    public String nombreUsuario;

    public boolean esEntrada() {
        return "entrada".equals(tipoMovimiento);
    }
}
