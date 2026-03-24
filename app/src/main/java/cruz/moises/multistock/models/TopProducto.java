package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;
public class TopProducto {
    @SerializedName("nombreProducto")  public String nombreProducto;
    @SerializedName("cantidadVendida") public int    cantidadVendida;
    @SerializedName("totalVentas")     public double totalVentas;
    @SerializedName("porcentaje")      public double porcentaje;
}
