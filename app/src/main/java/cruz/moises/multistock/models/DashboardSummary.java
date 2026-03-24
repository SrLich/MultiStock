package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;

public class DashboardSummary {

    @SerializedName("totalProductos")
    public int totalProductos;

    @SerializedName("productosStockBajo")
    public int productosStockBajo;

    @SerializedName("ventasHoy")
    public double ventasHoy;

    @SerializedName("totalEmpleados")
    public int totalEmpleados;

    @SerializedName("valorInventario")
    public double valorInventario;
}
