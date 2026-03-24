package cruz.moises.multistock;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputEditText;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DatosNegocioActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private ApiService     apiService;
    private boolean        isOwner;

    private TextInputEditText etNombreNegocio, etEmailNegocio, etTelefonoNegocio,
                               etDireccion, etRfc;
    private TextView tvTipoNegocio, tvCodigoNegocio;
    private Button   btnGuardar, btnCancelar;
    private View     progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_datos_negocio);

        sessionManager = new SessionManager(this);
        apiService     = ApiClient.getApiService();
        isOwner        = sessionManager.isOwner();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isOwner ? "Datos del Negocio" : "Información del Negocio");
        }

        bindViews();
        // ── IMPORTANTE: primero cargar desde API para tener datos actuales ──
        cargarDatosDesdeApi();
        configurarModo();
        setupClicks();
    }

    private void bindViews() {
        etNombreNegocio   = findViewById(R.id.etNombreNegocio);
        etEmailNegocio    = findViewById(R.id.etEmailNegocio);
        etTelefonoNegocio = findViewById(R.id.etTelefonoNegocio);
        etDireccion       = findViewById(R.id.etDireccion);
        etRfc             = findViewById(R.id.etRfc);
        tvTipoNegocio     = findViewById(R.id.tvTipoNegocio);
        tvCodigoNegocio   = findViewById(R.id.tvCodigoNegocio);
        btnGuardar        = findViewById(R.id.btnGuardar);
        btnCancelar       = findViewById(R.id.btnCancelar);
        progressBar       = findViewById(R.id.progressBar);
    }

    // ── Carga los datos actuales del negocio desde la API ──────────────────
    private void cargarDatosDesdeApi() {
        // Pre-llenar con lo que ya tenemos en sesión mientras carga
        etNombreNegocio.setText(sessionManager.getBusinessName());
        tvTipoNegocio.setText(sessionManager.getBusinessType());
        tvCodigoNegocio.setText(sessionManager.getBusinessCode());

        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        apiService.getNegocio(sessionManager.getBusinessId())
            .enqueue(new Callback<ApiResponse<NegocioDetalleResponse>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<NegocioDetalleResponse>> call,
                                       @NonNull Response<ApiResponse<NegocioDetalleResponse>> response) {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);

                    if (response.isSuccessful() && response.body() != null
                            && response.body().success && response.body().data != null) {
                        NegocioDetalleResponse n = response.body().data;
                        etNombreNegocio.setText(n.nombre != null ? n.nombre : "");
                        etEmailNegocio.setText(n.emailNegocio != null ? n.emailNegocio : "");
                        etTelefonoNegocio.setText(n.telefonoNegocio != null ? n.telefonoNegocio : "");
                        etDireccion.setText(n.direccion != null ? n.direccion : "");
                        etRfc.setText(n.rfc != null ? n.rfc : "");
                        tvTipoNegocio.setText(n.tipo != null ? n.tipo : "");
                        tvCodigoNegocio.setText(n.codigoUnico != null ? n.codigoUnico : "");
                    }
                    // Si falla la API, los campos de sesión ya están pre-llenados arriba
                }
                @Override
                public void onFailure(@NonNull Call<ApiResponse<NegocioDetalleResponse>> call,
                                      @NonNull Throwable t) {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    // Silencioso — los campos de sesión ya están pre-llenados
                }
            });
    }

    private void configurarModo() {
        if (!isOwner) {
            etNombreNegocio.setEnabled(false);
            etEmailNegocio.setEnabled(false);
            etTelefonoNegocio.setEnabled(false);
            etDireccion.setEnabled(false);
            etRfc.setEnabled(false);
            btnGuardar.setVisibility(View.GONE);
            btnCancelar.setText("Cerrar");
            View rowCodigo = findViewById(R.id.rowCodigo);
            if (rowCodigo != null) rowCodigo.setVisibility(View.GONE);
        }
    }

    private void setupClicks() {
        btnCancelar.setOnClickListener(v -> finish());

        if (isOwner) {
            View rowCodigo = findViewById(R.id.rowCodigo);
            if (rowCodigo != null) {
                rowCodigo.setOnClickListener(v -> {
                    String codigo = tvCodigoNegocio.getText().toString();
                    ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    cb.setPrimaryClip(ClipData.newPlainText("Código", codigo));
                    Toast.makeText(this, "✅ Código copiado", Toast.LENGTH_SHORT).show();
                });
            }

            btnGuardar.setOnClickListener(v -> {
                String nombre = etNombreNegocio.getText() != null
                    ? etNombreNegocio.getText().toString().trim() : "";
                if (nombre.isEmpty()) {
                    etNombreNegocio.setError("El nombre es requerido");
                    return;
                }
                guardarDatos(nombre);
            });
        }
    }

    private void guardarDatos(String nombre) {
        progressBar.setVisibility(View.VISIBLE);
        btnGuardar.setEnabled(false);

        String email    = etEmailNegocio.getText()    != null ? etEmailNegocio.getText().toString().trim()    : "";
        String telefono = etTelefonoNegocio.getText() != null ? etTelefonoNegocio.getText().toString().trim() : "";
        String direccion= etDireccion.getText()       != null ? etDireccion.getText().toString().trim()       : "";
        String rfc      = etRfc.getText()             != null ? etRfc.getText().toString().trim()             : "";

        ApiService.ActualizarNegocioRequest req =
            new ApiService.ActualizarNegocioRequest(nombre, email, telefono, direccion, rfc);

        apiService.actualizarNegocio(sessionManager.getBusinessId(), req)
            .enqueue(new Callback<ApiResponse<Object>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                       @NonNull Response<ApiResponse<Object>> response) {
                    progressBar.setVisibility(View.GONE);
                    btnGuardar.setEnabled(true);

                    if (response.isSuccessful() && response.body() != null && response.body().success) {
                        // Actualizar nombre en SessionManager
                        sessionManager.createLoginSession(
                            sessionManager.getUserId(),
                            sessionManager.getUserName(),
                            sessionManager.getUserEmail(),
                            sessionManager.getUserRole(),
                            sessionManager.getUserPhone(),
                            sessionManager.getBusinessId(),
                            nombre,
                            sessionManager.getBusinessType(),
                            sessionManager.getBusinessCode(),
                            sessionManager.getAuthToken(),
                                ""
                        );
                        Toast.makeText(DatosNegocioActivity.this,
                            "✅ Datos del negocio actualizados", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String msg = "Error al actualizar";
                        if (response.body() != null && response.body().message != null)
                            msg = response.body().message;
                        Toast.makeText(DatosNegocioActivity.this, msg, Toast.LENGTH_LONG).show();
                    }
                }
                @Override
                public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    btnGuardar.setEnabled(true);
                    Toast.makeText(DatosNegocioActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }

    // ── Clase de respuesta interna ──────────────────────────────────────────
    public static class NegocioDetalleResponse {
        public int    idNegocio;
        public String nombre;
        public String tipo;
        public String emailNegocio;
        public String telefonoNegocio;
        public String direccion;
        public String codigoUnico;
        public String rfc;
        public String fechaRegistro;
    }
}
