package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;
public class ReporteInventario {
    @SerializedName("totalProductos")    public int    totalProductos;
    @SerializedName("valorInventario")   public double valorInventario;
    @SerializedName("productosNormal")   public int    productosNormal;
    @SerializedName("productosBajo")     public int    productosBajo;
    @SerializedName("productosCritico")  public int    productosCritico;
    @SerializedName("productosSinStock") public int    productosSinStock;
    @SerializedName("stockBajo")         public List<ItemStock>   stockBajo;
    @SerializedName("mayorRotacion")     public List<ItemReporte> mayorRotacion;
    @SerializedName("menorRotacion")     public List<ItemSinVentas> menorRotacion;
}