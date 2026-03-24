package cruz.moises.multistock.utils;

import android.util.Patterns;

import java.util.regex.Pattern;

/**
 * Clase para validaciones de formularios
 */
public class Validator {

    // ========== VALIDAR EMAIL ==========
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    // ========== VALIDAR CONTRASEÑA ==========
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < Constants.MIN_PASSWORD_LENGTH) return false;
        if (!password.matches(".*[A-Z].*")) return false;
        if (!password.matches(".*\\d.*")) return false;
        return true;
    }

    // ========== LIMPIAR TELÉFONO ==========
    // Quita prefijo +52 o 52, espacios, guiones y paréntesis
    // Ejemplos:
    //   "+52 56 5374 9635"  →  "5653749635"
    //   "+525653749635"     →  "5653749635"
    //   "525653749635"      →  "5653749635"
    //   "5653749635"        →  "5653749635"
    public static String cleanPhone(String phone) {
        if (phone == null) return "";

        // 1. Quitar todo excepto dígitos y el signo +
        String clean = phone.replaceAll("[\\s()\\-]", "");

        // 2. Quitar el prefijo internacional
        if (clean.startsWith("+52")) {
            clean = clean.substring(3); // quitar "+52"
        } else if (clean.startsWith("52") && clean.length() == 12) {
            clean = clean.substring(2); // quitar "52" solo si son 12 dígitos totales
        }

        // 3. Quitar cualquier signo + restante
        clean = clean.replace("+", "");

        return clean;
    }

    // ========== VALIDAR TELÉFONO (10 dígitos) ==========
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        // Limpiar primero y luego validar
        String clean = cleanPhone(phone);
        return clean.matches("\\d{10}");
    }

    // ========== VALIDAR CÓDIGO DE NEGOCIO (XXX-XXXXX) ==========
    public static boolean isValidBusinessCode(String code) {
        if (code == null || code.trim().isEmpty()) return false;
        Pattern pattern = Pattern.compile("^[A-Z]{3}-[A-Z0-9]{5}$");
        return pattern.matcher(code.toUpperCase()).matches();
    }

    // ========== VALIDAR NOMBRE ==========
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        return name.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$");
    }

    // ========== VALIDAR RFC (opcional - 12 o 13 caracteres) ==========
    public static boolean isValidRFC(String rfc) {
        if (rfc == null || rfc.trim().isEmpty()) return true; // opcional
        String cleanRFC = rfc.replaceAll("\\s", "").toUpperCase();
        return cleanRFC.matches("^[A-Z]{3,4}\\d{6}[A-Z0-9]{3}$");
    }

    // ========== MENSAJE DE ERROR DE CONTRASEÑA ==========
    public static String getPasswordErrorMessage(String password) {
        if (password == null || password.isEmpty()) return "La contraseña es obligatoria";
        if (password.length() < Constants.MIN_PASSWORD_LENGTH)
            return "La contraseña debe tener mínimo " + Constants.MIN_PASSWORD_LENGTH + " caracteres";
        if (!password.matches(".*[A-Z].*")) return "La contraseña debe contener al menos una mayúscula";
        if (!password.matches(".*\\d.*")) return "La contraseña debe contener al menos un número";
        return "";
    }

    // ========== VALIDAR CAMPOS NO VACÍOS ==========
    public static boolean isNotEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }

    // ========== FORMATEAR TELÉFONO (XXX XXX XXXX) ==========
    public static String formatPhone(String phone) {
        String clean = cleanPhone(phone);
        if (clean.length() == 10) {
            return clean.substring(0, 3) + " " + clean.substring(3, 6) + " " + clean.substring(6);
        }
        return phone;
    }
}