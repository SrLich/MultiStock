package cruz.moises.multistock;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.utils.Validator;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Recuperación de contraseña — flujo de 2 pasos:
 *
 * PASO 1: Usuario ingresa su email → API envía código de 6 dígitos al correo
 * PASO 2: Usuario ingresa el código recibido + nueva contraseña → API actualiza
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    // ── Paso 1
    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private Button btnSendCode;

    // ── Paso 2 (oculto hasta completar paso 1)
    private TextInputLayout tilCode, tilNewPassword, tilConfirmPassword;
    private TextInputEditText etCode, etNewPassword, etConfirmPassword;
    private Button btnResetPassword;

    // ── Info entre pasos
    private TextView tvEmailSentInfo;

    private ProgressBar progressBar;

    private String emailGuardado = "";
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_forgot_password);

        initViews();
        apiService = ApiClient.getApiService();

        mostrarPaso1();

        btnSendCode.setOnClickListener(v -> enviarCodigo());
        btnResetPassword.setOnClickListener(v -> cambiarPassword());
    }

    private void initViews() {
        // Paso 1
        tilEmail    = findViewById(R.id.tilEmail);
        etEmail     = findViewById(R.id.etEmail);
        btnSendCode = findViewById(R.id.btnSendLink);

        // Aviso "revisa tu correo"
        tvEmailSentInfo = findViewById(R.id.tvEmailSentInfo);

        // Paso 2
        tilCode            = findViewById(R.id.tilCode);
        tilNewPassword     = findViewById(R.id.tilNewPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etCode             = findViewById(R.id.etCode);
        etNewPassword      = findViewById(R.id.etNewPassword);
        etConfirmPassword  = findViewById(R.id.etConfirmPassword);
        btnResetPassword   = findViewById(R.id.btnResetPassword);

        progressBar = findViewById(R.id.progressBar);
    }

    // ─────────────────────────────────────────────
    // PASO 1 — Enviar código por correo
    // ─────────────────────────────────────────────
    private void mostrarPaso1() {
        tilEmail.setVisibility(View.VISIBLE);
        btnSendCode.setVisibility(View.VISIBLE);
        tvEmailSentInfo.setVisibility(View.GONE);

        tilCode.setVisibility(View.GONE);
        tilNewPassword.setVisibility(View.GONE);
        tilConfirmPassword.setVisibility(View.GONE);
        btnResetPassword.setVisibility(View.GONE);
    }

    private void mostrarPaso2(String email) {
        // Congelar campo email y ocultar botón paso 1
        etEmail.setEnabled(false);
        tilEmail.setVisibility(View.GONE);
        btnSendCode.setVisibility(View.GONE);

        // Mostrar aviso con el correo al que se envió
        tvEmailSentInfo.setText("✉ Enviamos un código de 6 dígitos a:\n" + email +
                "\n\nRevisa también tu carpeta de spam.");
        tvEmailSentInfo.setVisibility(View.VISIBLE);

        // Mostrar campos paso 2
        tilCode.setVisibility(View.VISIBLE);
        tilNewPassword.setVisibility(View.VISIBLE);
        tilConfirmPassword.setVisibility(View.VISIBLE);
        btnResetPassword.setVisibility(View.VISIBLE);
    }

    private void enviarCodigo() {
        tilEmail.setError(null);
        String email = etEmail.getText().toString().trim();

        if (!Validator.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            return;
        }

        showLoading(true);

        apiService.forgotPassword(new ApiService.ForgotPasswordRequest(email))
                .enqueue(new Callback<ApiResponse<Object>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Object>> call,
                                           Response<ApiResponse<Object>> response) {
                        showLoading(false);

                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {

                            emailGuardado = email;
                            mostrarPaso2(email);

                        } else if (response.code() == 404) {
                            tilEmail.setError("No existe una cuenta con ese correo");
                        } else {
                            Toast.makeText(ForgotPasswordActivity.this,
                                    "Error al enviar el código. Intenta de nuevo.",
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                        showLoading(false);
                        Toast.makeText(ForgotPasswordActivity.this,
                                "Error de conexión: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // ─────────────────────────────────────────────
    // PASO 2 — Verificar código y cambiar contraseña
    // ─────────────────────────────────────────────
    private void cambiarPassword() {
        tilCode.setError(null);
        tilNewPassword.setError(null);
        tilConfirmPassword.setError(null);

        String codigo      = etCode.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString();
        String confirm     = etConfirmPassword.getText().toString();

        boolean isValid = true;

        if (codigo.length() != 6) {
            tilCode.setError("El código debe tener 6 dígitos");
            isValid = false;
        }

        if (!Validator.isValidPassword(newPassword)) {
            tilNewPassword.setError(Validator.getPasswordErrorMessage(newPassword));
            isValid = false;
        }

        if (!newPassword.equals(confirm)) {
            tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            isValid = false;
        }

        if (!isValid) return;

        showLoading(true);

        apiService.resetPassword(new ApiService.ResetPasswordRequest(emailGuardado, codigo, newPassword))
                .enqueue(new Callback<ApiResponse<Object>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Object>> call,
                                           Response<ApiResponse<Object>> response) {
                        showLoading(false);

                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {

                            Toast.makeText(ForgotPasswordActivity.this,
                                    "¡Contraseña actualizada! Ya puedes iniciar sesión.",
                                    Toast.LENGTH_LONG).show();
                            finish();

                        } else {
                            String msg = (response.body() != null && response.body().message != null)
                                    ? response.body().message
                                    : "Código inválido o expirado";
                            tilCode.setError(msg);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                        showLoading(false);
                        Toast.makeText(ForgotPasswordActivity.this,
                                "Error de conexión: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSendCode.setEnabled(!show);
        btnResetPassword.setEnabled(!show);
    }

    public void onBackPressed(View view) {
        super.onBackPressed();
    }

    public void onRememberPassword(View view) {
        finish();
    }
}
