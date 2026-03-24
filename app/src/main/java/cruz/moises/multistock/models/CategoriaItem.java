package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;
public class CategoriaItem {
    @SerializedName("idCategoria")    public int    idCategoria;
    @SerializedName("nombre")         public String nombre;
    @SerializedName("totalProductos") public int    totalProductos;
}
