package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;

public class AlertaStock {

    @SerializedName("idProducto")
    public int idProducto;

    @SerializedName("nombreProducto")
    public String nombreProducto;

    @SerializedName("sku")
    public String sku;

    @SerializedName("cantidadActual")
    public int cantidadActual;

    @SerializedName("cantidadMinima")
    public int cantidadMinima;

    @SerializedName("nivelAlerta")
    public String nivelAlerta; // "bajo" | "critico" | "sin_stock"

    // Helpers
    public boolean esCritico() {
        return "critico".equals(nivelAlerta) || "sin_stock".equals(nivelAlerta);
    }

    public boolean esSinStock() {
        return "sin_stock".equals(nivelAlerta);
    }
}
