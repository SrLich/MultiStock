package cruz.moises.multistock;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.Categoria;
import cruz.moises.multistock.models.Producto;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddProductActivity extends AppCompatActivity {

    // ── Views ──────────────────────────────────────────────────────────────
    private TextInputLayout   tilNombre, tilPrecioCompra, tilPrecioVenta;
    private TextInputLayout   tilCantidadInicial, tilCantidadMinima;
    private TextInputEditText etNombre, etDescripcion, etMarca;
    private TextInputEditText etPrecioCompra, etPrecioVenta;
    private TextInputEditText etCantidadInicial, etCantidadMinima;
    private TextInputEditText etCategoria;
    private AutoCompleteTextView spinnerUnidad;
    private ProgressBar       progressGuardar;
    private MaterialButton    btnGuardar, btnCancelar;

    // ── Data ───────────────────────────────────────────────────────────────
    private SessionManager    sessionManager;
    private ApiService        apiService;
    private int               idNegocio;
    private final List<Categoria> categorias = new ArrayList<>();
    private int               idCategoriaSeleccionada = 0;

    private static final String[] UNIDADES = {
            "pieza", "kg", "g", "litro", "ml", "caja", "paquete", "metro", "par", "docena"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        sessionManager = new SessionManager(this);
        apiService     = ApiClient.getApiService();
        idNegocio      = sessionManager.getBusinessId();

        if (!sessionManager.isOwner()) {
            Toast.makeText(this, "Solo el administrador puede agregar productos",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindViews();
        setupToolbar();
        setupUnidadMedida();
        cargarCategorias();
        setupBotones();
    }

    private void bindViews() {
        tilNombre          = findViewById(R.id.tilNombre);
        tilPrecioCompra    = findViewById(R.id.tilPrecioCompra);
        tilPrecioVenta     = findViewById(R.id.tilPrecioVenta);
        tilCantidadInicial = findViewById(R.id.tilCantidadInicial);
        tilCantidadMinima  = findViewById(R.id.tilCantidadMinima);
        etNombre           = findViewById(R.id.etNombre);
        etDescripcion      = findViewById(R.id.etDescripcion);
        etMarca            = findViewById(R.id.etMarca);
        etPrecioCompra     = findViewById(R.id.etPrecioCompra);
        etPrecioVenta      = findViewById(R.id.etPrecioVenta);
        etCantidadInicial  = findViewById(R.id.etCantidadInicial);
        etCantidadMinima   = findViewById(R.id.etCantidadMinima);
        etCategoria        = findViewById(R.id.etCategoria);
        spinnerUnidad      = findViewById(R.id.spinnerUnidad);
        progressGuardar    = findViewById(R.id.progressGuardar);
        btnGuardar         = findViewById(R.id.btnGuardarProducto);
        btnCancelar        = findViewById(R.id.btnCancelar);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    private void setupUnidadMedida() {
        ArrayAdapter<String> unidadAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, UNIDADES);
        spinnerUnidad.setAdapter(unidadAdapter);
        spinnerUnidad.setText("pieza", false);
    }

    private void cargarCategorias() {
        apiService.getCategorias(idNegocio)
                .enqueue(new Callback<ApiResponse<List<Categoria>>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiResponse<List<Categoria>>> call,
                            @NonNull Response<ApiResponse<List<Categoria>>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {
                            categorias.clear();
                            if (response.body().data != null)
                                categorias.addAll(response.body().data);

                            if (!categorias.isEmpty()) {
                                etCategoria.setText(categorias.get(0).nombre);
                                idCategoriaSeleccionada = categorias.get(0).idCategoria;
                            }

                            etCategoria.setOnClickListener(v -> mostrarDialogoCategorias());
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<List<Categoria>>> call,
                                          @NonNull Throwable t) {
                        Toast.makeText(AddProductActivity.this,
                                "No se pudieron cargar las categorías",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void mostrarDialogoCategorias() {
        if (categorias.isEmpty()) {
            Toast.makeText(this, "No hay categorías disponibles", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] nombres = new String[categorias.size()];
        for (int i = 0; i < categorias.size(); i++) nombres[i] = categorias.get(i).nombre;

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Seleccionar categoría")
                .setItems(nombres, (dialog, which) -> {
                    etCategoria.setText(categorias.get(which).nombre);
                    idCategoriaSeleccionada = categorias.get(which).idCategoria;
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void setupBotones() {
        btnGuardar.setOnClickListener(v -> validarYGuardar());
        btnCancelar.setOnClickListener(v -> finish());
    }

    private void validarYGuardar() {
        boolean valido = true;

        String nombre = Objects.requireNonNull(etNombre.getText()).toString().trim();
        if (nombre.isEmpty()) {
            tilNombre.setError("El nombre es requerido");
            valido = false;
        } else tilNombre.setError(null);

        String precioCompraStr = Objects.requireNonNull(etPrecioCompra.getText()).toString().trim();
        if (precioCompraStr.isEmpty()) {
            tilPrecioCompra.setError("El precio de compra es requerido");
            valido = false;
        } else tilPrecioCompra.setError(null);

        String precioVentaStr = Objects.requireNonNull(etPrecioVenta.getText()).toString().trim();
        if (precioVentaStr.isEmpty()) {
            tilPrecioVenta.setError("El precio de venta es requerido");
            valido = false;
        } else tilPrecioVenta.setError(null);

        if (!valido) return;

        ApiService.CreateProductoRequest req = new ApiService.CreateProductoRequest();
        req.nombre          = nombre;
        req.descripcion     = Objects.requireNonNull(etDescripcion.getText()).toString().trim();
        req.sku             = "";   // se genera automáticamente en la API
        req.marca           = Objects.requireNonNull(etMarca.getText()).toString().trim();
        req.precioCompra    = Double.parseDouble(precioCompraStr);
        req.precioVenta     = Double.parseDouble(precioVentaStr);
        req.idCategoria     = idCategoriaSeleccionada;
        req.unidadMedida    = spinnerUnidad.getText().toString();
        req.cantidadInicial = parseIntSafe(
                Objects.requireNonNull(etCantidadInicial.getText()).toString(), 0);
        req.cantidadMinima  = parseIntSafe(
                Objects.requireNonNull(etCantidadMinima.getText()).toString(), 5);

        guardarProducto(req);
    }

    private void guardarProducto(ApiService.CreateProductoRequest req) {
        setFormEnabled(false);
        progressGuardar.setVisibility(View.VISIBLE);

        apiService.createProducto(req, idNegocio)
                .enqueue(new Callback<ApiResponse<Producto>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiResponse<Producto>> call,
                            @NonNull Response<ApiResponse<Producto>> response) {
                        setFormEnabled(true);
                        progressGuardar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {
                            Toast.makeText(AddProductActivity.this,
                                    "✅ Producto creado correctamente",
                                    Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            String msg = response.body() != null
                                    ? response.body().message : "Error al crear producto";
                            Toast.makeText(AddProductActivity.this, msg, Toast.LENGTH_LONG).show();
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Producto>> call,
                                          @NonNull Throwable t) {
                        setFormEnabled(true);
                        progressGuardar.setVisibility(View.GONE);
                        Toast.makeText(AddProductActivity.this,
                                "Error de conexión", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setFormEnabled(boolean enabled) {
        btnGuardar.setEnabled(enabled);
        btnCancelar.setEnabled(enabled);
        etNombre.setEnabled(enabled);
        etPrecioCompra.setEnabled(enabled);
        etPrecioVenta.setEnabled(enabled);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }

    private int parseIntSafe(String s, int defaultVal) {
        try { return Integer.parseInt(s); } catch (Exception e) { return defaultVal; }
    }
}
