package cruz.moises.multistock;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.LoginResponse;
import cruz.moises.multistock.utils.Constants;
import cruz.moises.multistock.utils.SessionManager;
import cruz.moises.multistock.utils.Validator;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Registro de Dueño — Paso 2: Datos del Negocio
 *
 * Recibe desde RegisterOwnerStep1Activity:
 *   "name"     → nombre del dueño
 *   "email"    → correo del dueño
 *   "phone"    → teléfono del dueño
 *   "password" → contraseña del dueño
 */
public class RegisterOwnerStep2Activity extends AppCompatActivity {

    private TextInputLayout tilBusinessName, tilBusinessEmail, tilBusinessPhone, tilAddress, tilRFC;
    private EditText etBusinessName, etBusinessEmail, etBusinessPhone, etAddress, etRFC;
    private Spinner spinnerBusinessType;
    private CheckBox cbTerms;
    private Button btnCreateBusiness, btnBack;
    private ProgressBar progressBar;

    // Datos del dueño recibidos del paso 1
    private String nombre, email, telefono, password;

    // Tipo de negocio seleccionado en el spinner
    private String selectedBusinessType = Constants.TYPE_ABARROTES;

    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_register_owner_step2);

        initViews();

        sessionManager = new SessionManager(this);
        apiService = ApiClient.getApiService();

        // CORRECCIÓN: las claves deben coincidir con las que Step1 manda
        nombre   = getIntent().getStringExtra("name");
        email    = getIntent().getStringExtra("email");
        telefono = getIntent().getStringExtra("phone");
        password = getIntent().getStringExtra("password");

        setupBusinessTypeSpinner();

        btnCreateBusiness.setOnClickListener(v -> attemptRegister());
        btnBack.setOnClickListener(v -> finish());
    }

    private void initViews() {
        tilBusinessName  = findViewById(R.id.tilBusinessName);
        tilBusinessEmail = findViewById(R.id.tilBusinessEmail);
        tilBusinessPhone = findViewById(R.id.tilBusinessPhone);
        tilAddress       = findViewById(R.id.tilAddress);
        tilRFC           = findViewById(R.id.tilRFC);

        etBusinessName  = findViewById(R.id.etBusinessName);
        etBusinessEmail = findViewById(R.id.etBusinessEmail);
        etBusinessPhone = findViewById(R.id.etBusinessPhone);
        etAddress       = findViewById(R.id.etAddress);
        etRFC           = findViewById(R.id.etRFC);

        spinnerBusinessType = findViewById(R.id.spinnerBusinessType);
        cbTerms             = findViewById(R.id.cbTerms);
        btnCreateBusiness   = findViewById(R.id.btnCreateBusiness);
        btnBack             = findViewById(R.id.btnBack);
        progressBar         = findViewById(R.id.progressBar);
    }

    private void setupBusinessTypeSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.business_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBusinessType.setAdapter(adapter);

        spinnerBusinessType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedBusinessType = Constants.BUSINESS_TYPES[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void attemptRegister() {
        clearErrors();

        String businessName  = etBusinessName.getText().toString().trim();
        String businessEmail = etBusinessEmail.getText().toString().trim();
        String businessPhone = etBusinessPhone.getText().toString().trim();
        String address       = etAddress.getText().toString().trim();
        String rfc           = etRFC.getText().toString().trim().toUpperCase();

        boolean isValid = true;

        // Nombre del negocio — obligatorio
        if (!Validator.isNotEmpty(businessName)) {
            tilBusinessName.setError(getString(R.string.error_empty_field));
            isValid = false;
        } else if (businessName.length() < 2) {
            tilBusinessName.setError("El nombre debe tener al menos 2 caracteres");
            isValid = false;
        }

        // Email del negocio — opcional, pero si se llena debe ser válido
        if (!businessEmail.isEmpty() && !Validator.isValidEmail(businessEmail)) {
            tilBusinessEmail.setError(getString(R.string.error_invalid_email));
            isValid = false;
        }

        // Teléfono del negocio — opcional, pero si se llena debe tener 10 dígitos
        if (!businessPhone.isEmpty() && !Validator.isValidPhone(businessPhone)) {
            tilBusinessPhone.setError(getString(R.string.error_invalid_phone));
            isValid = false;
        }

        // RFC — opcional, pero si se llena debe ser válido
        if (!rfc.isEmpty() && !Validator.isValidRFC(rfc)) {
            tilRFC.setError("RFC inválido (ej: XAXX010101000 o XEXX010101000)");
            isValid = false;
        }

        // Términos — obligatorio
        if (!cbTerms.isChecked()) {
            Toast.makeText(this, getString(R.string.error_terms), Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (!isValid) return;

        showLoading(true);

        // Armar el request con los datos del dueño (paso 1) + datos del negocio (paso 2)
        ApiService.RegisterOwnerRequest request = new ApiService.RegisterOwnerRequest();
        request.nombre         = nombre;
        request.email          = email;
        request.telefono       = Validator.cleanPhone(telefono); // limpiar +52 si viene del autocompletado
        request.password       = password;
        request.nombreNegocio  = businessName;
        request.tipoNegocio    = selectedBusinessType;
        request.emailNegocio   = businessEmail.isEmpty()  ? null : businessEmail;
        request.telefonoNegocio = businessPhone.isEmpty() ? null : Validator.cleanPhone(businessPhone);
        request.direccion      = address.isEmpty()        ? null : address;
        request.rfc            = rfc.isEmpty()            ? null : rfc;

        apiService.registerOwner(request).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<LoginResponse>> call,
                                   Response<ApiResponse<LoginResponse>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<LoginResponse> apiResponse = response.body();

                    if (apiResponse.success && apiResponse.data != null) {
                        LoginResponse registerData = apiResponse.data;

                        // Guardar sesión
                        sessionManager.createLoginSession(
                                registerData.user,
                                registerData.negocio,
                                registerData.token
                        );

                        // Ir a pantalla de éxito
                        String businessCode = "";
                        String businessNameResult = "";
                        if (registerData.negocio != null) {
                            businessNameResult = registerData.negocio.nombre != null
                                    ? registerData.negocio.nombre : "";
                            // Intentar ambos campos por si la API usa uno u otro
                            if (registerData.negocio.codigoUnico != null
                                    && !registerData.negocio.codigoUnico.isEmpty()) {
                                businessCode = registerData.negocio.codigoUnico;
                            } else if (registerData.negocio.codigo_unico != null
                                    && !registerData.negocio.codigo_unico.isEmpty()) {
                                businessCode = registerData.negocio.codigo_unico;
                            }
                        }

                        Intent intent = new Intent(RegisterOwnerStep2Activity.this,
                                SuccessOwnerActivity.class);
                        intent.putExtra("business_name", businessNameResult);
                        intent.putExtra("business_code", businessCode);
                        intent.putExtra("user_name", registerData.user != null
                                ? registerData.user.nombre : "");
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();

                    } else {
                        String msg = apiResponse.message != null
                                ? apiResponse.message : "Error al crear el negocio";
                        Toast.makeText(RegisterOwnerStep2Activity.this,
                                msg, Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(RegisterOwnerStep2Activity.this,
                            "Error al crear el negocio. Verifica los datos.",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(RegisterOwnerStep2Activity.this,
                        "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearErrors() {
        tilBusinessName.setError(null);
        tilBusinessEmail.setError(null);
        tilBusinessPhone.setError(null);
        tilAddress.setError(null);
        tilRFC.setError(null);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnCreateBusiness.setEnabled(!show);
        btnBack.setEnabled(!show);
        etBusinessName.setEnabled(!show);
        etBusinessEmail.setEnabled(!show);
        etBusinessPhone.setEnabled(!show);
        etAddress.setEnabled(!show);
        etRFC.setEnabled(!show);
        spinnerBusinessType.setEnabled(!show);
        cbTerms.setEnabled(!show);
    }
}
