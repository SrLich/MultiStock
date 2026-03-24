package cruz.moises.multistock;

import android.content.Intent;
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
 * Registro de Empleado — Paso 1: Verificar código de negocio
 *
 * El empleado ingresa el código que le dio su jefe (ej: JOY-M4P8N).
 * Se llama a la API para verificarlo y mostrar el nombre del negocio.
 * Si es válido, se avanza al Paso 2 pasando:
 *   "business_id"   → id del negocio
 *   "business_name" → nombre del negocio
 *   "business_code" → código ingresado
 */
public class RegisterEmployeeStep1Activity extends AppCompatActivity {

    private TextInputLayout tilBusinessCode;
    private TextInputEditText etBusinessCode;
    private TextView tvBusinessInfo;
    private Button btnVerifyCode;
    private ProgressBar progressBar;

    // Se guardan cuando la API responde con éxito
    private String verifiedBusinessName = "";
    private int verifiedBusinessId = -1;
    private boolean codeVerified = false;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_register_employee_step1);

        initViews();

        apiService = ApiClient.getApiService();

        btnVerifyCode.setOnClickListener(v -> {
            if (codeVerified) {
                // Ya fue verificado, ahora el botón lleva al paso 2
                goToStep2();
            } else {
                verifyCode();
            }
        });
    }

    private void initViews() {
        tilBusinessCode = findViewById(R.id.tilBusinessCode);
        etBusinessCode  = findViewById(R.id.etBusinessCode);
        tvBusinessInfo  = findViewById(R.id.tvBusinessInfo);
        btnVerifyCode   = findViewById(R.id.btnVerifyCode);
        progressBar     = findViewById(R.id.progressBar);
    }

    private void verifyCode() {
        tilBusinessCode.setError(null);
        String code = etBusinessCode.getText().toString().trim().toUpperCase();

        if (!Validator.isValidBusinessCode(code)) {
            tilBusinessCode.setError(getString(R.string.error_invalid_code));
            return;
        }

        showLoading(true);

        ApiService.VerifyCodeRequest request = new ApiService.VerifyCodeRequest(code);

        apiService.verifyCode(request).enqueue(new Callback<ApiResponse<ApiService.VerifyCodeResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ApiService.VerifyCodeResponse>> call,
                                   Response<ApiResponse<ApiService.VerifyCodeResponse>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<ApiService.VerifyCodeResponse> apiResponse = response.body();

                    if (apiResponse.success && apiResponse.data != null) {
                        // Código válido — guardar datos del negocio
                        verifiedBusinessId   = apiResponse.data.idNegocio;
                        verifiedBusinessName = apiResponse.data.nombre;
                        codeVerified = true;

                        showBusinessInfo(verifiedBusinessName);

                    } else {
                        String msg = apiResponse.message != null
                                ? apiResponse.message : "Código inválido o no encontrado";
                        tilBusinessCode.setError(msg);
                        codeVerified = false;
                    }
                } else if (response.code() == 404) {
                    tilBusinessCode.setError("Código no encontrado. Verifica con tu jefe.");
                    codeVerified = false;
                } else {
                    tilBusinessCode.setError("Error al verificar el código. Intenta de nuevo.");
                    codeVerified = false;
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ApiService.VerifyCodeResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(RegisterEmployeeStep1Activity.this,
                        "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
                codeVerified = false;
            }
        });
    }

    private void showBusinessInfo(String businessName) {
        tvBusinessInfo.setVisibility(View.VISIBLE);
        tvBusinessInfo.setText(getString(R.string.joining_business) + "\n" + businessName);

        // Cambiar el botón para continuar al paso 2
        btnVerifyCode.setText(R.string.btn_continue);

        // Bloquear el campo de código para que no lo modifiquen
        etBusinessCode.setEnabled(false);
    }

    private void goToStep2() {
        String code = etBusinessCode.getText().toString().trim().toUpperCase();

        Intent intent = new Intent(this, RegisterEmployeeStep2Activity.class);
        intent.putExtra("business_id",   verifiedBusinessId);
        intent.putExtra("business_name", verifiedBusinessName);
        intent.putExtra("business_code", code);
        startActivity(intent);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnVerifyCode.setEnabled(!show);
        etBusinessCode.setEnabled(!show);
    }

    public void onBackPressed(View view) {
        super.onBackPressed();
    }
}
