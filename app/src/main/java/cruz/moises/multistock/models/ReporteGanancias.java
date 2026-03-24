package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;
public class ReporteGanancias {
    @SerializedName("ingresos")     public double ingresos;
    @SerializedName("costos")       public double costos;
    @SerializedName("ganancia")     public double ganancia;
    @SerializedName("margenPct")    public double margenPct;
    @SerializedName("masRentables") public List<ItemRentable>  masRentables;
    @SerializedName("porCategoria") public List<ItemGananciaCategoria> porCategoria;
}