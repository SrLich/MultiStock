package cruz.moises.multistock;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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
import androidx.cardview.widget.CardView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.Producto;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterEntryActivity extends AppCompatActivity {

    // ── Views ──────────────────────────────────────────────────────────────
    private TextView         tvFolio, tvInfoProveedor;
    private TextView         tvNombreProductoSel, tvSkuProductoSel, tvStockProductoSel;
    private TextView         tvTotalCalculado, tvResumen;
    private AutoCompleteTextView spinnerProveedor;
    private TextInputEditText etBuscarProducto, etCantidad, etPrecioUnitario;
    private TextInputEditText etFecha, etHora, etNotas;
    private TextInputLayout  tilCantidad, tilPrecioUnitario;
    private CardView         cardProductoSeleccionado, cardResumen;
    private ProgressBar      progressGuardar;
    private MaterialButton   btnRegistrar, btnCancelar;

    // ── Data ───────────────────────────────────────────────────────────────
    private SessionManager   sessionManager;
    private ApiService       apiService;
    private int              idNegocio, idUsuario;
    private final NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

    private final List<ApiService.ProveedorResponse> proveedores = new ArrayList<>();
    private int    idProveedorSel = 0;
    private Producto productoSel  = null;

    // ── Intent extras (para preseleccionar producto desde inventario) ──────
    public static final String EXTRA_PRODUCTO_ID     = "productoId";
    public static final String EXTRA_PRODUCTO_NOMBRE = "productoNombre";
    public static final String EXTRA_PRODUCTO_SKU    = "productoSku";
    public static final String EXTRA_STOCK_ACTUAL    = "stockActual";
    public static final String EXTRA_STOCK_MIN       = "stockMin";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_entry);

        sessionManager = new SessionManager(this);
        apiService     = ApiClient.getApiService();
        idNegocio      = sessionManager.getBusinessId();
        idUsuario      = sessionManager.getUserId();

        bindViews();
        setupToolbar();
        setupFechaHoraActual();
        setupCalculoTotal();
        cargarFolio();
        cargarProveedores();
        setupBotones();

        // Si viene preseleccionado desde inventario
        if (getIntent().hasExtra(EXTRA_PRODUCTO_ID)) {
            preseleccionarProducto();
        }
    }

    private void bindViews() {
        tvFolio                = findViewById(R.id.tvFolio);
        tvInfoProveedor        = findViewById(R.id.tvInfoProveedor);
        spinnerProveedor       = findViewById(R.id.spinnerProveedor);
        etBuscarProducto       = findViewById(R.id.etBuscarProducto);
        cardProductoSeleccionado = findViewById(R.id.cardProductoSeleccionado);
        tvNombreProductoSel    = findViewById(R.id.tvNombreProductoSel);
        tvSkuProductoSel       = findViewById(R.id.tvSkuProductoSel);
        tvStockProductoSel     = findViewById(R.id.tvStockProductoSel);
        tilCantidad            = findViewById(R.id.tilCantidad);
        tilPrecioUnitario      = findViewById(R.id.tilPrecioUnitario);
        etCantidad             = findViewById(R.id.etCantidad);
        etPrecioUnitario       = findViewById(R.id.etPrecioUnitario);
        tvTotalCalculado       = findViewById(R.id.tvTotalCalculado);
        etFecha                = findViewById(R.id.etFecha);
        etHora                 = findViewById(R.id.etHora);
        etNotas                = findViewById(R.id.etNotas);
        cardResumen            = findViewById(R.id.cardResumen);
        tvResumen              = findViewById(R.id.tvResumen);
        progressGuardar        = findViewById(R.id.progressGuardar);
        btnRegistrar           = findViewById(R.id.btnRegistrar);
        btnCancelar            = findViewById(R.id.btnCancelar);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    private void setupFechaHoraActual() {
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat fmtFecha = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        SimpleDateFormat fmtHora  = new SimpleDateFormat("HH:mm",      Locale.getDefault());
        etFecha.setText(fmtFecha.format(cal.getTime()));
        etHora.setText(fmtHora.format(cal.getTime()));

        etFecha.setOnClickListener(v -> {
            DatePickerDialog dpd = new DatePickerDialog(this,
                (view, y, m, d) -> etFecha.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", d, m+1, y)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
            dpd.show();
        });

        etHora.setOnClickListener(v -> {
            TimePickerDialog tpd = new TimePickerDialog(this,
                (view, h, min) -> etHora.setText(String.format(Locale.getDefault(), "%02d:%02d", h, min)),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true);
            tpd.show();
        });
    }

    private void setupCalculoTotal() {
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                calcularTotal();
                actualizarResumen();
            }
        };
        etCantidad.addTextChangedListener(watcher);
        etPrecioUnitario.addTextChangedListener(watcher);
    }

    private void calcularTotal() {
        try {
            int     cant  = Integer.parseInt(Objects.requireNonNull(etCantidad.getText()).toString().trim());
            double  precio = Double.parseDouble(Objects.requireNonNull(etPrecioUnitario.getText()).toString().trim());
            tvTotalCalculado.setText("💵  TOTAL: " + fmt.format(cant * precio));
        } catch (Exception e) {
            tvTotalCalculado.setText("💵  TOTAL: $0.00");
        }
    }

    private void cargarFolio() {
        apiService.getFolioPreview("entrada", idNegocio)
                .enqueue(new Callback<ApiResponse<ApiService.FolioResponse>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<ApiService.FolioResponse>> call,
                                           @NonNull Response<ApiResponse<ApiService.FolioResponse>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null) {
                            tvFolio.setText(response.body().data.folio);
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<ApiService.FolioResponse>> call,
                                          @NonNull Throwable t) { /* silencioso */ }
                });
    }

    private void cargarProveedores() {
        apiService.getProveedores(idNegocio)
                .enqueue(new Callback<ApiResponse<List<ApiService.ProveedorResponse>>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiResponse<List<ApiService.ProveedorResponse>>> call,
                            @NonNull Response<ApiResponse<List<ApiService.ProveedorResponse>>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null) {
                            proveedores.clear();
                            proveedores.addAll(response.body().data);

                            List<String> nombres = new ArrayList<>();
                            for (ApiService.ProveedorResponse p : proveedores) nombres.add(p.nombre);

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    RegisterEntryActivity.this,
                                    android.R.layout.simple_dropdown_item_1line, nombres);
                            spinnerProveedor.setAdapter(adapter);

                            spinnerProveedor.setOnItemClickListener((parent, v, pos, id) -> {
                                if (pos < proveedores.size()) {
                                    ApiService.ProveedorResponse prov = proveedores.get(pos);
                                    idProveedorSel = prov.idProveedor;
                                    String info = "";
                                    if (prov.telefono != null && !prov.telefono.isEmpty())
                                        info += "📞 " + prov.telefono;
                                    if (prov.correo != null && !prov.correo.isEmpty())
                                        info += (info.isEmpty() ? "" : "  |  ") + "📧 " + prov.correo;
                                    tvInfoProveedor.setText(info);
                                    tvInfoProveedor.setVisibility(info.isEmpty() ? View.GONE : View.VISIBLE);
                                }
                            });
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<List<ApiService.ProveedorResponse>>> call,
                                          @NonNull Throwable t) {
                        Toast.makeText(RegisterEntryActivity.this,
                                "No se pudieron cargar los proveedores", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void preseleccionarProducto() {
        int    id     = getIntent().getIntExtra(EXTRA_PRODUCTO_ID, 0);
        String nombre = getIntent().getStringExtra(EXTRA_PRODUCTO_NOMBRE);
        String sku    = getIntent().getStringExtra(EXTRA_PRODUCTO_SKU);
        int    stock  = getIntent().getIntExtra(EXTRA_STOCK_ACTUAL, 0);
        int    min    = getIntent().getIntExtra(EXTRA_STOCK_MIN, 0);

        // Crear Producto temporal
        productoSel = new Producto();
        productoSel.idProducto    = id;
        productoSel.nombre        = nombre != null ? nombre : "";
        productoSel.sku           = sku != null ? sku : "";
        productoSel.cantidadActual = stock;
        productoSel.cantidadMinima = min;

        mostrarProductoSeleccionado();
        etBuscarProducto.setText(nombre);
    }

    private void mostrarProductoSeleccionado() {
        if (productoSel == null) return;

        tvNombreProductoSel.setText(productoSel.nombre);
        tvSkuProductoSel.setText("SKU: " + productoSel.sku);

        String estadoStock;
        int color;
        if (productoSel.cantidadActual == 0) {
            estadoStock = "❌ Sin stock";
            color = getColor(R.color.error);
        } else if (productoSel.cantidadActual < productoSel.cantidadMinima) {
            estadoStock = "⚠️ Stock bajo: " + productoSel.cantidadActual + " unidades (mín: " + productoSel.cantidadMinima + ")";
            color = getColor(R.color.warning);
        } else {
            estadoStock = "✅ Stock: " + productoSel.cantidadActual + " unidades";
            color = getColor(R.color.success);
        }
        tvStockProductoSel.setText(estadoStock);
        tvStockProductoSel.setTextColor(color);

        cardProductoSeleccionado.setVisibility(View.VISIBLE);

        // Sugerir cantidad para alcanzar mínimo
        int cantidadSugerida = Math.max(1, productoSel.cantidadMinima - productoSel.cantidadActual + 5);
        etCantidad.setText(String.valueOf(cantidadSugerida));

        actualizarResumen();
    }

    private void actualizarResumen() {
        if (productoSel == null) return;
        try {
            int cant = Integer.parseInt(Objects.requireNonNull(etCantidad.getText()).toString().trim());
            int nuevo = productoSel.cantidadActual + cant;
            String resumen = "• Stock actual: " + productoSel.cantidadActual + " unidades\n"
                    + "• Después de esta entrada: " + nuevo + " unidades (+" + cant + ")\n"
                    + (nuevo >= productoSel.cantidadMinima
                        ? "• ✅ Alcanzará el stock mínimo (" + productoSel.cantidadMinima + ")"
                        : "• ⚠️ Aún por debajo del mínimo (" + productoSel.cantidadMinima + ")");
            tvResumen.setText(resumen);
            cardResumen.setVisibility(View.VISIBLE);
        } catch (Exception e) { /* ignore */ }
    }

    private void setupBotones() {
        // Buscar producto al escribir
        etBuscarProducto.setOnEditorActionListener((v, actionId, event) -> {
            buscarProducto(Objects.requireNonNull(etBuscarProducto.getText()).toString().trim());
            return true;
        });

        btnRegistrar.setOnClickListener(v -> validarYRegistrar());
        btnCancelar.setOnClickListener(v -> finish());
    }

    private void buscarProducto(String query) {
        if (query.isEmpty()) return;
        apiService.getProductos(idNegocio, query, null, 1, 10)
                .enqueue(new Callback<ApiResponse<ApiService.ProductosPageResponse>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiResponse<ApiService.ProductosPageResponse>> call,
                            @NonNull Response<ApiResponse<ApiService.ProductosPageResponse>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null
                                && !response.body().data.productos.isEmpty()) {
                            // Tomar el primer resultado
                            Producto p = response.body().data.productos.get(0);
                            productoSel = p;
                            mostrarProductoSeleccionado();
                        } else {
                            Toast.makeText(RegisterEntryActivity.this,
                                    "Producto no encontrado", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<ApiService.ProductosPageResponse>> call,
                                          @NonNull Throwable t) {
                        Toast.makeText(RegisterEntryActivity.this,
                                "Error al buscar", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void validarYRegistrar() {
        if (productoSel == null) {
            Toast.makeText(this, "Selecciona un producto", Toast.LENGTH_SHORT).show();
            return;
        }
        String cantStr   = Objects.requireNonNull(etCantidad.getText()).toString().trim();
        String precioStr = Objects.requireNonNull(etPrecioUnitario.getText()).toString().trim();

        if (cantStr.isEmpty() || Integer.parseInt(cantStr) <= 0) {
            tilCantidad.setError("La cantidad debe ser mayor a 0"); return;
        }
        tilCantidad.setError(null);
        if (precioStr.isEmpty() || Double.parseDouble(precioStr) <= 0) {
            tilPrecioUnitario.setError("El precio debe ser mayor a 0"); return;
        }
        tilPrecioUnitario.setError(null);

        // Convertir fecha de dd/MM/yyyy a yyyy-MM-dd para la API
        String fechaDisplay = Objects.requireNonNull(etFecha.getText()).toString();
        String fechaApi = convertirFecha(fechaDisplay);

        ApiService.RegistrarEntradaRequest req = new ApiService.RegistrarEntradaRequest();
        req.idProducto     = productoSel.idProducto;
        req.idProveedor    = idProveedorSel;
        req.cantidad       = Integer.parseInt(cantStr);
        req.precioUnitario = Double.parseDouble(precioStr);
        req.fecha          = fechaApi;
        req.hora           = Objects.requireNonNull(etHora.getText()).toString();
        req.notas          = Objects.requireNonNull(etNotas.getText()).toString().trim();

        enviarEntrada(req);
    }

    private void enviarEntrada(ApiService.RegistrarEntradaRequest req) {
        setFormEnabled(false);
        progressGuardar.setVisibility(View.VISIBLE);

        apiService.registrarEntrada(req, idNegocio, idUsuario)
                .enqueue(new Callback<ApiResponse<ApiService.MovimientoResult>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiResponse<ApiService.MovimientoResult>> call,
                            @NonNull Response<ApiResponse<ApiService.MovimientoResult>> response) {
                        setFormEnabled(true);
                        progressGuardar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {
                            ApiService.MovimientoResult r = response.body().data;
                            Toast.makeText(RegisterEntryActivity.this,
                                    "✅ Entrada registrada: " + (r != null ? r.folio : ""),
                                    Toast.LENGTH_LONG).show();
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            String msg = response.body() != null ? response.body().message : "Error";
                            Toast.makeText(RegisterEntryActivity.this, msg, Toast.LENGTH_LONG).show();
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<ApiService.MovimientoResult>> call,
                                          @NonNull Throwable t) {
                        setFormEnabled(true);
                        progressGuardar.setVisibility(View.GONE);
                        Toast.makeText(RegisterEntryActivity.this,
                                "Error de conexión", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setFormEnabled(boolean enabled) {
        btnRegistrar.setEnabled(enabled);
        btnCancelar.setEnabled(enabled);
    }

    private String convertirFecha(String fechaDisplay) {
        try {
            String[] parts = fechaDisplay.split("/");
            return parts[2] + "-" + parts[1] + "-" + parts[0];
        } catch (Exception e) {
            return new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(new java.util.Date());
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
