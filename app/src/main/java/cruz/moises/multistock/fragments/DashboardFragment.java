package cruz.moises.multistock.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.cardview.widget.CardView;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import cruz.moises.multistock.MainActivity;
import cruz.moises.multistock.R;
import cruz.moises.multistock.HistorialMovimientosActivity;
import cruz.moises.multistock.adapters.AlertasAdapter;
import cruz.moises.multistock.adapters.MovimientosAdapter;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.AlertaStock;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.DashboardSummary;
import cruz.moises.multistock.models.MovimientoReciente;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardFragment extends Fragment {

    private TextView    tvSaludo, tvSubtitulo;
    private TextView    tvTotalProductos, tvStockBajo;
    private TextView    tvIconoTercerCard, tvTituloTercerCard;
    private TextView    tvValorTercerCard, tvAccionTercerCard;
    private CardView    cardProductos, cardStockBajo, cardVentas;
    private CardView    btnNuevaEntrada, btnNuevaSalida, btnNuevoProducto;
    private TextView    tvVerTodasAlertas, tvVerHistorial;
    private ProgressBar progressAlertas, progressMovimientos;
    private RecyclerView rvAlertas, rvMovimientos;
    private TextView    tvSinAlertas, tvSinMovimientos;

    private SessionManager     sessionManager;
    private ApiService         apiService;
    private boolean            isOwner;
    private int                idNegocio, idUsuario;
    private AlertasAdapter     alertasAdapter;
    private MovimientosAdapter movimientosAdapter;
    private final List<AlertaStock>        listaAlertas     = new ArrayList<>();
    private final List<MovimientoReciente> listaMovimientos = new ArrayList<>();
    private final NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        apiService     = ApiClient.getApiService();
        isOwner        = sessionManager.isOwner();
        idNegocio      = sessionManager.getBusinessId();
        idUsuario      = sessionManager.getUserId();

        bindViews(view);
        setupGreeting();
        setupThirdCard();
        setupRecyclerViews();
        setupClickListeners();

        loadSummary();
        loadAlertas();
        loadMovimientos();
    }

    private void bindViews(View v) {
        tvSaludo             = v.findViewById(R.id.tvSaludo);
        tvSubtitulo          = v.findViewById(R.id.tvSubtitulo);
        tvTotalProductos     = v.findViewById(R.id.tvTotalProductos);
        tvStockBajo          = v.findViewById(R.id.tvStockBajo);
        tvIconoTercerCard    = v.findViewById(R.id.tvIconoTercerCard);
        tvTituloTercerCard   = v.findViewById(R.id.tvTituloTercerCard);
        tvValorTercerCard    = v.findViewById(R.id.tvValorTercerCard);
        tvAccionTercerCard   = v.findViewById(R.id.tvAccionTercerCard);
        cardProductos        = v.findViewById(R.id.cardProductos);
        cardStockBajo        = v.findViewById(R.id.cardStockBajo);
        cardVentas           = v.findViewById(R.id.cardVentas);
        btnNuevaEntrada      = v.findViewById(R.id.btnNuevaEntrada);
        btnNuevaSalida       = v.findViewById(R.id.btnNuevaSalida);
        btnNuevoProducto     = v.findViewById(R.id.btnNuevoProducto);
        tvVerTodasAlertas    = v.findViewById(R.id.tvVerTodasAlertas);
        tvVerHistorial       = v.findViewById(R.id.tvVerHistorial);
        progressAlertas      = v.findViewById(R.id.progressAlertas);
        progressMovimientos  = v.findViewById(R.id.progressMovimientos);
        rvAlertas            = v.findViewById(R.id.rvAlertas);
        rvMovimientos        = v.findViewById(R.id.rvMovimientos);
        tvSinAlertas         = v.findViewById(R.id.tvSinAlertas);
        tvSinMovimientos     = v.findViewById(R.id.tvSinMovimientos);
    }

    private void setupGreeting() {
        String nombre = sessionManager.getUserName();
        String primerNombre = nombre.contains(" ") ? nombre.substring(0, nombre.indexOf(" ")) : nombre;
        tvSaludo.setText("Hola, " + primerNombre + " 👋");
        tvSubtitulo.setText(isOwner ? "Panel de Administrador" : "Dashboard");
    }

    private void setupThirdCard() {
        if (isOwner) {
            tvIconoTercerCard.setText("📈");
            tvTituloTercerCard.setText("VENTAS HOY");
            tvAccionTercerCard.setText("DETALLE");
        } else {
            tvIconoTercerCard.setText("📋");
            tvTituloTercerCard.setText("MIS MOV. HOY");
            tvAccionTercerCard.setText("VER MÁS");
        }
        if (!isOwner) btnNuevoProducto.setVisibility(View.GONE);
    }

    private void setupRecyclerViews() {
        alertasAdapter = new AlertasAdapter(requireContext(), listaAlertas);
        alertasAdapter.setOnAlertaClickListener(new AlertasAdapter.OnAlertaClickListener() {
            @Override
            public void onRegistrarEntrada(AlertaStock alerta) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).abrirRegistrarEntrada(
                            alerta.idProducto, alerta.nombreProducto, alerta.sku,
                            alerta.cantidadActual, alerta.cantidadMinima);
                }
            }
            @Override
            public void onVerDetalles(AlertaStock alerta) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).loadFragment(new InventarioFragment());
                }
            }
        });
        rvAlertas.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvAlertas.setAdapter(alertasAdapter);
        rvAlertas.setNestedScrollingEnabled(false);

        movimientosAdapter = new MovimientosAdapter(requireContext(), listaMovimientos, isOwner);
        // ✅ Al tocar un movimiento de la lista del dashboard → abrir historial completo
        movimientosAdapter.setOnMovimientoClickListener(movimiento -> abrirHistorial());
        rvMovimientos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvMovimientos.setAdapter(movimientosAdapter);
        rvMovimientos.setNestedScrollingEnabled(false);
    }

    private void setupClickListeners() {
        cardProductos.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity)
                ((MainActivity) getActivity()).loadFragment(new InventarioFragment());
        });

        cardStockBajo.setOnClickListener(v -> rvAlertas.scrollToPosition(0));

        cardVentas.setOnClickListener(v -> {
            if (isOwner && getActivity() instanceof MainActivity) {
                // Dueño: va a reportes
                ((MainActivity) getActivity()).loadFragment(new ReportesFragment());
            } else {
                // ✅ Empleado: "VER MÁS" → historial filtrado solo sus movimientos
                abrirHistorial();
            }
        });

        btnNuevaEntrada.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity)
                ((MainActivity) getActivity()).abrirNuevaEntrada();
        });

        btnNuevaSalida.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity)
                ((MainActivity) getActivity()).abrirNuevaSalida();
        });

        btnNuevoProducto.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity)
                ((MainActivity) getActivity()).abrirNuevoProducto();
        });

        tvVerTodasAlertas.setOnClickListener(v -> rvAlertas.scrollToPosition(0));

        // ✅ "VER TODO" en movimientos recientes → abre historial completo
        tvVerHistorial.setOnClickListener(v -> abrirHistorial());
    }

    /**
     * Abre el historial de movimientos.
     * - Dueño: ve todos los movimientos del negocio.
     * - Empleado: ve solo sus propios movimientos (se filtra por idUsuario en la Activity).
     */
    private void abrirHistorial() {
        Intent intent = new Intent(requireContext(), HistorialMovimientosActivity.class);
        // ✅ Pasar isOwner para que la Activity sepa si mostrar todos o solo los del empleado
        intent.putExtra("isOwner", isOwner);
        startActivity(intent);
    }

    // ── API calls (sin cambios) ────────────────────────────────────────────
    private void loadSummary() {
        apiService.getDashboardSummary(idNegocio, isOwner)
                .enqueue(new Callback<ApiResponse<DashboardSummary>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<DashboardSummary>> call,
                                           @NonNull Response<ApiResponse<DashboardSummary>> response) {
                        if (!isAdded()) return;
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null)
                            updateSummaryUI(response.body().data);
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<DashboardSummary>> call, @NonNull Throwable t) {}
                });
    }

    private void updateSummaryUI(DashboardSummary s) {
        tvTotalProductos.setText(String.valueOf(s.totalProductos));
        tvStockBajo.setText(String.valueOf(s.productosStockBajo));
        if (s.productosStockBajo > 0)
            tvStockBajo.setTextColor(requireContext().getColor(R.color.warning));
        if (isOwner)
            tvValorTercerCard.setText(fmt.format(s.ventasHoy));
        else
            loadMisMovimientosHoy();
    }

    private void loadMisMovimientosHoy() {
        apiService.getMisMovimientosHoy(idNegocio, idUsuario)
                .enqueue(new Callback<ApiResponse<ApiService.MisMovimientosHoyResponse>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiResponse<ApiService.MisMovimientosHoyResponse>> call,
                            @NonNull Response<ApiResponse<ApiService.MisMovimientosHoyResponse>> response) {
                        if (!isAdded()) return;
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null)
                            tvValorTercerCard.setText("Hoy: " + response.body().data.count);
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<ApiService.MisMovimientosHoyResponse>> call, @NonNull Throwable t) {}
                });
    }

    private void loadAlertas() {
        progressAlertas.setVisibility(View.VISIBLE);
        rvAlertas.setVisibility(View.GONE);
        tvSinAlertas.setVisibility(View.GONE);

        apiService.getAlertasStock(idNegocio, 5)
                .enqueue(new Callback<ApiResponse<List<AlertaStock>>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<List<AlertaStock>>> call,
                                           @NonNull Response<ApiResponse<List<AlertaStock>>> response) {
                        if (!isAdded()) return;
                        progressAlertas.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null
                                && !response.body().data.isEmpty()) {
                            listaAlertas.clear();
                            listaAlertas.addAll(response.body().data);
                            alertasAdapter.notifyDataSetChanged();
                            rvAlertas.setVisibility(View.VISIBLE);
                        } else {
                            tvSinAlertas.setVisibility(View.VISIBLE);
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<List<AlertaStock>>> call, @NonNull Throwable t) {
                        if (!isAdded()) return;
                        progressAlertas.setVisibility(View.GONE);
                        tvSinAlertas.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void loadMovimientos() {
        progressMovimientos.setVisibility(View.VISIBLE);
        rvMovimientos.setVisibility(View.GONE);
        tvSinMovimientos.setVisibility(View.GONE);

        apiService.getMovimientosRecientes(idNegocio, idUsuario, isOwner, 5)
                .enqueue(new Callback<ApiResponse<List<MovimientoReciente>>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<List<MovimientoReciente>>> call,
                                           @NonNull Response<ApiResponse<List<MovimientoReciente>>> response) {
                        if (!isAdded()) return;
                        progressMovimientos.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null
                                && !response.body().data.isEmpty()) {
                            listaMovimientos.clear();
                            listaMovimientos.addAll(response.body().data);
                            movimientosAdapter.notifyDataSetChanged();
                            rvMovimientos.setVisibility(View.VISIBLE);
                        } else {
                            tvSinMovimientos.setVisibility(View.VISIBLE);
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<List<MovimientoReciente>>> call, @NonNull Throwable t) {
                        if (!isAdded()) return;
                        progressMovimientos.setVisibility(View.GONE);
                        tvSinMovimientos.setVisibility(View.VISIBLE);
                    }
                });
    }
}
