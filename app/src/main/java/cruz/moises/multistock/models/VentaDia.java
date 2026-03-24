package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;
public class VentaDia {
    @SerializedName("fecha")               public String fecha;
    @SerializedName("total")               public double total;
    @SerializedName("cantidadMovimientos") public int    cantidadMovimientos;
}
