package cruz.moises.multistock;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import cruz.moises.multistock.utils.Validator;

/**
 * Registro de Dueño - Paso 1: Datos Personales
 */
public class RegisterOwnerStep1Activity extends AppCompatActivity {
    
    private TextInputLayout tilName, tilEmail, tilPhone, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPhone, etPassword, etConfirmPassword;
    private Button btnContinue;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        setContentView(R.layout.activity_register_owner_step1);
        
        initViews();
        setupListeners();
    }
    
    private void initViews() {
        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPhone = findViewById(R.id.tilPhone);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        
        btnContinue = findViewById(R.id.btnContinue);
    }
    
    private void setupListeners() {
        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndContinue();
            }
        });
    }
    
    private void validateAndContinue() {
        // Limpiar errores
        tilName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
        
        // Obtener valores
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();
        
        boolean isValid = true;
        
        // Validar nombre
        if (!Validator.isNotEmpty(name)) {
            tilName.setError(getString(R.string.error_empty_field));
            isValid = false;
        } else if (!Validator.isValidName(name)) {
            tilName.setError("Nombre inválido (solo letras)");
            isValid = false;
        }
        
        // Validar email
        if (!Validator.isNotEmpty(email)) {
            tilEmail.setError(getString(R.string.error_empty_field));
            isValid = false;
        } else if (!Validator.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            isValid = false;
        }
        
        // Validar teléfono
        if (!Validator.isNotEmpty(phone)) {
            tilPhone.setError(getString(R.string.error_empty_field));
            isValid = false;
        } else if (!Validator.isValidPhone(phone)) {
            tilPhone.setError(getString(R.string.error_invalid_phone));
            isValid = false;
        }
        
        // Validar contraseña
        if (!Validator.isNotEmpty(password)) {
            tilPassword.setError(getString(R.string.error_empty_field));
            isValid = false;
        } else if (!Validator.isValidPassword(password)) {
            tilPassword.setError(Validator.getPasswordErrorMessage(password));
            isValid = false;
        }
        
        // Validar confirmación
        if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            isValid = false;
        }
        
        if (!isValid) {
            return;
        }
        
        // Pasar al siguiente paso
        goToStep2(name, email, phone, password);
    }
    
    private void goToStep2(String name, String email, String phone, String password) {
        Intent intent = new Intent(this, RegisterOwnerStep2Activity.class);
        intent.putExtra("name", name);
        intent.putExtra("email", email);
        intent.putExtra("phone", phone);
        intent.putExtra("password", password);
        startActivity(intent);
    }
    
    public void onBackPressed(View view) {
        super.onBackPressed();
    }
}
