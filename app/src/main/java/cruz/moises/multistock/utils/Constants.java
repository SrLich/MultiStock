package cruz.moises.multistock.utils;

/**
 * Clase de constantes globales de la aplicación
 */
public class Constants {
    
    // ========== API CONFIGURATION ==========
    public static final String BASE_URL = "http://192.168.100.24:5025/api/";
    public static final int TIMEOUT_SECONDS = 30;
    
    // ========== SHARED PREFERENCES KEYS ==========
    public static final String PREF_NAME = "MultiStockPrefs";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_ROLE = "user_role";
    public static final String KEY_USER_PHONE = "user_phone";
    public static final String KEY_BUSINESS_ID = "business_id";
    public static final String KEY_BUSINESS_NAME = "business_name";
    public static final String KEY_BUSINESS_TYPE = "business_type";
    public static final String KEY_BUSINESS_CODE = "business_code";
    public static final String KEY_AUTH_TOKEN = "auth_token";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    public static final String KEY_REMEMBER_ME = "remember_me";
    public static final String KEY_SAVED_EMAIL = "saved_email";
    public static final String KEY_USER_FECHA_REGISTRO = "user_fecha_registro";
    
    // ========== USER ROLES ==========
    public static final String ROLE_OWNER = "dueño";
    public static final String ROLE_ADMIN = "administrador";
    public static final String ROLE_EMPLOYEE = "empleado";
    
    // ========== BUSINESS TYPES ==========
    public static final String TYPE_ABARROTES = "abarrotes";
    public static final String TYPE_JOYERIA = "joyeria";
    public static final String TYPE_FERRETERIA = "ferreteria";
    public static final String TYPE_PAPELERIA = "papeleria";
    public static final String TYPE_ROPA = "ropa";
    public static final String TYPE_TECNOLOGIA = "tecnologia";
    public static final String TYPE_OTRO = "otro";
    public static final String[] BUSINESS_TYPES = {
            TYPE_ABARROTES, TYPE_JOYERIA, TYPE_FERRETERIA,
            TYPE_PAPELERIA, TYPE_ROPA, TYPE_TECNOLOGIA, TYPE_OTRO
    };
    
    // ========== INTENT EXTRAS ==========
    public static final String EXTRA_USER_TYPE = "user_type";
    public static final String EXTRA_IS_OWNER = "is_owner";
    public static final String EXTRA_BUSINESS_CODE = "business_code";
    
    // ========== REQUEST CODES ==========
    public static final int REQUEST_CODE_REGISTER = 1001;
    public static final int REQUEST_CODE_LOGIN = 1002;
    
    // ========== VALIDATION ==========
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int BUSINESS_CODE_LENGTH = 9; // Formato: XXX-XXXXX
    
    // ========== SPLASH SCREEN ==========
    public static final int SPLASH_DISPLAY_LENGTH = 2000; // 2 segundos
}
