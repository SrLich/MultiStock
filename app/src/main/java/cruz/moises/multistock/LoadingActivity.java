package cruz.moises.multistock;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;

import cruz.moises.multistock.utils.SessionManager;
import cruz.moises.multistock.utils.Constants;

/**
 * Pantalla de carga inicial (Splash Screen)
 * - Muestra el logo de MultiStock
 * - Verifica si el usuario ya tiene sesión activa
 * - Redirige al Dashboard o al StartActivity según corresponda
 */
public class LoadingActivity extends AppCompatActivity {
    
    private SessionManager sessionManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Pantalla completa
        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        
        // Ocultar ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        setContentView(R.layout.activity_loading);
        
        // Inicializar SessionManager
        sessionManager = new SessionManager(this);
        
        // Esperar 2 segundos y verificar sesión
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                checkSession();
            }
        }, Constants.SPLASH_DISPLAY_LENGTH);
    }
    
    /**
     * Verifica si hay una sesión activa
     */
    private void checkSession() {
        if (sessionManager.isLoggedIn()) {
            // Ya tiene sesión → Ir al Dashboard
            goToDashboard();
        } else {
            // No tiene sesión → Ir a StartActivity (pantalla inicial)
            goToStart();
        }
    }
    
    /**
     * Ir al Dashboard (cuando tengamos el Dashboard implementado)
     */
    private void goToDashboard() {
        // TODO: Cuando tengas el Dashboard listo, descomenta esto:
        // Intent intent = new Intent(LoadingActivity.this, DashboardActivity.class);
        
        // POR AHORA: ir a MainActivity como placeholder
        Intent intent = new Intent(LoadingActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
    
    /**
     * Ir a la pantalla de inicio (StartActivity)
     */
    private void goToStart() {
        // TODO: Cuando crees StartActivity, descomenta esto:
        Intent intent = new Intent(LoadingActivity.this, StartActivity.class);
        
        // POR AHORA: ir a MainActivity como placeholder
        //Intent intent = new Intent(LoadingActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
