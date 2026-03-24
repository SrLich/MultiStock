package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;

public class ItemEmpleado {
    @SerializedName("nombreEmpleado") public String nombreEmpleado;
    @SerializedName("cantidadVentas") public int    cantidadVentas;
    @SerializedName("totalVentas")    public double totalVentas;
}