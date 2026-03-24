package cruz.moises.multistock.utils;

import android.content.Context;
import android.content.SharedPreferences;

import cruz.moises.multistock.models.Negocio;
import cruz.moises.multistock.models.User;

/**
 * Clase para manejar SharedPreferences (guardar datos de sesión del usuario)
 */
public class SessionManager {

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // ========== GUARDAR SESIÓN (recibe objetos User y Negocio) ==========
    // Este método es el que llaman LoginActivity y RegisterOwnerStep2Activity
    public void createLoginSession(User user, Negocio negocio, String authToken) {
        editor.putInt(Constants.KEY_USER_ID, user.id_usuario);
        editor.putString(Constants.KEY_USER_NAME, user.nombre);
        editor.putString(Constants.KEY_USER_EMAIL, user.correo);
        editor.putString(Constants.KEY_USER_ROLE, user.rol);
        editor.putString(Constants.KEY_USER_PHONE, user.telefono != null ? user.telefono : "");
        if (negocio != null) {
            editor.putInt(Constants.KEY_BUSINESS_ID, negocio.id_negocio);
            editor.putString(Constants.KEY_BUSINESS_NAME, negocio.nombre != null ? negocio.nombre : "");
            editor.putString(Constants.KEY_BUSINESS_TYPE, negocio.tipo != null ? negocio.tipo : "");
            // La API devuelve codigoUnico o codigo_unico según el modelo
            String codigo = negocio.codigoUnico != null ? negocio.codigoUnico : negocio.codigo_unico;
            editor.putString(Constants.KEY_BUSINESS_CODE, codigo != null ? codigo : "");
        }
        editor.putString(Constants.KEY_AUTH_TOKEN, authToken != null ? authToken : "");
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    // ========== GUARDAR SESIÓN (parámetros individuales — uso interno) ==========
    public void createLoginSession(int userId, String userName, String userEmail,
                                   String userRole, String userPhone,
                                   int businessId, String businessName,
                                   String businessType, String businessCode,
                                   String authToken, String userFechaRegistro) {
        editor.putInt(Constants.KEY_USER_ID, userId);
        editor.putString(Constants.KEY_USER_NAME, userName);
        editor.putString(Constants.KEY_USER_EMAIL, userEmail);
        editor.putString(Constants.KEY_USER_ROLE, userRole);
        editor.putString(Constants.KEY_USER_PHONE, userPhone);
        editor.putInt(Constants.KEY_BUSINESS_ID, businessId);
        editor.putString(Constants.KEY_BUSINESS_NAME, businessName);
        editor.putString(Constants.KEY_BUSINESS_TYPE, businessType);
        editor.putString(Constants.KEY_BUSINESS_CODE, businessCode);
        editor.putString(Constants.KEY_AUTH_TOKEN, authToken);
        editor.putString("user_fecha_registro", userFechaRegistro != null ? userFechaRegistro : "");
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    // ========== VERIFICAR SI ESTÁ LOGUEADO ==========
    public boolean isLoggedIn() {
        return prefs.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    // ========== OBTENER DATOS DEL USUARIO ==========
    public int getUserId() {
        return prefs.getInt(Constants.KEY_USER_ID, -1);
    }

    public String getUserName() {
        return prefs.getString(Constants.KEY_USER_NAME, "");
    }

    public String getUserEmail() {
        return prefs.getString(Constants.KEY_USER_EMAIL, "");
    }

    public String getUserRole() {
        return prefs.getString(Constants.KEY_USER_ROLE, "");
    }

    public String getUserPhone() {
        return prefs.getString(Constants.KEY_USER_PHONE, "");
    }

    public int getBusinessId() {
        return prefs.getInt(Constants.KEY_BUSINESS_ID, -1);
    }

    public String getBusinessName() {
        return prefs.getString(Constants.KEY_BUSINESS_NAME, "");
    }

    public String getBusinessType() {
        return prefs.getString(Constants.KEY_BUSINESS_TYPE, "");
    }

    public String getBusinessCode() {
        return prefs.getString(Constants.KEY_BUSINESS_CODE, "");
    }

    public String getAuthToken() {
        return prefs.getString(Constants.KEY_AUTH_TOKEN, "");
    }

    public String getRegistroFecha() {
        return prefs.getString("user_fecha_registro", "");
    }

    // ========== VERIFICAR ROL ==========
    public boolean isOwner() {
        String role = getUserRole();
        return role.equals(Constants.ROLE_OWNER) || role.equals(Constants.ROLE_ADMIN);
    }

    public boolean isEmployee() {
        return getUserRole().equals(Constants.ROLE_EMPLOYEE);
    }

    // ========== REMEMBER ME ==========
    // Llamado como saveCredentials(email, true/false) desde LoginActivity
    public void saveCredentials(String email, boolean remember) {
        editor.putBoolean(Constants.KEY_REMEMBER_ME, remember);
        editor.putString(Constants.KEY_SAVED_EMAIL, email != null ? email : "");
        editor.apply();
    }

    // Alias para compatibilidad
    public void setRememberMe(boolean remember, String email) {
        saveCredentials(email, remember);
    }

    public boolean getRememberMe() {
        return prefs.getBoolean(Constants.KEY_REMEMBER_ME, false);
    }

    public String getSavedEmail() {
        return prefs.getString(Constants.KEY_SAVED_EMAIL, "");
    }

    // ========== CERRAR SESIÓN ==========
    public void logout() {
        boolean rememberMe = getRememberMe();
        String savedEmail = getSavedEmail();

        editor.clear();

        if (rememberMe) {
            saveCredentials(savedEmail, true);
        }

        editor.apply();
    }

    // ========== LIMPIAR TODO ==========
    public void clearAll() {
        editor.clear();
        editor.apply();
    }
}
