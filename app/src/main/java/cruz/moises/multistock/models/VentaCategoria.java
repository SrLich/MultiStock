package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;
public class VentaCategoria {
    @SerializedName("nombreCategoria") public String nombreCategoria;
    @SerializedName("cantidadVentas")  public int    cantidadVentas;
    @SerializedName("totalVentas")     public double totalVentas;
}
