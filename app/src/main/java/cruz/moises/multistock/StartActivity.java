package cruz.moises.multistock;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Pantalla inicial de la aplicación
 * - Muestra botones: INICIAR SESIÓN y REGISTRARSE
 * - Link: ¿Olvidaste tu contraseña?
 */
public class StartActivity extends AppCompatActivity {
    
    private Button btnLogin, btnRegister;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Ocultar ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        setContentView(R.layout.activity_start);
        
        // Inicializar vistas
        initViews();
        
        // Configurar listeners
        setupListeners();
    }
    
    private void initViews() {
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
    }
    
    private void setupListeners() {
        // Botón INICIAR SESIÓN
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToLogin();
            }
        });
        
        // Botón REGISTRARSE
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToRegister();
            }
        });
    }
    
    /**
     * Ir a LoginActivity
     */
    private void goToLogin() {
        Intent intent = new Intent(StartActivity.this, LoginActivity.class);
        startActivity(intent);
    }
    
    /**
     * Ir a SelectUserTypeActivity (elegir si es Dueño o Empleado)
     */
    private void goToRegister() {
        Intent intent = new Intent(StartActivity.this, SelectUserTypeActivity.class);
        startActivity(intent);
    }
    
    /**
     * Ir a ForgotPasswordActivity
     */
    public void onForgotPasswordClick(View view) {
        Intent intent = new Intent(StartActivity.this, ForgotPasswordActivity.class);
        startActivity(intent);
    }
}
