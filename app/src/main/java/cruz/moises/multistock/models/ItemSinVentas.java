package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;

public class ItemSinVentas {
    @SerializedName("nombreProducto") public String nombreProducto;
    @SerializedName("ultimaVenta")    public String ultimaVenta;
}