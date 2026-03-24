package cruz.moises.multistock;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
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

public class RegisterSaleActivity extends AppCompatActivity {

    // ── Views ──────────────────────────────────────────────────────────────
    private TextView         tvFolio, tvNombreProductoSel, tvSkuProductoSel;
    private TextView         tvStockProductoSel, tvTotalCalculado, tvResumen;
    private TextInputEditText etBuscarProducto, etCantidad, etPrecioUnitario;
    private TextInputEditText etFecha, etHora, etNotas;
    private TextInputLayout  tilCantidad, tilPrecioUnitario;
    private CardView         cardProductoSeleccionado, cardResumen;
    private ProgressBar      progressGuardar;
    private MaterialButton   btnRegistrar, btnCancelar;

    // ── Data ───────────────────────────────────────────────────────────────
    private SessionManager sessionManager;
    private ApiService     apiService;
    private int            idNegocio, idUsuario;
    private Producto       productoSel = null;
    private final NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

    public static final String EXTRA_PRODUCTO_ID     = "productoId";
    public static final String EXTRA_PRODUCTO_NOMBRE = "productoNombre";
    public static final String EXTRA_PRODUCTO_SKU    = "productoSku";
    public static final String EXTRA_PRECIO_VENTA    = "precioVenta";
    public static final String EXTRA_STOCK_ACTUAL    = "stockActual";
    public static final String EXTRA_STOCK_MIN       = "stockMin";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_sale);

        sessionManager = new SessionManager(this);
        apiService     = ApiClient.getApiService();
        idNegocio      = sessionManager.getBusinessId();
        idUsuario      = sessionManager.getUserId();

        bindViews();
        setupToolbar();
        setupFechaHoraActual();
        setupCalculoTotal();
        cargarFolio();
        setupBotones();

        if (getIntent().hasExtra(EXTRA_PRODUCTO_ID)) {
            preseleccionarProducto();
        }
    }

    private void bindViews() {
        tvFolio                  = findViewById(R.id.tvFolio);
        etBuscarProducto         = findViewById(R.id.etBuscarProducto);
        cardProductoSeleccionado = findViewById(R.id.cardProductoSeleccionado);
        tvNombreProductoSel      = findViewById(R.id.tvNombreProductoSel);
        tvSkuProductoSel         = findViewById(R.id.tvSkuProductoSel);
        tvStockProductoSel       = findViewById(R.id.tvStockProductoSel);
        tilCantidad              = findViewById(R.id.tilCantidad);
        tilPrecioUnitario        = findViewById(R.id.tilPrecioUnitario);
        etCantidad               = findViewById(R.id.etCantidad);
        etPrecioUnitario         = findViewById(R.id.etPrecioUnitario);
        tvTotalCalculado         = findViewById(R.id.tvTotalCalculado);
        etFecha                  = findViewById(R.id.etFecha);
        etHora                   = findViewById(R.id.etHora);
        etNotas                  = findViewById(R.id.etNotas);
        cardResumen              = findViewById(R.id.cardResumen);
        tvResumen                = findViewById(R.id.tvResumen);
        progressGuardar          = findViewById(R.id.progressGuardar);
        btnRegistrar             = findViewById(R.id.btnRegistrar);
        btnCancelar              = findViewById(R.id.btnCancelar);
    }

    private void setupToolbar() {
        Toolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    private void setupFechaHoraActual() {
        Calendar cal = Calendar.getInstance();
        etFecha.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.getTime()));
        etHora.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(cal.getTime()));

        etFecha.setOnClickListener(v -> new DatePickerDialog(this,
            (view, y, m, d) -> etFecha.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", d, m+1, y)),
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show());

        etHora.setOnClickListener(v -> new TimePickerDialog(this,
            (view, h, min) -> etHora.setText(String.format(Locale.getDefault(), "%02d:%02d", h, min)),
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show());
    }

    private void setupCalculoTotal() {
        TextWatcher w = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                calcularTotal(); actualizarResumen();
            }
        };
        etCantidad.addTextChangedListener(w);
        etPrecioUnitario.addTextChangedListener(w);
    }

    private void calcularTotal() {
        try {
            int    cant   = Integer.parseInt(Objects.requireNonNull(etCantidad.getText()).toString());
            double precio = Double.parseDouble(Objects.requireNonNull(etPrecioUnitario.getText()).toString());

            // Validar stock
            if (productoSel != null && cant > productoSel.cantidadActual) {
                tilCantidad.setError("⚠️ Stock insuficiente (" + productoSel.cantidadActual + " disponibles)");
            } else {
                tilCantidad.setError(null);
            }
            tvTotalCalculado.setText("💵  TOTAL: " + fmt.format(cant * precio));
        } catch (Exception e) {
            tvTotalCalculado.setText("💵  TOTAL: $0.00");
        }
    }

    private void actualizarResumen() {
        if (productoSel == null) return;
        try {
            int cant  = Integer.parseInt(Objects.requireNonNull(etCantidad.getText()).toString());
            int nuevo = productoSel.cantidadActual - cant;
            String ok    = nuevo >= 0 ? (nuevo >= productoSel.cantidadMinima ? " ✅" : " ⚠️") : " ❌";
            String resumen = "• Stock actual: " + productoSel.cantidadActual + " unidades\n"
                    + "• Después de la venta: " + Math.max(0, nuevo) + " unidades (-" + cant + ")" + ok + "\n"
                    + "• Stock mínimo: " + productoSel.cantidadMinima + " unidades";
            tvResumen.setText(resumen);
            cardResumen.setVisibility(View.VISIBLE);
        } catch (Exception e) { /* ignore */ }
    }

    private void cargarFolio() {
        apiService.getFolioPreview("salida", idNegocio)
                .enqueue(new Callback<ApiResponse<ApiService.FolioResponse>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<ApiService.FolioResponse>> call,
                                           @NonNull Response<ApiResponse<ApiService.FolioResponse>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null)
                            tvFolio.setText(response.body().data.folio);
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<ApiService.FolioResponse>> call,
                                          @NonNull Throwable t) {}
                });
    }

    private void preseleccionarProducto() {
        productoSel = new Producto();
        productoSel.idProducto     = getIntent().getIntExtra(EXTRA_PRODUCTO_ID, 0);
        productoSel.nombre         = getIntent().getStringExtra(EXTRA_PRODUCTO_NOMBRE) != null
                                      ? getIntent().getStringExtra(EXTRA_PRODUCTO_NOMBRE) : "";
        productoSel.sku            = getIntent().getStringExtra(EXTRA_PRODUCTO_SKU) != null
                                      ? getIntent().getStringExtra(EXTRA_PRODUCTO_SKU) : "";
        productoSel.precioVenta    = getIntent().getDoubleExtra(EXTRA_PRECIO_VENTA, 0);
        productoSel.cantidadActual = getIntent().getIntExtra(EXTRA_STOCK_ACTUAL, 0);
        productoSel.cantidadMinima = getIntent().getIntExtra(EXTRA_STOCK_MIN, 0);
        mostrarProductoSeleccionado();
        etBuscarProducto.setText(productoSel.nombre);
    }

    private void mostrarProductoSeleccionado() {
        if (productoSel == null) return;
        tvNombreProductoSel.setText(productoSel.nombre);
        tvSkuProductoSel.setText("SKU: " + productoSel.sku);

        if (productoSel.cantidadActual <= 0) {
            tvStockProductoSel.setText("❌ Sin stock disponible");
            tvStockProductoSel.setTextColor(getColor(R.color.error));
            btnRegistrar.setEnabled(false);
        } else {
            tvStockProductoSel.setText("📊 Stock disponible: " + productoSel.cantidadActual
                    + " unidades  |  💰 Precio: " + fmt.format(productoSel.precioVenta));
            tvStockProductoSel.setTextColor(getColor(R.color.success));
            btnRegistrar.setEnabled(true);
        }

        cardProductoSeleccionado.setVisibility(View.VISIBLE);

        // Prellenar precio de venta
        if (productoSel.precioVenta > 0)
            etPrecioUnitario.setText(String.valueOf(productoSel.precioVenta));

        etCantidad.setText("1");
        actualizarResumen();
    }

    private void setupBotones() {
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
                    public void onResponse(@NonNull Call<ApiResponse<ApiService.ProductosPageResponse>> call,
                                           @NonNull Response<ApiResponse<ApiService.ProductosPageResponse>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null
                                && !response.body().data.productos.isEmpty()) {
                            productoSel = response.body().data.productos.get(0);
                            mostrarProductoSeleccionado();
                        } else {
                            Toast.makeText(RegisterSaleActivity.this, "Producto no encontrado", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<ApiService.ProductosPageResponse>> call,
                                          @NonNull Throwable t) {
                        Toast.makeText(RegisterSaleActivity.this, "Error al buscar", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void validarYRegistrar() {
        if (productoSel == null) { Toast.makeText(this, "Selecciona un producto", Toast.LENGTH_SHORT).show(); return; }

        String cantStr   = Objects.requireNonNull(etCantidad.getText()).toString().trim();
        String precioStr = Objects.requireNonNull(etPrecioUnitario.getText()).toString().trim();

        if (cantStr.isEmpty() || Integer.parseInt(cantStr) <= 0) {
            tilCantidad.setError("La cantidad debe ser mayor a 0"); return;
        }
        int cant = Integer.parseInt(cantStr);
        if (cant > productoSel.cantidadActual) {
            tilCantidad.setError("Stock insuficiente. Disponible: " + productoSel.cantidadActual); return;
        }
        tilCantidad.setError(null);

        if (precioStr.isEmpty() || Double.parseDouble(precioStr) <= 0) {
            tilPrecioUnitario.setError("El precio debe ser mayor a 0"); return;
        }
        tilPrecioUnitario.setError(null);

        // Confirmación
        double total = cant * Double.parseDouble(precioStr);
        new AlertDialog.Builder(this)
            .setTitle("Confirmar venta")
            .setMessage("¿Registrar venta de " + cant + " x " + productoSel.nombre
                    + " por " + fmt.format(total) + "?")
            .setPositiveButton("Sí, registrar", (d, w) -> {
                ApiService.RegistrarSalidaRequest req = new ApiService.RegistrarSalidaRequest();
                req.idProducto     = productoSel.idProducto;
                req.cantidad       = cant;
                req.precioUnitario = Double.parseDouble(precioStr);
                req.fecha          = convertirFecha(Objects.requireNonNull(etFecha.getText()).toString());
                req.hora           = Objects.requireNonNull(etHora.getText()).toString();
                req.notas          = Objects.requireNonNull(etNotas.getText()).toString().trim();
                enviarSalida(req);
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void enviarSalida(ApiService.RegistrarSalidaRequest req) {
        setFormEnabled(false);
        progressGuardar.setVisibility(View.VISIBLE);

        apiService.registrarSalida(req, idNegocio, idUsuario)
                .enqueue(new Callback<ApiResponse<ApiService.MovimientoResult>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<ApiService.MovimientoResult>> call,
                                           @NonNull Response<ApiResponse<ApiService.MovimientoResult>> response) {
                        setFormEnabled(true);
                        progressGuardar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null && response.body().success) {
                            ApiService.MovimientoResult r = response.body().data;
                            Toast.makeText(RegisterSaleActivity.this,
                                    "✅ Venta registrada: " + (r != null ? r.folio : ""),
                                    Toast.LENGTH_LONG).show();
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            String msg = response.body() != null ? response.body().message : "Error";
                            Toast.makeText(RegisterSaleActivity.this, msg, Toast.LENGTH_LONG).show();
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<ApiService.MovimientoResult>> call,
                                          @NonNull Throwable t) {
                        setFormEnabled(true);
                        progressGuardar.setVisibility(View.GONE);
                        Toast.makeText(RegisterSaleActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setFormEnabled(boolean e) { btnRegistrar.setEnabled(e); btnCancelar.setEnabled(e); }

    private String convertirFecha(String d) {
        try { String[] p = d.split("/"); return p[2]+"-"+p[1]+"-"+p[0]; }
        catch (Exception e) { return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new java.util.Date()); }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
