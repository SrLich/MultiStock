package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;

public class ItemProveedor {
    @SerializedName("nombreProveedor") public String nombreProveedor;
    @SerializedName("numCompras")      public int    numCompras;
    @SerializedName("totalComprado")   public double totalComprado;
}