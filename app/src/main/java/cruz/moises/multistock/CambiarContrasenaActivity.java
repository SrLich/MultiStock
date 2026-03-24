package cruz.moises.multistock;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputEditText;
import cruz.moises.multistock.R;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CambiarContrasenaActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private ApiService apiService;

    private TextInputEditText etContrasenaActual;
    private TextInputEditText etNuevaContrasena;
    private TextInputEditText etConfirmarContrasena;
    private TextView tvFortaleza;
    private TextView tvReqLongitud;
    private TextView tvReqMayuscula;
    private TextView tvReqNumero;
    private TextView tvReqSimbolo;
    private TextView tvCoinciden;
    private Button btnCambiar;
    private Button btnCancelar;
    private View progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cambiar_contrasena);

        sessionManager = new SessionManager(this);
        apiService = ApiClient.getApiService();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Cambiar Contraseña");
        }

        bindViews();
        setupWatchers();
        setupClicks();
    }

    private void bindViews() {
        etContrasenaActual    = findViewById(R.id.etContrasenaActual);
        etNuevaContrasena     = findViewById(R.id.etNuevaContrasena);
        etConfirmarContrasena = findViewById(R.id.etConfirmarContrasena);
        tvFortaleza     = findViewById(R.id.tvFortaleza);
        tvReqLongitud   = findViewById(R.id.tvReqLongitud);
        tvReqMayuscula  = findViewById(R.id.tvReqMayuscula);
        tvReqNumero     = findViewById(R.id.tvReqNumero);
        tvReqSimbolo    = findViewById(R.id.tvReqSimbolo);
        tvCoinciden     = findViewById(R.id.tvCoinciden);
        btnCambiar      = findViewById(R.id.btnCambiar);
        btnCancelar     = findViewById(R.id.btnCancelar);
        progressBar     = findViewById(R.id.progressBar);
    }

    private void setupWatchers() {
        etNuevaContrasena.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                evaluarFortaleza(s.toString());
                evaluarCoincidencia();
            }
        });

        etConfirmarContrasena.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) { evaluarCoincidencia(); }
        });
    }

    private void evaluarFortaleza(String pwd) {
        boolean longitud  = pwd.length() >= 8;
        boolean mayuscula = pwd.matches(".*[A-Z].*");
        boolean numero    = pwd.matches(".*[0-9].*");
        boolean simbolo   = pwd.matches(".*[!@#$%^&*()_+\\-=\\[\\]{}|;':\",./<>?].*");

        int puntos = (longitud ? 1 : 0) + (mayuscula ? 1 : 0) + (numero ? 1 : 0) + (simbolo ? 1 : 0);

        setRequisito(tvReqLongitud, longitud, "Mínimo 8 caracteres");
        setRequisito(tvReqMayuscula, mayuscula, "Al menos 1 letra mayúscula");
        setRequisito(tvReqNumero, numero, "Al menos 1 número");
        setRequisito(tvReqSimbolo, simbolo, "Al menos 1 símbolo (!@#$%^&*)");

        switch (puntos) {
            case 0: case 1:
                tvFortaleza.setText("🔴 MUY DÉBIL");
                tvFortaleza.setTextColor(getColor(android.R.color.holo_red_dark));
                break;
            case 2:
                tvFortaleza.setText("🟠 DÉBIL");
                tvFortaleza.setTextColor(0xFFE65100);
                break;
            case 3:
                tvFortaleza.setText("🟡 MEDIA");
                tvFortaleza.setTextColor(0xFFF57F17);
                break;
            case 4:
                if (pwd.length() >= 12) {
                    tvFortaleza.setText("🔵 MUY FUERTE");
                    tvFortaleza.setTextColor(0xFF0D47A1);
                } else {
                    tvFortaleza.setText("🟢 FUERTE");
                    tvFortaleza.setTextColor(0xFF1B5E20);
                }
                break;
        }
    }

    private void setRequisito(TextView tv, boolean cumplido, String texto) {
        if (tv == null) return;
        tv.setText((cumplido ? "✅ " : "❌ ") + texto);
        tv.setTextColor(cumplido ? 0xFF2E7D32 : 0xFFB71C1C);
    }

    private void evaluarCoincidencia() {
        if (tvCoinciden == null) return;
        String nueva = etNuevaContrasena.getText() != null ? etNuevaContrasena.getText().toString() : "";
        String conf  = etConfirmarContrasena.getText() != null ? etConfirmarContrasena.getText().toString() : "";
        if (conf.isEmpty()) {
            tvCoinciden.setVisibility(View.GONE);
            return;
        }
        tvCoinciden.setVisibility(View.VISIBLE);
        if (nueva.equals(conf)) {
            tvCoinciden.setText("✅ Las contraseñas coinciden");
            tvCoinciden.setTextColor(0xFF2E7D32);
        } else {
            tvCoinciden.setText("❌ Las contraseñas no coinciden");
            tvCoinciden.setTextColor(0xFFB71C1C);
        }
    }

    private void setupClicks() {
        btnCancelar.setOnClickListener(v -> finish());

        btnCambiar.setOnClickListener(v -> {
            String actual   = etContrasenaActual.getText() != null ? etContrasenaActual.getText().toString() : "";
            String nueva    = etNuevaContrasena.getText() != null ? etNuevaContrasena.getText().toString() : "";
            String confirmar = etConfirmarContrasena.getText() != null ? etConfirmarContrasena.getText().toString() : "";

            if (actual.isEmpty()) { etContrasenaActual.setError("Ingresa tu contraseña actual"); return; }
            if (nueva.length() < 8) { etNuevaContrasena.setError("Mínimo 8 caracteres"); return; }
            if (!nueva.equals(confirmar)) {
                etConfirmarContrasena.setError("Las contraseñas no coinciden"); return;
            }

            cambiarContrasena(actual, nueva);
        });
    }

    private void cambiarContrasena(String actual, String nueva) {
        progressBar.setVisibility(View.VISIBLE);
        btnCambiar.setEnabled(false);

        String email = sessionManager.getUserEmail();
        ApiService.CambiarContrasenaRequest req = new ApiService.CambiarContrasenaRequest(email, actual, nueva);

        apiService.cambiarContrasena(sessionManager.getUserId(), req, sessionManager.getBusinessId())
            .enqueue(new Callback<ApiResponse<Object>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                       @NonNull Response<ApiResponse<Object>> response) {
                    progressBar.setVisibility(View.GONE);
                    btnCambiar.setEnabled(true);

                    if (response.isSuccessful() && response.body() != null && response.body().success) {
                        Toast.makeText(CambiarContrasenaActivity.this,
                            "✅ Contraseña actualizada correctamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String msg = "Error al cambiar contraseña";
                        if (response.body() != null && response.body().message != null) {
                            msg = response.body().message;
                        }
                        Toast.makeText(CambiarContrasenaActivity.this, msg, Toast.LENGTH_LONG).show();
                    }
                }
                @Override
                public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    btnCambiar.setEnabled(true);
                    Toast.makeText(CambiarContrasenaActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
