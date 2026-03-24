package cruz.moises.multistock;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.EmpleadoItem;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmpleadosActivity extends AppCompatActivity {

    private RecyclerView  rvEmpleados;
    private ProgressBar   progressBar;
    private LinearLayout  layoutVacio;
    private TextView      tvContador, tvCodigoNegocio;

    private SessionManager sessionManager;
    private ApiService     apiService;
    private int            idNegocio;

    private final List<EmpleadoItem> lista = new ArrayList<>();
    private EmpleadoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_empleados);

        sessionManager = new SessionManager(this);
        apiService     = ApiClient.getApiService();
        idNegocio      = sessionManager.getBusinessId();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("👥 Gestionar Empleados");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvEmpleados     = findViewById(R.id.rvEmpleados);
        progressBar     = findViewById(R.id.progressBar);
        layoutVacio     = findViewById(R.id.layoutVacio);
        tvContador      = findViewById(R.id.tvContador);
        tvCodigoNegocio = findViewById(R.id.tvCodigoNegocio);

        String codigo = sessionManager.getBusinessCode();
        tvCodigoNegocio.setText(codigo != null ? codigo : "---");
        findViewById(R.id.btnCopiarCodigo).setOnClickListener(v -> {
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cb.setPrimaryClip(ClipData.newPlainText("Código", codigo));
            Toast.makeText(this, "✅ Código copiado", Toast.LENGTH_SHORT).show();
        });

        adapter = new EmpleadoAdapter();
        rvEmpleados.setLayoutManager(new LinearLayoutManager(this));
        rvEmpleados.setAdapter(adapter);

        cargarEmpleados();
    }

    private void cargarEmpleados() {
        progressBar.setVisibility(View.VISIBLE);
        rvEmpleados.setVisibility(View.GONE);
        layoutVacio.setVisibility(View.GONE);

        apiService.getEmpleados(idNegocio)
            .enqueue(new Callback<ApiResponse<List<EmpleadoItem>>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<List<EmpleadoItem>>> call,
                                       @NonNull Response<ApiResponse<List<EmpleadoItem>>> response) {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null
                            && response.body().success && response.body().data != null) {
                        lista.clear();
                        lista.addAll(response.body().data);
                        adapter.notifyDataSetChanged();
                        int count = lista.size();
                        tvContador.setText(count + " empleado" + (count != 1 ? "s" : "") +
                                " activo" + (count != 1 ? "s" : ""));
                        if (lista.isEmpty()) layoutVacio.setVisibility(View.VISIBLE);
                        else rvEmpleados.setVisibility(View.VISIBLE);
                    } else {
                        layoutVacio.setVisibility(View.VISIBLE);
                        tvContador.setText("0 empleados");
                    }
                }
                @Override
                public void onFailure(@NonNull Call<ApiResponse<List<EmpleadoItem>>> call,
                                      @NonNull Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(EmpleadosActivity.this,
                        "Error al cargar empleados", Toast.LENGTH_SHORT).show();
                }
            });
    }

    // ── Ver detalles del empleado en dialog ─────────────────────────────────
    private void verDetalles(EmpleadoItem emp) {
        String msg =
            "👤 " + emp.nombre + "\n" +
            "Rol: " + (emp.rol != null ? emp.rol : "Empleado") + "\n\n" +
            "━━━━━━━━━━━━━━━━━━━━━━\n" +
            "📋 INFORMACIÓN PERSONAL\n\n" +
            "Email: " + (emp.correo != null ? emp.correo : "—") + "\n" +
            "Teléfono: " + (emp.telefono != null && !emp.telefono.isEmpty() ? emp.telefono : "—") + "\n" +
            "Miembro desde: " + formatarFecha(emp.fechaRegistro) + "\n\n" +
            "━━━━━━━━━━━━━━━━━━━━━━\n" +
            "📊 ESTADÍSTICAS\n\n" +
            "Movimientos registrados: " + emp.totalMovimientos;

        new AlertDialog.Builder(this)
            .setTitle("Detalles del Empleado")
            .setMessage(msg)
            .setPositiveButton("Cerrar", null)
            .setNegativeButton("🗑️ Eliminar", (d, w) -> confirmarEliminar(emp))
            .show();
    }

    // ── Confirmar eliminación ───────────────────────────────────────────────
    private void confirmarEliminar(EmpleadoItem emp) {
        new AlertDialog.Builder(this)
            .setTitle("⚠️ Eliminar Empleado")
            .setMessage("¿Eliminar a " + emp.nombre + "?\n\n" +
                "• Revocará su acceso al sistema\n" +
                "• Sus movimientos registrados se conservan\n" +
                "• Esta acción no se puede deshacer")
            .setPositiveButton("Sí, eliminar", (d, w) -> {
                apiService.eliminarEmpleado(emp.idUsuario, idNegocio)
                    .enqueue(new Callback<ApiResponse<Object>>() {
                        @Override
                        public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                               @NonNull Response<ApiResponse<Object>> response) {
                            if (response.isSuccessful() && response.body() != null
                                    && response.body().success) {
                                Toast.makeText(EmpleadosActivity.this,
                                    "✅ Empleado eliminado", Toast.LENGTH_SHORT).show();
                                cargarEmpleados();
                            } else {
                                String msg = response.body() != null
                                    ? response.body().message : "Error";
                                Toast.makeText(EmpleadosActivity.this, msg, Toast.LENGTH_LONG).show();
                            }
                        }
                        @Override
                        public void onFailure(@NonNull Call<ApiResponse<Object>> call,
                                              @NonNull Throwable t) {
                            Toast.makeText(EmpleadosActivity.this,
                                "Error de conexión", Toast.LENGTH_SHORT).show();
                        }
                    });
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }

    private String formatarFecha(String fecha) {
        if (fecha == null || fecha.isEmpty()) return "—";
        try {
            String f = fecha.contains("T") ? fecha.substring(0, 10) : fecha;
            String[] parts = f.split("-");
            String[] meses = {"","enero","febrero","marzo","abril","mayo","junio",
                              "julio","agosto","septiembre","octubre","noviembre","diciembre"};
            int mes = Integer.parseInt(parts[1]);
            return parts[2] + " de " + meses[mes] + " de " + parts[0];
        } catch (Exception e) { return fecha; }
    }

    // ── Adapter ─────────────────────────────────────────────────────────────
    private class EmpleadoAdapter extends RecyclerView.Adapter<EmpleadoAdapter.VH> {

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_empleado, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            EmpleadoItem emp = lista.get(pos);

            h.tvNombre.setText(emp.nombre);
            h.tvEmail.setText("✉️  " + (emp.correo != null ? emp.correo : "—"));
            h.tvTelefono.setText("📞  " + (emp.telefono != null && !emp.telefono.isEmpty()
                ? emp.telefono : "Sin teléfono"));
            h.tvRol.setText("Rol: " + (emp.rol != null ? emp.rol : "Empleado"));
            h.tvFecha.setText("📅  Miembro desde: " + formatarFecha(emp.fechaRegistro));
            h.tvMovimientos.setText("📊  " + emp.totalMovimientos + " movimiento(s) registrado(s)");

            h.btnVerDetalles.setOnClickListener(v -> verDetalles(emp));
            h.btnEliminar.setOnClickListener(v -> confirmarEliminar(emp));
        }

        @Override public int getItemCount() { return lista.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvNombre, tvEmail, tvTelefono, tvRol, tvFecha,
                     tvMovimientos, btnVerDetalles, btnEliminar;

            VH(@NonNull View v) {
                super(v);
                tvNombre      = v.findViewById(R.id.tvNombreEmpleado);
                tvEmail       = v.findViewById(R.id.tvEmailEmpleado);
                tvTelefono    = v.findViewById(R.id.tvTelefonoEmpleado);
                tvRol         = v.findViewById(R.id.tvRolEmpleado);
                tvFecha       = v.findViewById(R.id.tvFechaEmpleado);
                tvMovimientos = v.findViewById(R.id.tvMovimientosEmpleado);
                btnVerDetalles= v.findViewById(R.id.btnVerDetallesEmpleado);
                btnEliminar   = v.findViewById(R.id.btnEliminarEmpleado);
            }
        }
    }
}
