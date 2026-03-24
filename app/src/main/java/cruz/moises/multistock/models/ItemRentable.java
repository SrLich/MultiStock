package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;

public class ItemRentable {
    @SerializedName("nombreProducto") public String nombreProducto;
    @SerializedName("totalVentas")    public double totalVentas;
    @SerializedName("costoTotal")     public double costoTotal;
    @SerializedName("ganancia")       public double ganancia;
    @SerializedName("margenPct")      public double margenPct;
}