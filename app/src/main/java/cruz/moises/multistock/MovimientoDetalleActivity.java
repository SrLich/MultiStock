package cruz.moises.multistock;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.text.NumberFormat;
import java.util.Locale;
import cruz.moises.multistock.R;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovimientoDetalleActivity extends AppCompatActivity {

    // ── Views ──────────────────────────────────────────────────────────────
    private TextView tvToolbarTitulo, tvVolver;
    private TextView tvFolio, tvTipo, tvEstadoBadge;
    // Producto
    private TextView tvNombreProducto, tvSkuProducto, tvCantidadDetalle;
    // Financiero (solo dueño)
    private LinearLayout layoutFinanciero;
    private TextView tvPrecioVenta, tvPrecioCompra, tvGananciaPorUnidad,
                     tvTotalVenta, tvGananciaTotal;
    // Inventario
    private TextView tvStockAntes, tvMovimiento, tvStockDespues,
                     tvStockMinimo, tvEstadoStock;
    // Info movimiento
    private TextView tvFechaDetalle, tvHoraDetalle, tvRegistradoPor,
                     tvNotasDetalle, tvProveedorDetalle;
    private LinearLayout layoutProveedor;
    // Botones
    private Button btnAnular;
    private ProgressBar progressDetalle;

    // ── Data ───────────────────────────────────────────────────────────────
    private SessionManager sessionManager;
    private ApiService      apiService;
    private boolean         isOwner;
    private int             idNegocio;

    // Datos recibidos por Intent
    private int    idMovimiento;
    private String folio, tipo, nombreProducto, sku, fecha, hora,
                   registradoPor, notas, estado, proveedor;
    private int    cantidad, stockAntes, stockDespues, stockMinimo;
    private double precioUnitario, precioCompra, total;

    private final NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movimiento_detalle);

        sessionManager = new SessionManager(this);
        apiService     = ApiClient.getApiService();
        isOwner = getIntent().getBooleanExtra("isOwner", sessionManager.isOwner());
        idNegocio      = sessionManager.getBusinessId();

        leerIntent();
        bindViews();
        llenarDatos();
        configurarBotones();
    }

    private void leerIntent() {
        idMovimiento   = getIntent().getIntExtra("idMovimiento", 0);
        folio          = getIntent().getStringExtra("folio");
        tipo           = getIntent().getStringExtra("tipo");
        nombreProducto = getIntent().getStringExtra("nombreProducto");
        sku            = getIntent().getStringExtra("sku");
        cantidad       = getIntent().getIntExtra("cantidad", 0);
        precioUnitario = getIntent().getDoubleExtra("precioUnitario", 0);
        precioCompra   = getIntent().getDoubleExtra("precioCompra", 0);
        total          = getIntent().getDoubleExtra("total", 0);
        stockAntes     = getIntent().getIntExtra("stockAntes", 0);
        stockDespues   = getIntent().getIntExtra("stockDespues", 0);
        stockMinimo    = getIntent().getIntExtra("stockMinimo", 0);
        fecha          = getIntent().getStringExtra("fecha");
        hora           = getIntent().getStringExtra("hora");
        registradoPor  = getIntent().getStringExtra("registradoPor");
        notas          = getIntent().getStringExtra("notas");
        estado         = getIntent().getStringExtra("estado");
        proveedor      = getIntent().getStringExtra("proveedor");
    }

    private void bindViews() {
        tvToolbarTitulo   = findViewById(R.id.tvTituloDetalle);
        tvVolver          = findViewById(R.id.tvVolverDetalle);
        tvFolio           = findViewById(R.id.tvFolioDetalle);
        tvTipo            = findViewById(R.id.tvTipoDetalle);
        tvEstadoBadge     = findViewById(R.id.tvEstadoBadgeDetalle);
        tvNombreProducto  = findViewById(R.id.tvNombreProductoDetalle);
        tvSkuProducto     = findViewById(R.id.tvSkuDetalle);
        tvCantidadDetalle = findViewById(R.id.tvCantidadDetalle);
        layoutFinanciero  = findViewById(R.id.layoutFinancieroDetalle);
        tvPrecioVenta     = findViewById(R.id.tvPrecioVentaDetalle);
        tvPrecioCompra    = findViewById(R.id.tvPrecioCompraDetalle);
        tvGananciaPorUnidad = findViewById(R.id.tvGananciaPorUnidad);
        tvTotalVenta      = findViewById(R.id.tvTotalVentaDetalle);
        tvGananciaTotal   = findViewById(R.id.tvGananciaTotalDetalle);
        tvStockAntes      = findViewById(R.id.tvStockAntesDetalle);
        tvMovimiento      = findViewById(R.id.tvMovimientoDetalle);
        tvStockDespues    = findViewById(R.id.tvStockDespuesDetalle);
        tvStockMinimo     = findViewById(R.id.tvStockMinimoDetalle);
        tvEstadoStock     = findViewById(R.id.tvEstadoStockDetalle);
        tvFechaDetalle    = findViewById(R.id.tvFechaMovDetalle);
        tvHoraDetalle     = findViewById(R.id.tvHoraMovDetalle);
        tvRegistradoPor   = findViewById(R.id.tvRegistradoPorDetalle);
        tvNotasDetalle    = findViewById(R.id.tvNotasDetalle);
        layoutProveedor   = findViewById(R.id.layoutProveedorDetalle);
        tvProveedorDetalle = findViewById(R.id.tvProveedorDetalle);
        btnAnular         = findViewById(R.id.btnAnularMovimiento);
        progressDetalle   = findViewById(R.id.progressDetalle);
    }

    private void llenarDatos() {
        boolean esEntrada = "entrada".equals(tipo);

        // Toolbar
        tvToolbarTitulo.setText(esEntrada ? "📥 DETALLE DE ENTRADA" : "📤 DETALLE DE SALIDA");

        // Cabecera
        tvFolio.setText(folio);
        tvTipo.setText(esEntrada ? "Compra (Entrada)" : "Venta (Salida)");

        if ("anulado".equals(estado)) {
            tvEstadoBadge.setVisibility(View.VISIBLE);
            tvEstadoBadge.setText("❌ ANULADO");
            tvEstadoBadge.setTextColor(getColor(R.color.error));
        } else {
            tvEstadoBadge.setVisibility(View.VISIBLE);
            tvEstadoBadge.setText("✅ Completado");
            tvEstadoBadge.setTextColor(getColor(R.color.success));
        }

        // Producto
        tvNombreProducto.setText(nombreProducto);
        tvSkuProducto.setText("SKU: " + (sku != null ? sku : "—"));
        String labelCantidad = esEntrada ? "Cantidad comprada: " : "Cantidad vendida: ";
        tvCantidadDetalle.setText(labelCantidad + cantidad + " unidad" + (cantidad == 1 ? "" : "es"));

        // Financiero — solo dueño
        if (isOwner) {
            layoutFinanciero.setVisibility(View.VISIBLE);
            double gananciaUnit = precioUnitario - precioCompra;
            double gananciaTotal = gananciaUnit * cantidad;
            double pctGanancia  = precioUnitario > 0
                    ? (gananciaUnit / precioUnitario) * 100 : 0;

            if (esEntrada) {
                tvPrecioVenta.setText("Precio unitario de compra:  " + fmt.format(precioUnitario));
                tvPrecioCompra.setVisibility(View.GONE);
                tvGananciaPorUnidad.setVisibility(View.GONE);
                tvTotalVenta.setText("Total de compra:  " + fmt.format(total));
                tvGananciaTotal.setVisibility(View.GONE);
            } else {
                tvPrecioVenta.setText("Precio unitario de venta:  " + fmt.format(precioUnitario));
                tvPrecioCompra.setText("Precio de compra:  " + fmt.format(precioCompra));
                tvGananciaPorUnidad.setText("Ganancia por unidad:  " + fmt.format(gananciaUnit));
                tvTotalVenta.setText("Total de venta:  " + fmt.format(total));
                tvGananciaTotal.setText(String.format(Locale.getDefault(),
                        "Ganancia total:  %s  (%.2f%%)", fmt.format(gananciaTotal), pctGanancia));
            }
        } else {
            layoutFinanciero.setVisibility(View.GONE);
        }

        // Inventario
        tvStockAntes.setText("Stock antes:  " + stockAntes + " unidades");
        tvMovimiento.setText("Movimiento:  " + (esEntrada ? "+" : "-") + cantidad + " unidad" + (cantidad == 1 ? "" : "es"));
        tvStockDespues.setText("Stock después:  " + stockDespues + " unidades");
        tvStockMinimo.setText("Stock mínimo:  " + stockMinimo + " unidades");
        if (stockDespues <= 0) {
            tvEstadoStock.setText("🚨 Sin stock");
            tvEstadoStock.setTextColor(getColor(R.color.error));
        } else if (stockDespues < stockMinimo) {
            tvEstadoStock.setText("⚠️ Stock bajo");
            tvEstadoStock.setTextColor(getColor(R.color.warning));
        } else {
            tvEstadoStock.setText("✅ Stock suficiente");
            tvEstadoStock.setTextColor(getColor(R.color.success));
        }

        // Info movimiento
        tvFechaDetalle.setText("Fecha:  " + (fecha != null ? fecha : "—"));
        tvHoraDetalle.setText("Hora:  " + (hora != null ? hora.substring(0, Math.min(5, hora.length())) : "—"));
        tvRegistradoPor.setText("Registrado por:  " + (registradoPor != null ? registradoPor : "—"));

        if (notas != null && !notas.trim().isEmpty()) {
            tvNotasDetalle.setVisibility(View.VISIBLE);
            tvNotasDetalle.setText("Notas:  " + notas);
        } else {
            tvNotasDetalle.setVisibility(View.GONE);
        }

        if (esEntrada && proveedor != null && !proveedor.isEmpty()) {
            layoutProveedor.setVisibility(View.VISIBLE);
            tvProveedorDetalle.setText("Proveedor:  " + proveedor);
        } else {
            layoutProveedor.setVisibility(View.GONE);
        }
    }

    private void configurarBotones() {
        tvVolver.setOnClickListener(v -> onBackPressed());

        // Anular solo para dueño y si no está ya anulado
        if (isOwner && !"anulado".equals(estado)) {
            btnAnular.setVisibility(View.VISIBLE);
            btnAnular.setOnClickListener(v -> mostrarDialogAnular());
        } else {
            btnAnular.setVisibility(View.GONE);
        }
    }

    private void mostrarDialogAnular() {
        boolean esEntrada = "entrada".equals(tipo);
        String titulo = esEntrada ? "ANULAR ENTRADA" : "ANULAR VENTA";

        // Inflar vista personalizada del dialog
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_anular_movimiento, null);
        TextView tvDialogFolio    = dialogView.findViewById(R.id.tvDialogAnularFolio);
        TextView tvDialogProducto = dialogView.findViewById(R.id.tvDialogAnularProducto);
        TextView tvDialogCantidad = dialogView.findViewById(R.id.tvDialogAnularCantidad);
        TextView tvDialogTotal    = dialogView.findViewById(R.id.tvDialogAnularTotal);
        EditText etMotivo         = dialogView.findViewById(R.id.etMotivoAnulacion);

        tvDialogFolio.setText("Folio: " + folio);
        tvDialogProducto.setText("Producto: " + nombreProducto);
        tvDialogCantidad.setText("Cantidad: " + cantidad + " unidad" + (cantidad == 1 ? "" : "es"));
        if (isOwner) tvDialogTotal.setText("Total: " + fmt.format(total));
        else tvDialogTotal.setVisibility(View.GONE);

        new AlertDialog.Builder(this)
                .setTitle("⚠️ " + titulo)
                .setView(dialogView)
                .setPositiveButton("SÍ, ANULAR", (dialog, which) -> {
                    String motivo = etMotivo.getText().toString().trim();
                    if (motivo.isEmpty()) {
                        Toast.makeText(this, "El motivo de anulación es requerido",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ejecutarAnulacion(motivo);
                })
                .setNegativeButton("CANCELAR", null)
                .show();
    }

    private void ejecutarAnulacion(String motivo) {
        progressDetalle.setVisibility(View.VISIBLE);
        btnAnular.setEnabled(false);

        ApiService.AnularMovimientoRequest req = new ApiService.AnularMovimientoRequest(motivo);

        apiService.anularMovimiento(idMovimiento, idNegocio, req)
                .enqueue(new Callback<ApiResponse<Object>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                           @NonNull Response<ApiResponse<Object>> response) {
                        progressDetalle.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {
                            Toast.makeText(MovimientoDetalleActivity.this,
                                    "Movimiento anulado correctamente", Toast.LENGTH_SHORT).show();
                            estado = "anulado";
                            tvEstadoBadge.setText("❌ ANULADO");
                            tvEstadoBadge.setTextColor(getColor(R.color.error));
                            btnAnular.setVisibility(View.GONE);
                            // Indicar a la lista que recargue
                            setResult(RESULT_OK);
                        } else {
                            btnAnular.setEnabled(true);
                            String msg = response.body() != null
                                    ? response.body().message : "Error al anular";
                            Toast.makeText(MovimientoDetalleActivity.this,
                                    msg, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Object>> call,
                                          @NonNull Throwable t) {
                        progressDetalle.setVisibility(View.GONE);
                        btnAnular.setEnabled(true);
                        Toast.makeText(MovimientoDetalleActivity.this,
                                "Error de conexión", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
