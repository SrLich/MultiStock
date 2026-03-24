package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;

public class MovimientoHistorial {

    @SerializedName("idMovimiento")
    public int idMovimiento;

    @SerializedName("folio")
    public String folio;

    @SerializedName("tipoMovimiento")
    public String tipoMovimiento;

    @SerializedName("fecha")
    public String fecha;

    @SerializedName("hora")
    public String hora;

    @SerializedName("cantidad")
    public int cantidad;

    @SerializedName("precioUnitario")
    public double precioUnitario;

    @SerializedName("precioCompra")
    public double precioCompra;

    @SerializedName("total")
    public double total;

    @SerializedName("stockAntes")
    public int stockAntes;

    @SerializedName("stockDespues")
    public int stockDespues;

    @SerializedName("stockMinimo")
    public int stockMinimo;

    @SerializedName("nombreProducto")
    public String nombreProducto;

    @SerializedName("sku")
    public String sku;

    @SerializedName("registradoPor")
    public String registradoPor;

    @SerializedName("notas")
    public String notas;

    @SerializedName("estado")
    public String estado;   // "completado" o "anulado"

    @SerializedName("proveedor")
    public String proveedor; // nombre del proveedor (solo entradas)
}
