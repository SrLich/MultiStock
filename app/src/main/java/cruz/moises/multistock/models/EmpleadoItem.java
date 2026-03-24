package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;
public class EmpleadoItem {
    @SerializedName("idUsuario")        public int    idUsuario;
    @SerializedName("nombre")           public String nombre;
    @SerializedName("correo")           public String correo;
    @SerializedName("telefono")         public String telefono;
    @SerializedName("rol")              public String rol;
    @SerializedName("fechaRegistro")    public String fechaRegistro;
    @SerializedName("totalMovimientos") public int    totalMovimientos;
}
