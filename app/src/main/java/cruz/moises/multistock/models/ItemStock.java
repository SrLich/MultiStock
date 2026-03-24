package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;

public class ItemStock {
    @SerializedName("idProducto")     public int    idProducto;
    @SerializedName("nombreProducto") public String nombreProducto;
    @SerializedName("sku")            public String sku;
    @SerializedName("cantidadActual") public int    cantidadActual;
    @SerializedName("cantidadMinima") public int    cantidadMinima;
    @SerializedName("estado")         public String estado;
}