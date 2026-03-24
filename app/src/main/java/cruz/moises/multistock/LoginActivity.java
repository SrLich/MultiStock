package cruz.moises.multistock;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputLayout;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.LoginResponse;
import cruz.moises.multistock.utils.SessionManager;
import cruz.moises.multistock.utils.Validator;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
public class LoginActivity extends AppCompatActivity {
    private TextInputLayout tilEmail, tilPassword;
    private EditText etEmail, etPassword;
    private CheckBox cbRememberMe;
    private Button btnLogin;
    private TextView tvForgotPassword, tvRegister;
    private ProgressBar progressBar;

    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        sessionManager = new SessionManager(this);
        apiService = ApiClient.getApiService();

        // Cargar email guardado si existe
        loadSavedCredentials();

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvForgotPassword.setOnClickListener(v -> goToForgotPassword());
        tvRegister.setOnClickListener(v -> goToRegister());
    }

    private void initViews() {
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister = findViewById(R.id.tvRegister);
        progressBar = findViewById(R.id.progressBar);
    }

    private void loadSavedCredentials() {
        if (sessionManager.getRememberMe()) {
            String savedEmail = sessionManager.getSavedEmail();
            if (savedEmail != null) {
                etEmail.setText(savedEmail);
                cbRememberMe.setChecked(true);
            }
        }
    }

    private void attemptLogin() {
        // Limpiar errores previos
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validaciones
        boolean isValid = true;

        if (!Validator.isValidEmail(email)) {
            tilEmail.setError("Email inválido");
            isValid = false;
        }

        if (!Validator.isValidPassword(password)) {
            tilPassword.setError("La contraseña debe tener al menos 8 caracteres, una mayúscula y un número");
            isValid = false;
        }

        if (!isValid) return;

        // Mostrar loading
        showLoading(true);

        // Llamar a la API
        ApiService.LoginRequest request = new ApiService.LoginRequest(email, password);

        apiService.login(request).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<LoginResponse>> call, Response<ApiResponse<LoginResponse>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<LoginResponse> apiResponse = response.body();

                    if (apiResponse.success && apiResponse.data != null) {
                        // Login exitoso
                        LoginResponse loginData = apiResponse.data;

                        android.util.Log.d("DEBUG_LOGIN", "negocio es null? " + (loginData.negocio == null));
                        if (loginData.negocio != null) {
                            android.util.Log.d("DEBUG_LOGIN", "id_negocio = " + loginData.negocio.id_negocio);
                            android.util.Log.d("DEBUG_LOGIN", "nombre negocio = " + loginData.negocio.nombre);
                        }
                        // Guardar sesión
                        sessionManager.createLoginSession(
                                loginData.user,
                                loginData.negocio,
                                loginData.token
                        );
                        android.util.Log.d("DEBUG_LOGIN", "businessId guardado = " + sessionManager.getBusinessId());

                        // Guardar email si "Recordarme" está marcado
                        if (cbRememberMe.isChecked()) {
                            sessionManager.saveCredentials(email, true);
                        } else {
                            sessionManager.saveCredentials(null, false);
                        }

                        Toast.makeText(LoginActivity.this, "¡Bienvenido " + loginData.user.nombre + "!", Toast.LENGTH_SHORT).show();

                        // Ir al Dashboard
                        goToDashboard();
                    } else {
                        // Error de la API
                        Toast.makeText(LoginActivity.this, apiResponse.message, Toast.LENGTH_LONG).show();
                    }
                } else {
                    // Error HTTP
                    Toast.makeText(LoginActivity.this, "Error: Credenciales incorrectas", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(LoginActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!show);
        etEmail.setEnabled(!show);
        etPassword.setEnabled(!show);
    }

    private void goToDashboard() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void goToForgotPassword() {
        startActivity(new Intent(this, ForgotPasswordActivity.class));
    }

    private void goToRegister() {
        startActivity(new Intent(this, SelectUserTypeActivity.class));
    }
}