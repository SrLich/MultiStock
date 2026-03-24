package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ReporteVentas {
    @SerializedName("totalVentas")      public double totalVentas;
    @SerializedName("numTransacciones") public int    numTransacciones;
    @SerializedName("ticketPromedio")   public double ticketPromedio;
    @SerializedName("unidadesVendidas") public int    unidadesVendidas;
    @SerializedName("topProductos")     public List<ItemReporte> topProductos;
    @SerializedName("ventasPorCategoria") public List<ItemCategoria> ventasPorCategoria;
    @SerializedName("ventasPorEmpleado")  public List<ItemEmpleado>  ventasPorEmpleado;
}