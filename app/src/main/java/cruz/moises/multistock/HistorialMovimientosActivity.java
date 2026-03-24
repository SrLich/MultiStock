package cruz.moises.multistock;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cruz.moises.multistock.MovimientoDetalleActivity;
import cruz.moises.multistock.R;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.MovimientoHistorial;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistorialMovimientosActivity extends AppCompatActivity {

    private Spinner      spinnerTipo, spinnerFecha;
    private TextView     tvConteo, tvVolver;
    private ProgressBar  progressHistorial;
    private RecyclerView rvHistorial;
    private TextView     tvSinMovimientos;

    private SessionManager sessionManager;
    private ApiService      apiService;
    private int             idNegocio, idUsuario;
    private boolean         isOwner;
    private String          tipoFiltro  = "todos";
    private String          fechaFiltro = "todo";

    private List<MovimientoHistorial> listaMovimientos = new ArrayList<>();
    private HistorialAdapter          adapter;

    private static final String[] TIPO_LABELS  = {"Todos", "Entradas", "Salidas"};
    private static final String[] TIPO_API     = {"todos", "entrada",  "salida"};
    private static final String[] FECHA_LABELS = {"Hoy", "Última semana", "Este mes", "Mes anterior", "Trimestre", "Todo"};
    private static final String[] FECHA_API    = {"hoy", "semana",        "mes",      "mes_anterior", "trimestre", "todo"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_movimientos);

        sessionManager = new SessionManager(this);
        apiService     = ApiClient.getApiService();
        idNegocio      = sessionManager.getBusinessId();
        idUsuario      = sessionManager.getUserId();
        // ✅ Leer isOwner del Intent, con fallback al SessionManager
        isOwner = getIntent().getBooleanExtra("isOwner", sessionManager.isOwner());

        bindViews();
        setupSpinners();
        setupRecyclerView();
        setupClickListeners();
        cargarHistorial();
    }

    private void bindViews() {
        spinnerTipo       = findViewById(R.id.spinnerTipoHistorial);
        spinnerFecha      = findViewById(R.id.spinnerFechaHistorial);
        tvConteo          = findViewById(R.id.tvConteoMovimientos);
        tvVolver          = findViewById(R.id.tvVolverHistorial);
        progressHistorial = findViewById(R.id.progressHistorial);
        rvHistorial       = findViewById(R.id.rvHistorial);
        tvSinMovimientos  = findViewById(R.id.tvSinMovimientosHistorial);
    }

    private void setupSpinners() {
        ArrayAdapter<String> adTipo = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, TIPO_LABELS);
        adTipo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTipo.setAdapter(adTipo);
        spinnerTipo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                tipoFiltro = TIPO_API[pos]; cargarHistorial();
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        ArrayAdapter<String> adFecha = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, FECHA_LABELS);
        adFecha.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFecha.setAdapter(adFecha);
        // ✅ Posición 5 = "Todo" → muestra todos los movimientos al entrar por primera vez
        spinnerFecha.setSelection(5);
        spinnerFecha.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                fechaFiltro = FECHA_API[pos]; cargarHistorial();
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    private void setupRecyclerView() {
        adapter = new HistorialAdapter(listaMovimientos, isOwner, movimiento -> {
            Intent intent = new Intent(this, MovimientoDetalleActivity.class);
            intent.putExtra("idMovimiento",   movimiento.idMovimiento);
            intent.putExtra("folio",          movimiento.folio);
            intent.putExtra("tipo",           movimiento.tipoMovimiento);
            intent.putExtra("nombreProducto", movimiento.nombreProducto);
            intent.putExtra("sku",            movimiento.sku);
            intent.putExtra("cantidad",       movimiento.cantidad);
            intent.putExtra("precioUnitario", movimiento.precioUnitario);
            intent.putExtra("precioCompra",   movimiento.precioCompra);
            intent.putExtra("total",          movimiento.total);
            intent.putExtra("stockAntes",     movimiento.stockAntes);
            intent.putExtra("stockDespues",   movimiento.stockDespues);
            intent.putExtra("stockMinimo",    movimiento.stockMinimo);
            intent.putExtra("fecha",          movimiento.fecha);
            intent.putExtra("hora",           movimiento.hora);
            intent.putExtra("registradoPor",  movimiento.registradoPor);
            intent.putExtra("notas",          movimiento.notas);
            intent.putExtra("estado",         movimiento.estado);
            intent.putExtra("proveedor",      movimiento.proveedor);
            // ✅ Pasar isOwner al detalle para que sepa si mostrar el botón Anular
            intent.putExtra("isOwner",        isOwner);
            startActivityForResult(intent, 100);
        });
        rvHistorial.setLayoutManager(new LinearLayoutManager(this));
        rvHistorial.setAdapter(adapter);
    }

    private void setupClickListeners() {
        tvVolver.setOnClickListener(v -> onBackPressed());
    }

    private void cargarHistorial() {
        progressHistorial.setVisibility(View.VISIBLE);
        rvHistorial.setVisibility(View.GONE);
        tvSinMovimientos.setVisibility(View.GONE);
        tvConteo.setText("Cargando...");

        // ✅ CORRECCIÓN PRINCIPAL:
        // Dueño → usuarioParaApi = 0 → la API omite el WHERE id_usuario y ve TODOS
        // Empleado → usuarioParaApi = su idUsuario real → solo ve los suyos
        int usuarioParaApi = isOwner ? 0 : idUsuario;

        apiService.getHistorialMovimientos(idNegocio, usuarioParaApi, tipoFiltro, fechaFiltro, 100)
                .enqueue(new Callback<ApiResponse<List<MovimientoHistorial>>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<List<MovimientoHistorial>>> call,
                                           @NonNull Response<ApiResponse<List<MovimientoHistorial>>> response) {
                        progressHistorial.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null
                                && !response.body().data.isEmpty()) {
                            listaMovimientos.clear();
                            listaMovimientos.addAll(response.body().data);
                            adapter.notifyDataSetChanged();
                            rvHistorial.setVisibility(View.VISIBLE);
                            int total = listaMovimientos.size();
                            tvConteo.setText(total + " movimiento" + (total == 1 ? "" : "s") + " encontrado" + (total == 1 ? "" : "s"));
                        } else {
                            tvSinMovimientos.setVisibility(View.VISIBLE);
                            tvConteo.setText("0 movimientos encontrados");
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<List<MovimientoHistorial>>> call, @NonNull Throwable t) {
                        progressHistorial.setVisibility(View.GONE);
                        tvSinMovimientos.setVisibility(View.VISIBLE);
                        tvConteo.setText("Error al cargar");
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) cargarHistorial();
    }

    // ══════════════════════════════════════════════════════════════════════
    // Adapter
    // ══════════════════════════════════════════════════════════════════════
    public static class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.VH> {

        public interface OnDetalleClick { void onClick(MovimientoHistorial m); }

        private final List<MovimientoHistorial> lista;
        private final boolean                   isOwner;
        private final OnDetalleClick            listener;
        private final NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

        public HistorialAdapter(List<MovimientoHistorial> lista, boolean isOwner, OnDetalleClick l) {
            this.lista    = lista;
            this.isOwner  = isOwner;
            this.listener = l;
        }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
            View v = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_movimiento_historial, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            MovimientoHistorial m = lista.get(pos);
            boolean esEntrada = "entrada".equals(m.tipoMovimiento);

            h.tvIconoTipo.setText(esEntrada ? "📥" : "📤");
            h.tvFolio.setText(m.folio != null ? m.folio : "—");
            h.tvProducto.setText(m.nombreProducto != null ? m.nombreProducto : "—");
            h.tvCantidad.setText((esEntrada ? "+" : "-") + m.cantidad + " uds");
            h.tvStock.setText("Stock: " + m.stockAntes + " → " + m.stockDespues);
            h.tvHora.setText(m.hora != null && m.hora.length() >= 5 ? m.hora.substring(0, 5) : "");
            h.tvFecha.setText(m.fecha != null ? m.fecha : "");
            // ✅ Mostrar quién registró el movimiento (dueño ve a todos sus empleados)
            h.tvRegistradoPor.setText("Por: " + (m.registradoPor != null ? m.registradoPor : "—"));

            if (isOwner) {
                h.tvTotal.setVisibility(View.VISIBLE);
                h.tvTotal.setText(fmt.format(m.total));
                h.tvTotal.setTextColor(h.itemView.getContext().getColor(
                        esEntrada ? R.color.error : R.color.success));
            } else {
                h.tvTotal.setVisibility(View.GONE);
            }

            h.tvEstado.setVisibility("anulado".equals(m.estado) ? View.VISIBLE : View.GONE);
            if ("anulado".equals(m.estado)) h.tvEstado.setText("ANULADO");

            h.btnVerDetalle.setOnClickListener(v -> listener.onClick(m));
        }

        @Override public int getItemCount() { return lista.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvIconoTipo, tvFolio, tvProducto, tvCantidad, tvStock,
                     tvHora, tvFecha, tvRegistradoPor, tvTotal, tvEstado;
            android.widget.Button btnVerDetalle;

            VH(View v) {
                super(v);
                tvIconoTipo     = v.findViewById(R.id.tvIconoTipoHistorial);
                tvFolio         = v.findViewById(R.id.tvFolioHistorial);
                tvProducto      = v.findViewById(R.id.tvProductoHistorial);
                tvCantidad      = v.findViewById(R.id.tvCantidadHistorial);
                tvStock         = v.findViewById(R.id.tvStockHistorial);
                tvHora          = v.findViewById(R.id.tvHoraHistorial);
                tvFecha         = v.findViewById(R.id.tvFechaHistorial);
                tvRegistradoPor = v.findViewById(R.id.tvRegistradoPorHistorial);
                tvTotal         = v.findViewById(R.id.tvTotalHistorial);
                tvEstado        = v.findViewById(R.id.tvEstadoHistorial);
                btnVerDetalle   = v.findViewById(R.id.btnVerDetalleHistorial);
            }
        }
    }
}
