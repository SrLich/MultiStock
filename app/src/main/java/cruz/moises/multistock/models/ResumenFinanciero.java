package cruz.moises.multistock.models;
import com.google.gson.annotations.SerializedName;
public class ResumenFinanciero {
    @SerializedName("ingresos")    public double ingresos;
    @SerializedName("egresos")     public double egresos;
    @SerializedName("ganancia")    public double ganancia;
    @SerializedName("margen")      public double margen;
    @SerializedName("pctIngresos") public double pctIngresos;
    @SerializedName("pctEgresos")  public double pctEgresos;
    @SerializedName("pctGanancia") public double pctGanancia;
    @SerializedName("periodo")     public String periodo;
}
