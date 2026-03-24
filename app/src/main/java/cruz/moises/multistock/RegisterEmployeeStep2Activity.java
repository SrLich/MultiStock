package cruz.moises.multistock;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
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

public class RegisterEmployeeStep2Activity extends AppCompatActivity {

    private TextView tvBusinessName;
    private TextInputLayout tilName, tilEmail, tilPhone, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPhone, etPassword, etConfirmPassword;
    private CheckBox cbTerms;
    private Button btnRegister, btnBack;
    private ProgressBar progressBar;

    private int businessId;
    private String businessName, businessCode;

    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_register_employee_step2);

        businessId   = getIntent().getIntExtra("business_id", -1);
        businessName = getIntent().getStringExtra("business_name");
        businessCode = getIntent().getStringExtra("business_code");

        initViews();
        displayBusinessName();

        sessionManager = new SessionManager(this);
        apiService = ApiClient.getApiService();

        btnRegister.setOnClickListener(v -> validateAndRegister());
        btnBack.setOnClickListener(v -> finish());
    }

    private void initViews() {
        tvBusinessName     = findViewById(R.id.tvBusinessName);
        tilName            = findViewById(R.id.tilName);
        tilEmail           = findViewById(R.id.tilEmail);
        tilPhone           = findViewById(R.id.tilPhone);
        tilPassword        = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etName             = findViewById(R.id.etName);
        etEmail            = findViewById(R.id.etEmail);
        etPhone            = findViewById(R.id.etPhone);
        etPassword         = findViewById(R.id.etPassword);
        etConfirmPassword  = findViewById(R.id.etConfirmPassword);
        cbTerms            = findViewById(R.id.cbTerms);
        btnRegister        = findViewById(R.id.btnRegister);
        btnBack            = findViewById(R.id.btnBack);
        progressBar        = findViewById(R.id.progressBar);
    }

    private void displayBusinessName() {
        tvBusinessName.setText(getString(R.string.joining_business) + " " + businessName);
    }

    private void validateAndRegister() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        String name            = etName.getText().toString().trim();
        String email           = etEmail.getText().toString().trim();
        String rawPhone        = etPhone.getText().toString().trim();
        String phone           = Validator.cleanPhone(rawPhone); // limpia +52 automáticamente
        String password        = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        boolean isValid = true;

        if (!Validator.isValidName(name)) {
            tilName.setError("Nombre inválido (solo letras y espacios)");
            isValid = false;
        }

        if (!Validator.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            isValid = false;
        }

        if (!Validator.isValidPhone(rawPhone)) {
            tilPhone.setError(getString(R.string.error_invalid_phone));
            isValid = false;
        }

        if (!Validator.isValidPassword(password)) {
            tilPassword.setError(Validator.getPasswordErrorMessage(password));
            isValid = false;
        }

        if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            isValid = false;
        }

        if (!cbTerms.isChecked()) {
            Toast.makeText(this, getString(R.string.error_terms), Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (!isValid) return;

        performRegistration(name, email, phone, password);
    }

    private void performRegistration(String name, String email, String phone, String password) {
        showLoading(true);

        ApiService.RegisterEmployeeRequest request = new ApiService.RegisterEmployeeRequest();
        request.codigoNegocio = businessCode;
        request.nombre        = name;
        request.email         = email;
        request.telefono      = phone;
        request.password      = password;

        apiService.registerEmployee(request).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<LoginResponse>> call,
                                   Response<ApiResponse<LoginResponse>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<LoginResponse> apiResponse = response.body();

                    if (apiResponse.success && apiResponse.data != null) {
                        sessionManager.createLoginSession(
                                apiResponse.data.user,
                                apiResponse.data.negocio,
                                apiResponse.data.token
                        );
                        goToSuccess(name);

                    } else {
                        String msg = apiResponse.message != null
                                ? apiResponse.message : "Error al registrar";
                        // Si el mensaje sugiere email duplicado, mostrarlo en el campo
                        if (msg.toLowerCase().contains("email") ||
                                msg.toLowerCase().contains("correo") ||
                                msg.toLowerCase().contains("duplicado") ||
                                msg.toLowerCase().contains("registrado")) {
                            tilEmail.setError("Este email ya está registrado, usa otro");
                        } else {
                            Toast.makeText(RegisterEmployeeStep2Activity.this,
                                    msg, Toast.LENGTH_LONG).show();
                        }
                    }
                } else {
                    Toast.makeText(RegisterEmployeeStep2Activity.this,
                            "Error " + response.code() + ": Verifica que el email no esté ya registrado.",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(RegisterEmployeeStep2Activity.this,
                        "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!show);
        btnBack.setEnabled(!show);
    }

    private void goToSuccess(String userName) {
        Intent intent = new Intent(this, SuccessEmployeeActivity.class);
        intent.putExtra("business_name", businessName);
        intent.putExtra("user_name", userName);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
