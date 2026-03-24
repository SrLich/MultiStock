package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;
public class ReporteCompras {
    @SerializedName("totalInvertido")    public double totalInvertido;
    @SerializedName("numCompras")        public int    numCompras;
    @SerializedName("compraPromedio")    public double compraPromedio;
    @SerializedName("unidadesCompradas") public int    unidadesCompradas;
    @SerializedName("porProveedor")      public List<ItemProveedor> porProveedor;
    @SerializedName("masComprados")      public List<ItemReporte>   masComprados;
}