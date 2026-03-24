package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;
public class ProveedorItem {
    @SerializedName("idProveedor")  public int    idProveedor;
    @SerializedName("nombre")       public String nombre;
    @SerializedName("correo")       public String correo;
    @SerializedName("telefono")     public String telefono;
    @SerializedName("totalCompras") public int    totalCompras;
}
