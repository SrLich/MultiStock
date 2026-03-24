package cruz.moises.multistock;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.Categoria;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProductActivity extends AppCompatActivity {

    // ── Extras ─────────────────────────────────────────────────────────────
    public static final String EXTRA_PRODUCTO_ID    = "productoId";
    public static final String EXTRA_NOMBRE         = "nombre";
    public static final String EXTRA_SKU            = "sku";
    public static final String EXTRA_DESCRIPCION    = "descripcion";
    public static final String EXTRA_MARCA          = "marca";
    public static final String EXTRA_PRECIO_COMPRA  = "precioCompra";
    public static final String EXTRA_PRECIO_VENTA   = "precioVenta";
    public static final String EXTRA_STOCK_ACTUAL   = "stockActual";
    public static final String EXTRA_STOCK_MINIMO   = "stockMinimo";
    public static final String EXTRA_UNIDAD         = "unidad";
    public static final String EXTRA_CATEGORIA_ID   = "categoriaId";
    public static final String EXTRA_CATEGORIA_NOMBRE = "categoriaNombre";

    // ── Views ───────────────────────────────────────────────────────────────
    private TextView             tvNombreActual, tvSkuActual, tvStockActual, tvMargen;
    private TextInputLayout      tilNombre, tilCategoria, tilPrecioCompra, tilPrecioVenta, tilStockMinimo;
    private TextInputEditText    etNombre, etCategoria, etDescripcion, etMarca;
    private TextInputEditText    etPrecioCompra, etPrecioVenta, etStockMinimo;
    private AutoCompleteTextView spinnerUnidad;
    private ProgressBar          progressGuardar;
    private MaterialButton       btnGuardar, btnCancelar;

    // ── Data ────────────────────────────────────────────────────────────────
    private SessionManager       sessionManager;
    private ApiService           apiService;
    private int                  idNegocio, productoId;
    private final List<Categoria> categorias = new ArrayList<>();
    private int                  idCategoriaSeleccionada = 0;
    private final NumberFormat   fmt = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

    private static final String[] UNIDADES = {
            "pieza", "kg", "g", "litro", "ml", "caja", "paquete", "metro", "par", "docena"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        sessionManager = new SessionManager(this);
        apiService     = ApiClient.getApiService();
        idNegocio      = sessionManager.getBusinessId();

        if (!sessionManager.isOwner()) {
            Toast.makeText(this, "Solo el administrador puede editar productos",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindViews();
        setupToolbar();
        setupUnidadMedida();
        cargarDatosDelIntent();
        cargarCategorias();
        setupCalculoMargen();
        setupBotones();
    }

    private void bindViews() {
        tvNombreActual  = findViewById(R.id.tvNombreActual);
        tvSkuActual     = findViewById(R.id.tvSkuActual);
        tvStockActual   = findViewById(R.id.tvStockActual);
        tvMargen        = findViewById(R.id.tvMargen);
        tilNombre       = findViewById(R.id.tilNombre);
        tilCategoria    = findViewById(R.id.tilCategoria);
        tilPrecioCompra = findViewById(R.id.tilPrecioCompra);
        tilPrecioVenta  = findViewById(R.id.tilPrecioVenta);
        tilStockMinimo  = findViewById(R.id.tilStockMinimo);
        etNombre        = findViewById(R.id.etNombre);
        etCategoria     = findViewById(R.id.etCategoria);
        etDescripcion   = findViewById(R.id.etDescripcion);
        etMarca         = findViewById(R.id.etMarca);
        etPrecioCompra  = findViewById(R.id.etPrecioCompra);
        etPrecioVenta   = findViewById(R.id.etPrecioVenta);
        etStockMinimo   = findViewById(R.id.etStockMinimo);
        spinnerUnidad   = findViewById(R.id.spinnerUnidad);
        progressGuardar = findViewById(R.id.progressGuardar);
        btnGuardar      = findViewById(R.id.btnGuardar);
        btnCancelar     = findViewById(R.id.btnCancelar);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("✏️ Editar Producto");
        }
    }

    private void setupUnidadMedida() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, UNIDADES);
        spinnerUnidad.setAdapter(adapter);
        spinnerUnidad.setText("pieza", false);
    }

    private void cargarDatosDelIntent() {
        productoId = getIntent().getIntExtra(EXTRA_PRODUCTO_ID, 0);
        String nombre      = getIntent().getStringExtra(EXTRA_NOMBRE);
        String sku         = getIntent().getStringExtra(EXTRA_SKU);
        String descripcion = getIntent().getStringExtra(EXTRA_DESCRIPCION);
        String marca       = getIntent().getStringExtra(EXTRA_MARCA);
        double precioCompra= getIntent().getDoubleExtra(EXTRA_PRECIO_COMPRA, 0);
        double precioVenta = getIntent().getDoubleExtra(EXTRA_PRECIO_VENTA, 0);
        int    stockActual = getIntent().getIntExtra(EXTRA_STOCK_ACTUAL, 0);
        int    stockMinimo = getIntent().getIntExtra(EXTRA_STOCK_MINIMO, 5);
        String unidad      = getIntent().getStringExtra(EXTRA_UNIDAD);
        idCategoriaSeleccionada = getIntent().getIntExtra(EXTRA_CATEGORIA_ID, 0);
        String categoriaNombre  = getIntent().getStringExtra(EXTRA_CATEGORIA_NOMBRE);

        // Header
        tvNombreActual.setText(nombre != null ? nombre : "");
        tvSkuActual.setText("SKU: " + (sku != null ? sku : ""));
        tvStockActual.setText("Stock actual: " + stockActual + " unidades");

        // Campos editables
        etNombre.setText(nombre != null ? nombre : "");
        etDescripcion.setText(descripcion != null ? descripcion : "");
        etMarca.setText(marca != null ? marca : "");
        etPrecioCompra.setText(precioCompra > 0 ? String.valueOf(precioCompra) : "");
        etPrecioVenta.setText(precioVenta > 0 ? String.valueOf(precioVenta) : "");
        etStockMinimo.setText(String.valueOf(stockMinimo));
        etCategoria.setText(categoriaNombre != null ? categoriaNombre : "");

        if (unidad != null) spinnerUnidad.setText(unidad, false);
    }

    private void cargarCategorias() {
        apiService.getCategorias(idNegocio)
                .enqueue(new Callback<ApiResponse<List<Categoria>>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<List<Categoria>>> call,
                                           @NonNull Response<ApiResponse<List<Categoria>>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null) {
                            categorias.clear();
                            categorias.addAll(response.body().data);
                            etCategoria.setOnClickListener(v -> mostrarDialogoCategorias());
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<List<Categoria>>> call,
                                          @NonNull Throwable t) {}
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

    private void setupCalculoMargen() {
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                calcularMargen();
            }
        };
        etPrecioCompra.addTextChangedListener(watcher);
        etPrecioVenta.addTextChangedListener(watcher);
    }

    private void calcularMargen() {
        try {
            double compra = Double.parseDouble(Objects.requireNonNull(etPrecioCompra.getText()).toString());
            double venta  = Double.parseDouble(Objects.requireNonNull(etPrecioVenta.getText()).toString());
            double margen = venta - compra;
            double pct    = venta > 0 ? (margen / venta) * 100 : 0;
            tvMargen.setText(String.format(Locale.getDefault(),
                    "💎 Margen: %s (%.1f%%)", fmt.format(margen), pct));
            tvMargen.setTextColor(margen >= 0
                    ? getColor(R.color.success) : getColor(R.color.error));
        } catch (Exception e) {
            tvMargen.setText("");
        }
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

        // Advertencia si precio venta < compra
        double compra = Double.parseDouble(precioCompraStr);
        double venta  = Double.parseDouble(precioVentaStr);
        if (venta < compra) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("⚠️ Advertencia")
                .setMessage("El precio de venta ($" + venta + ") es menor al precio de compra ($" + compra + ").\n\nEsto significa pérdida en cada venta. ¿Deseas continuar?")
                .setPositiveButton("Sí, continuar", (d, w) -> enviarActualizacion(nombre, precioCompraStr, precioVentaStr))
                .setNegativeButton("Corregir", null)
                .show();
            return;
        }

        enviarActualizacion(nombre, precioCompraStr, precioVentaStr);
    }

    private void enviarActualizacion(String nombre, String precioCompraStr, String precioVentaStr) {
        setFormEnabled(false);
        progressGuardar.setVisibility(View.VISIBLE);

        ApiService.UpdateProductoRequest req = new ApiService.UpdateProductoRequest();
        req.nombre       = nombre;
        req.descripcion  = Objects.requireNonNull(etDescripcion.getText()).toString().trim();
        req.marca        = Objects.requireNonNull(etMarca.getText()).toString().trim();
        req.precioCompra = Double.parseDouble(precioCompraStr);
        req.precioVenta  = Double.parseDouble(precioVentaStr);
        req.idCategoria  = idCategoriaSeleccionada;
        req.unidadMedida = spinnerUnidad.getText().toString();
        req.cantidadMinima = parseIntSafe(
                Objects.requireNonNull(etStockMinimo.getText()).toString(), 5);

        apiService.updateProducto(productoId, req, idNegocio)
                .enqueue(new Callback<ApiResponse<Object>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                           @NonNull Response<ApiResponse<Object>> response) {
                        setFormEnabled(true);
                        progressGuardar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {
                            Toast.makeText(EditProductActivity.this,
                                    "✅ Producto actualizado correctamente",
                                    Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            String msg = response.body() != null
                                    ? response.body().message : "Error al actualizar";
                            Toast.makeText(EditProductActivity.this, msg, Toast.LENGTH_LONG).show();
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Object>> call,
                                          @NonNull Throwable t) {
                        setFormEnabled(true);
                        progressGuardar.setVisibility(View.GONE);
                        Toast.makeText(EditProductActivity.this,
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

    private int parseIntSafe(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}
