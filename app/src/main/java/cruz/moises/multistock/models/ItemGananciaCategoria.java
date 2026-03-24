package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;

public class ItemGananciaCategoria {
    @SerializedName("nombreCategoria") public String nombreCategoria;
    @SerializedName("totalVentas")     public double totalVentas;
    @SerializedName("costoTotal")      public double costoTotal;
    @SerializedName("ganancia")        public double ganancia;
}