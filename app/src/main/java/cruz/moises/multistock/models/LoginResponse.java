package cruz.moises.multistock.models;

/**
 * Modelo de respuesta del Login
 */
public class LoginResponse {
    public User user;
    public Negocio negocio;
    public String token;
    
    public LoginResponse() {
    }
    
    public LoginResponse(User user, Negocio negocio, String token) {
        this.user = user;
        this.negocio = negocio;
        this.token = token;
    }
    
    // Getters y Setters
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Negocio getNegocio() {
        return negocio;
    }
    
    public void setNegocio(Negocio negocio) {
        this.negocio = negocio;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
}
