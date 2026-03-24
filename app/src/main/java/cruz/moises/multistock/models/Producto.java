package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;

public class Producto {

    @SerializedName("idProducto")
    public int idProducto;

    @SerializedName("nombre")
    public String nombre;

    @SerializedName("sku")
    public String sku;

    @SerializedName("descripcion")
    public String descripcion;

    @SerializedName("precioCompra")
    public double precioCompra;

    @SerializedName("precioVenta")
    public double precioVenta;

    @SerializedName("unidadMedida")
    public String unidadMedida;

    @SerializedName("marca")
    public String marca;

    @SerializedName("nombreCategoria")
    public String nombreCategoria;

    @SerializedName("cantidadActual")
    public int cantidadActual;

    @SerializedName("cantidadMinima")
    public int cantidadMinima;

    @SerializedName("estadoStock")
    public String estadoStock; // "normal" | "bajo" | "critico" | "sin_stock"

    @SerializedName("idCategoria")
    public int idCategoria;

    // ── Helpers ────────────────────────────────────────────────────────
    public boolean esStockNormal()   { return "normal".equals(estadoStock); }
    public boolean esStockBajo()     { return "bajo".equals(estadoStock); }
    public boolean esStockCritico()  { return "critico".equals(estadoStock); }
    public boolean esSinStock()      { return "sin_stock".equals(estadoStock); }

    public boolean tieneSuficienteStock(int cantidad) {
        return cantidadActual >= cantidad;
    }
}
