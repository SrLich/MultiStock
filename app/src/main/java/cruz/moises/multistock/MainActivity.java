package cruz.moises.multistock;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.List;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.fragments.DashboardFragment;
import cruz.moises.multistock.fragments.InventarioFragment;
import cruz.moises.multistock.fragments.ReportesFragment;
import cruz.moises.multistock.models.AlertaStock;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.utils.SessionManager;
import cruz.moises.multistock.fragments.ConfigFragment;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    // ── Views ──────────────────────────────────────────────────────────────
    private TextView             tvNombreNegocio;
    private FrameLayout          btnNotificaciones;
    private TextView             tvBadgeNotif;
    private LinearLayout         btnUsuarioMenu;
    private BottomNavigationView bottomNav;

    // ── Data ───────────────────────────────────────────────────────────────
    private SessionManager sessionManager;
    private ApiService     apiService;

    public static final int RC_ENTRY   = 101;
    public static final int RC_SALE    = 102;
    public static final int RC_PRODUCT = 103;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        apiService     = ApiClient.getApiService();

        if (!sessionManager.isLoggedIn()) { goToStart(); return; }

        bindViews();
        setupToolbar();
        setupBottomNav();
        cargarBadgeAlertas();

        if (savedInstanceState == null) loadFragment(new DashboardFragment());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refrescar badge cada vez que volvemos al dashboard
        cargarBadgeAlertas();
    }

    // ── Views ──────────────────────────────────────────────────────────────
    private void bindViews() {
        tvNombreNegocio  = findViewById(R.id.tvNombreNegocio);
        btnNotificaciones = findViewById(R.id.btnNotificaciones);
        tvBadgeNotif     = findViewById(R.id.tvBadgeNotif);
        btnUsuarioMenu   = findViewById(R.id.btnUsuarioMenu);
        bottomNav        = findViewById(R.id.bottomNav);
    }

    // ── Toolbar ────────────────────────────────────────────────────────────
    private void setupToolbar() {
        // Nombre del negocio con emoji
        String nombre = sessionManager.getBusinessName();
        if (nombre != null && !nombre.isEmpty()) {
            String emoji = getEmojiForBusinessType(sessionManager.getBusinessType());
            tvNombreNegocio.setText(emoji + "  " + nombre);
        }

        // Campana → panel de alertas
        btnNotificaciones.setOnClickListener(v -> mostrarPanelAlertas());

        // Menú usuario
        btnUsuarioMenu.setOnClickListener(v -> showUserMenu());
    }

    // ── Badge de alertas de stock ──────────────────────────────────────────
    private void cargarBadgeAlertas() {
        int idNegocio = sessionManager.getBusinessId();
        apiService.getAlertasStock(idNegocio, 20)
                .enqueue(new Callback<ApiResponse<List<AlertaStock>>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<List<AlertaStock>>> call,
                                           @NonNull Response<ApiResponse<List<AlertaStock>>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null) {
                            int count = response.body().data.size();
                            runOnUiThread(() -> actualizarBadge(count));
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<List<AlertaStock>>> call,
                                          @NonNull Throwable t) {}
                });
    }

    private void actualizarBadge(int count) {
        if (count > 0) {
            tvBadgeNotif.setVisibility(View.VISIBLE);
            tvBadgeNotif.setText(count > 9 ? "9+" : String.valueOf(count));
        } else {
            tvBadgeNotif.setVisibility(View.GONE);
        }
    }

    // ── Panel de alertas de stock ──────────────────────────────────────────
    private void mostrarPanelAlertas() {
        int idNegocio = sessionManager.getBusinessId();
        apiService.getAlertasStock(idNegocio, 20)
                .enqueue(new Callback<ApiResponse<List<AlertaStock>>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<List<AlertaStock>>> call,
                                           @NonNull Response<ApiResponse<List<AlertaStock>>> response) {
                        if (!response.isSuccessful() || response.body() == null
                                || !response.body().success) return;

                        List<AlertaStock> alertas = response.body().data;
                        runOnUiThread(() -> {
                            if (alertas == null || alertas.isEmpty()) {
                                new AlertDialog.Builder(MainActivity.this)
                                    .setTitle("🔔 Notificaciones")
                                    .setMessage("✅ Todo el stock está en orden.\nNo hay alertas pendientes.")
                                    .setPositiveButton("Cerrar", null)
                                    .show();
                                return;
                            }

                            // Construir mensaje con todas las alertas
                            StringBuilder sb = new StringBuilder();
                            for (AlertaStock a : alertas) {
                                String icono = a.esSinStock() ? "❌" : a.esCritico() ? "🚨" : "⚠️";
                                sb.append(icono).append(" ").append(a.nombreProducto).append("\n");
                                sb.append("   Stock: ").append(a.cantidadActual)
                                  .append(" / Mín: ").append(a.cantidadMinima).append("\n\n");
                            }

                            String[] items = new String[alertas.size()];
                            for (int i = 0; i < alertas.size(); i++) {
                                AlertaStock a = alertas.get(i);
                                String icono = a.esSinStock() ? "❌" : a.esCritico() ? "🚨" : "⚠️";
                                items[i] = icono + " " + a.nombreProducto
                                        + " (" + a.cantidadActual + "/" + a.cantidadMinima + ")";
                            }

                            new AlertDialog.Builder(MainActivity.this)
                                .setTitle("🔔 Alertas de Stock (" + alertas.size() + ")")
                                .setItems(items, (dialog, which) -> {
                                    // Al tocar una alerta → abrir entrada para ese producto
                                    AlertaStock sel = alertas.get(which);
                                    abrirRegistrarEntrada(sel.idProducto, sel.nombreProducto,
                                            sel.sku, sel.cantidadActual, sel.cantidadMinima);
                                })
                                .setNegativeButton("Cerrar", null)
                                .show();
                        });
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<List<AlertaStock>>> call,
                                          @NonNull Throwable t) {}
                });
    }

    // ── Menú de usuario ────────────────────────────────────────────────────
    private void showUserMenu() {
        boolean isOwner  = sessionManager.isOwner();
        String  userName = sessionManager.getUserName();
        String  negocio  = sessionManager.getBusinessName();
        String  codigo   = sessionManager.getBusinessCode();
        String  rol      = isOwner ? "👨‍💼 Administrador" : "👤 Empleado";

        String[] opcionesOwner = {
            "👤 Mi Perfil",
            "📁 Categorías",
            "🚚 Proveedores",
            "👥 Gestionar Empleados",
            "📋 Código del Negocio",
            "📊 Ver Reportes",
            "❓ Ayuda",
            "🚪 Cerrar Sesión"
        };
        String[] opcionesEmployee = {
            "👤 Mi Perfil",
            "❓ Ayuda",
            "🚪 Cerrar Sesión"
        };

        String[] opciones = isOwner ? opcionesOwner : opcionesEmployee;
        String titulo = userName + "\n" + rol + "\n🏪 " + negocio;

        new AlertDialog.Builder(this)
            .setTitle(titulo)
            .setItems(opciones, (dialog, which) -> {
                String op = opciones[which];
                if (op.contains("Cerrar Sesión")) {
                    confirmLogout();
                } else if (op.contains("Categorías")) {
                    startActivity(new Intent(this, CategoriasActivity.class));
                } else if (op.contains("Proveedores")) {
                    startActivity(new Intent(this, ProveedoresActivity.class));
                } else if (op.contains("Código del Negocio")) {
                    showCodigoNegocio(codigo);
                } else if (op.contains("Ver Reportes")) {
                    loadFragment(new ReportesFragment());
                    bottomNav.setSelectedItemId(R.id.nav_reportes);
                } else if (op.contains("Gestionar Empleados")) {
                    startActivity(new Intent(this, EmpleadosActivity.class));
                }  else if (op.contains("Mi Perfil")) {
            startActivity(new Intent(this, cruz.moises.multistock.MiPerfilActivity.class));
        } else if (op.contains("Ayuda")) {
            // Navegar al tab de Config y que el usuario lo vea ahí
            loadFragment(new ConfigFragment());
            bottomNav.setSelectedItemId(R.id.nav_config);
        } else {
            Toast.makeText(this, op + " — próximamente", Toast.LENGTH_SHORT).show();
        }
            })
            .show();
    }

    private void showCodigoNegocio(String codigo) {
        new AlertDialog.Builder(this)
            .setTitle("📋 Código del Negocio")
            .setMessage("Comparte este código con tus empleados:\n\n" + codigo)
            .setPositiveButton("Copiar", (d, w) -> {
                android.content.ClipboardManager cb =
                    (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                cb.setPrimaryClip(android.content.ClipData.newPlainText("Código", codigo));
                Toast.makeText(this, "✅ Código copiado", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cerrar", null)
            .show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Seguro que quieres cerrar sesión?")
            .setPositiveButton("Sí, salir", (d, w) -> { sessionManager.logout(); goToStart(); })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    // ── BottomNav ──────────────────────────────────────────────────────────
    private void setupBottomNav() {
        boolean isOwner = sessionManager.isOwner();
        bottomNav.inflateMenu(isOwner ? R.menu.bottom_nav_owner : R.menu.bottom_nav_employee);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_inicio)      { loadFragment(new DashboardFragment());  return true; }
            if (id == R.id.nav_inventario)  { loadFragment(new InventarioFragment()); return true; }
            if (id == R.id.nav_reportes)    { loadFragment(new ReportesFragment());   return true; }
            if (id == R.id.nav_config)      { loadFragment(new ConfigFragment());   return true; }
            return false;
        });
    }

    // ── Navegación a activities de movimientos ─────────────────────────────
    public void abrirRegistrarEntrada(int productoId, String nombre, String sku,
                                       int stockActual, int stockMin) {
        Intent i = new Intent(this, RegisterEntryActivity.class);
        i.putExtra(RegisterEntryActivity.EXTRA_PRODUCTO_ID,     productoId);
        i.putExtra(RegisterEntryActivity.EXTRA_PRODUCTO_NOMBRE, nombre);
        i.putExtra(RegisterEntryActivity.EXTRA_PRODUCTO_SKU,    sku);
        i.putExtra(RegisterEntryActivity.EXTRA_STOCK_ACTUAL,    stockActual);
        i.putExtra(RegisterEntryActivity.EXTRA_STOCK_MIN,       stockMin);
        startActivityForResult(i, RC_ENTRY);
    }

    public void abrirRegistrarSalida(int productoId, String nombre, String sku,
                                      double precioVenta, int stockActual, int stockMin) {
        Intent i = new Intent(this, RegisterSaleActivity.class);
        i.putExtra(RegisterSaleActivity.EXTRA_PRODUCTO_ID,     productoId);
        i.putExtra(RegisterSaleActivity.EXTRA_PRODUCTO_NOMBRE, nombre);
        i.putExtra(RegisterSaleActivity.EXTRA_PRODUCTO_SKU,    sku);
        i.putExtra(RegisterSaleActivity.EXTRA_PRECIO_VENTA,    precioVenta);
        i.putExtra(RegisterSaleActivity.EXTRA_STOCK_ACTUAL,    stockActual);
        i.putExtra(RegisterSaleActivity.EXTRA_STOCK_MIN,       stockMin);
        startActivityForResult(i, RC_SALE);
    }

    public void abrirNuevaEntrada()   { startActivityForResult(new Intent(this, RegisterEntryActivity.class), RC_ENTRY); }
    public void abrirNuevaSalida()    { startActivityForResult(new Intent(this, RegisterSaleActivity.class),  RC_SALE);  }
    public void abrirNuevoProducto()  { startActivityForResult(new Intent(this, AddProductActivity.class),    RC_PRODUCT); }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            cargarBadgeAlertas(); // refrescar badge
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
            if (current instanceof DashboardFragment)  loadFragment(new DashboardFragment());
            else if (current instanceof InventarioFragment) loadFragment(new InventarioFragment());
        }
    }

    // ── Helpers ────────────────────────────────────────────────────────────
    public void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
            .replace(R.id.fragmentContainer, fragment).commit();
    }

    private void goToStart() {
        startActivity(new Intent(this, StartActivity.class)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }

    private String getEmojiForBusinessType(String tipo) {
        if (tipo == null) return "🏪";
        switch (tipo.toLowerCase()) {
            case "abarrotes":  return "🛒";
            case "joyeria":    return "💎";
            case "ferreteria": return "🔧";
            case "papeleria":  return "📚";
            case "ropa":       return "👕";
            case "tecnologia": return "💻";
            default:           return "🏪";
        }
    }
}
