package cruz.moises.multistock;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.Categoria;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoriasActivity extends AppCompatActivity {

    private RecyclerView          rvItems;
    private ProgressBar           progressBar;
    private LinearLayout          layoutVacio;
    private TextView              tvContador;
    private FloatingActionButton  fabAgregar;

    private SessionManager        sessionManager;
    private ApiService            apiService;
    private int                   idNegocio;
    private final List<Categoria> lista = new ArrayList<>();
    private CategoriaAdapter      adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categorias_proveedores);

        sessionManager = new SessionManager(this);
        apiService     = ApiClient.getApiService();
        idNegocio      = sessionManager.getBusinessId();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("📁 Categorías");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvItems     = findViewById(R.id.rvItems);
        progressBar = findViewById(R.id.progressBar);
        layoutVacio = findViewById(R.id.layoutVacio);
        tvContador  = findViewById(R.id.tvContador);
        fabAgregar  = findViewById(R.id.fabAgregar);

        adapter = new CategoriaAdapter();
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        rvItems.setAdapter(adapter);

        fabAgregar.setOnClickListener(v -> mostrarDialogoAgregar());
        cargarCategorias();
    }

    private void cargarCategorias() {
        progressBar.setVisibility(View.VISIBLE);
        rvItems.setVisibility(View.GONE);
        layoutVacio.setVisibility(View.GONE);

        apiService.getCategoriasAdmin(idNegocio)
            .enqueue(new Callback<ApiResponse<List<Categoria>>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<List<Categoria>>> call,
                                       @NonNull Response<ApiResponse<List<Categoria>>> response) {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null
                            && response.body().success && response.body().data != null) {
                        lista.clear();
                        lista.addAll(response.body().data);
                        adapter.notifyDataSetChanged();
                        int count = lista.size();
                        if (tvContador != null)
                            tvContador.setText(count + " categoría" + (count != 1 ? "s" : "") + " activa" + (count != 1 ? "s" : ""));
                        if (lista.isEmpty()) layoutVacio.setVisibility(View.VISIBLE);
                        else rvItems.setVisibility(View.VISIBLE);
                    } else {
                        layoutVacio.setVisibility(View.VISIBLE);
                    }
                }
                @Override
                public void onFailure(@NonNull Call<ApiResponse<List<Categoria>>> call, @NonNull Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(CategoriasActivity.this, "Error al cargar categorías", Toast.LENGTH_SHORT).show();
                    layoutVacio.setVisibility(View.VISIBLE);
                }
            });
    }

    private void mostrarDialogoAgregar() {
        mostrarDialogoNombre("Nueva Categoría", "", nombre -> {
            apiService.crearCategoria(idNegocio, new ApiService.NombreRequest(nombre))
                .enqueue(new Callback<ApiResponse<Categoria>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Categoria>> call,
                                           @NonNull Response<ApiResponse<Categoria>> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().success) {
                            Toast.makeText(CategoriasActivity.this, "✅ Categoría creada", Toast.LENGTH_SHORT).show();
                            cargarCategorias();
                        } else {
                            String msg = response.body() != null ? response.body().message : "Error al crear";
                            Toast.makeText(CategoriasActivity.this, msg, Toast.LENGTH_LONG).show();
                        }
                    }
                    @Override public void onFailure(@NonNull Call<ApiResponse<Categoria>> call, @NonNull Throwable t) {
                        Toast.makeText(CategoriasActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                    }
                });
        });
    }

    private void mostrarDialogoEditar(Categoria cat) {
        mostrarDialogoNombre("Editar Categoría", cat.nombre, nombre -> {
            apiService.editarCategoria(cat.idCategoria, idNegocio, new ApiService.NombreRequest(nombre))
                .enqueue(new Callback<ApiResponse<Object>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                           @NonNull Response<ApiResponse<Object>> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().success) {
                            Toast.makeText(CategoriasActivity.this, "✅ Categoría actualizada", Toast.LENGTH_SHORT).show();
                            cargarCategorias();
                        }
                    }
                    @Override public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {}
                });
        });
    }

    private void confirmarEliminar(Categoria cat) {
        String productos = cat.totalProductos > 0
            ? "\n\n⚠️ Esta categoría tiene " + cat.totalProductos + " producto(s). Solo se puede eliminar si no tiene productos asociados."
            : "";
        new AlertDialog.Builder(this)
            .setTitle("Eliminar Categoría")
            .setMessage("¿Eliminar \"" + cat.nombre + "\"?" + productos)
            .setPositiveButton("Eliminar", (d, w) -> {
                apiService.eliminarCategoria(cat.idCategoria, idNegocio)
                    .enqueue(new Callback<ApiResponse<Object>>() {
                        @Override
                        public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                               @NonNull Response<ApiResponse<Object>> response) {
                            if (response.isSuccessful() && response.body() != null && response.body().success) {
                                Toast.makeText(CategoriasActivity.this, "✅ Categoría eliminada", Toast.LENGTH_SHORT).show();
                                cargarCategorias();
                            } else {
                                String msg = response.body() != null ? response.body().message : "No se pudo eliminar";
                                Toast.makeText(CategoriasActivity.this, msg, Toast.LENGTH_LONG).show();
                            }
                        }
                        @Override public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {}
                    });
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    interface NombreCallback { void onNombre(String nombre); }

    private void mostrarDialogoNombre(String titulo, String valorInicial, NombreCallback cb) {
        EditText et = new EditText(this);
        et.setText(valorInicial);
        et.setSelection(valorInicial.length());
        et.setHint("Nombre de la categoría");
        LinearLayout ll = new LinearLayout(this);
        ll.setPadding(48, 24, 48, 8);
        ll.addView(et);

        new AlertDialog.Builder(this)
            .setTitle(titulo)
            .setView(ll)
            .setPositiveButton("Guardar", (d, w) -> {
                String nombre = et.getText().toString().trim();
                if (nombre.isEmpty()) {
                    Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show();
                    return;
                }
                cb.onNombre(nombre);
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }

    // ── Adapter ─────────────────────────────────────────────────────────────
    private class CategoriaAdapter extends RecyclerView.Adapter<CategoriaAdapter.VH> {

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = getLayoutInflater().inflate(R.layout.item_categoria, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            Categoria cat = lista.get(pos);
            h.tvNombre.setText(cat.nombre);

            // Mostrar número de productos
            if (cat.totalProductos > 0) {
                h.tvSub.setText(cat.totalProductos + " producto" + (cat.totalProductos != 1 ? "s" : ""));
                h.tvSub.setVisibility(View.VISIBLE);
            } else {
                h.tvSub.setText("Sin productos");
                h.tvSub.setVisibility(View.VISIBLE);
            }

            h.btnEditar.setOnClickListener(v -> mostrarDialogoEditar(cat));
            h.btnEliminar.setOnClickListener(v -> confirmarEliminar(cat));
        }

        @Override public int getItemCount() { return lista.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvNombre, tvSub, btnEditar, btnEliminar;
            VH(@NonNull View v) {
                super(v);
                tvNombre   = v.findViewById(R.id.tvNombreItem);
                tvSub      = v.findViewById(R.id.tvSubtituloItem);
                btnEditar  = v.findViewById(R.id.btnEditar);
                btnEliminar= v.findViewById(R.id.btnEliminar);
            }
        }
    }
}
