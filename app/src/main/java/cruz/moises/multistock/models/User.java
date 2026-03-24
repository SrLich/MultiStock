package cruz.moises.multistock.models;

import com.google.gson.annotations.SerializedName;

/**
 * Modelo de Usuario
 */
public class User {
    @SerializedName("idUsuario")
    public int id_usuario;
    public String nombre;
    public String correo;
    public String password;
    public String rol;
    public String telefono;
    public int id_negocio;
    public boolean activo;
    public String fecha_registro;
    

    public User() {
    }
    
    // Constructor completo
    public User(int id_usuario, String nombre, String correo, String password, 
                String rol, String telefono, int id_negocio, boolean activo, 
                String fecha_registro) {
        this.id_usuario = id_usuario;
        this.nombre = nombre;
        this.correo = correo;
        this.password = password;
        this.rol = rol;
        this.telefono = telefono;
        this.id_negocio = id_negocio;
        this.activo = activo;
        this.fecha_registro = fecha_registro;
    }
    
    // Constructor para registro (sin ID)
    public User(String nombre, String correo, String password, String rol, 
                String telefono, int id_negocio) {
        this.nombre = nombre;
        this.correo = correo;
        this.password = password;
        this.rol = rol;
        this.telefono = telefono;
        this.id_negocio = id_negocio;
        this.activo = true;
    }
    
    // Getters y Setters
    public int getId_usuario() {
        return id_usuario;
    }
    
    public void setId_usuario(int id_usuario) {
        this.id_usuario = id_usuario;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getCorreo() {
        return correo;
    }
    
    public void setCorreo(String correo) {
        this.correo = correo;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getRol() {
        return rol;
    }
    
    public void setRol(String rol) {
        this.rol = rol;
    }
    
    public String getTelefono() {
        return telefono;
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    
    public int getId_negocio() {
        return id_negocio;
    }
    
    public void setId_negocio(int id_negocio) {
        this.id_negocio = id_negocio;
    }
    
    public boolean isActivo() {
        return activo;
    }
    
    public void setActivo(boolean activo) {
        this.activo = activo;
    }
    
    public String getFecha_registro() {
        return fecha_registro;
    }
    
    public void setFecha_registro(String fecha_registro) {
        this.fecha_registro = fecha_registro;
    }
    
    // Métodos útiles
    public boolean isOwner() {
        return "dueño".equals(rol) || "administrador".equals(rol);
    }
    
    public boolean isEmployee() {
        return "empleado".equals(rol);
    }
}
