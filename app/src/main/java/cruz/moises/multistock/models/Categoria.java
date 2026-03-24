package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;

public class Categoria {

    @SerializedName("idCategoria")
    public int idCategoria;

    @SerializedName("nombre")
    public String nombre;

    // Para Spinner: muestra el nombre directamente
    @Override
    public String toString() { return nombre; }

    @com.google.gson.annotations.SerializedName("totalProductos")
    public int totalProductos;
}
