package cruz.moises.multistock;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import cruz.moises.multistock.utils.Constants;

/**
 * Activity para seleccionar tipo de usuario
 * - Dueño: Crear negocio
 * - Empleado: Unirse a negocio existente
 */
public class SelectUserTypeActivity extends AppCompatActivity {
    
    private CardView cardOwner, cardEmployee;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Ocultar ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        setContentView(R.layout.activity_select_user_type);
        
        // Inicializar vistas
        initViews();
        
        // Configurar listeners
        setupListeners();
    }
    
    private void initViews() {
        cardOwner = findViewById(R.id.cardOwner);
        cardEmployee = findViewById(R.id.cardEmployee);
    }
    
    private void setupListeners() {
        // Card DUEÑO
        cardOwner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToOwnerRegistration();
            }
        });
        
        // Card EMPLEADO
        cardEmployee.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToEmployeeRegistration();
            }
        });
    }
    
    /**
     * Ir a registro de Dueño (Paso 1)
     */
    private void goToOwnerRegistration() {
        Intent intent = new Intent(SelectUserTypeActivity.this, RegisterOwnerStep1Activity.class);
        startActivity(intent);
    }
    
    /**
     * Ir a registro de Empleado (Paso 1 - Verificar código)
     */
    private void goToEmployeeRegistration() {
        Intent intent = new Intent(SelectUserTypeActivity.this, RegisterEmployeeStep1Activity.class);
        startActivity(intent);
    }
    
    /**
     * Botón atrás
     */
    public void onBackPressed(View view) {
        super.onBackPressed();
    }
}
