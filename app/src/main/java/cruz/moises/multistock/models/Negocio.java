package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;

/**
 * Modelo de Negocio
 * NOTA: La API devuelve "codigoUnico" en camelCase,
 * por eso se agrega @SerializedName para mapear ambas variantes.
 */
public class Negocio {
    @SerializedName("idNegocio")
    public int id_negocio;
    public String nombre;
    public String tipo;
    public String email_negocio;
    public String telefono_negocio;
    public String direccion;
    public String fecha_registro;
    public String rfc;

    // La API devuelve este campo como "codigoUnico" (camelCase)
    @SerializedName("codigoUnico")
    public String codigoUnico;

    // Alias snake_case por si la API cambia en el futuro
    @SerializedName("codigo_unico")
    public String codigo_unico;

    // Constructor vacío
    public Negocio() {
    }

    // Constructor completo
    public Negocio(int id_negocio, String nombre, String tipo, String email_negocio,
                   String telefono_negocio, String direccion, String fecha_registro,
                   String codigoUnico, String rfc) {
        this.id_negocio = id_negocio;
        this.nombre = nombre;
        this.tipo = tipo;
        this.email_negocio = email_negocio;
        this.telefono_negocio = telefono_negocio;
        this.direccion = direccion;
        this.fecha_registro = fecha_registro;
        this.codigoUnico = codigoUnico;
        this.rfc = rfc;
    }

    /**
     * Devuelve el código único sin importar qué campo usó la API.
     */
    public String getCodigoUnico() {
        return codigoUnico != null ? codigoUnico : (codigo_unico != null ? codigo_unico : "");
    }

    public String getTipoFormateado() {
        if (tipo == null) return "Otro";
        switch (tipo.toLowerCase()) {
            case "abarrotes":   return "Abarrotes";
            case "joyeria":     return "Joyería";
            case "ferreteria":  return "Ferretería";
            case "papeleria":   return "Papelería";
            case "ropa":        return "Ropa";
            case "tecnologia":  return "Tecnología";
            default:            return "Otro";
        }
    }
}
