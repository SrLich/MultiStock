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
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.ArrayList;
import java.util.List;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.ProveedorItem;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProveedoresActivity extends AppCompatActivity {

    private RecyclerView         rvItems;
    private ProgressBar          progressBar;
    private LinearLayout         layoutVacio;
    private FloatingActionButton fabAgregar;

    private SessionManager       sessionManager;
    private ApiService           apiService;
    private int                  idNegocio;

    private final List<ProveedorItem> lista = new ArrayList<>();
    private ProveedorAdapter          adapter;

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
            getSupportActionBar().setTitle("🚚 Proveedores");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvItems     = findViewById(R.id.rvItems);
        progressBar = findViewById(R.id.progressBar);
        layoutVacio = findViewById(R.id.layoutVacio);
        fabAgregar  = findViewById(R.id.fabAgregar);

        adapter = new ProveedorAdapter();
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        rvItems.setAdapter(adapter);

        fabAgregar.setOnClickListener(v -> mostrarDialogoAgregar(null));

        cargarProveedores();
    }

    private void cargarProveedores() {
        progressBar.setVisibility(View.VISIBLE);
        rvItems.setVisibility(View.GONE);
        layoutVacio.setVisibility(View.GONE);

        apiService.getProveedoresCatalogo(idNegocio)
                .enqueue(new Callback<ApiResponse<List<ProveedorItem>>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<List<ProveedorItem>>> call,
                                           @NonNull Response<ApiResponse<List<ProveedorItem>>> response) {
                        progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success && response.body().data != null) {
                            lista.clear();
                            lista.addAll(response.body().data);
                            adapter.notifyDataSetChanged();
                            if (lista.isEmpty()) layoutVacio.setVisibility(View.VISIBLE);
                            else rvItems.setVisibility(View.VISIBLE);
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<List<ProveedorItem>>> call,
                                          @NonNull Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(ProveedoresActivity.this, "Error al cargar", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void mostrarDialogoAgregar(ProveedorItem existente) {
        // Layout del formulario
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(48, 24, 48, 8);

        EditText etNombre   = new EditText(this); etNombre.setHint("Nombre *");
        EditText etTelefono = new EditText(this); etTelefono.setHint("Teléfono (opcional)");
        EditText etCorreo   = new EditText(this); etCorreo.setHint("Correo (opcional)");

        if (existente != null) {
            etNombre.setText(existente.nombre);
            etTelefono.setText(existente.telefono);
            etCorreo.setText(existente.correo);
        }

        etNombre.setSelection(etNombre.getText().length());
        ll.addView(etNombre);
        ll.addView(etTelefono);
        ll.addView(etCorreo);

        String titulo = existente == null ? "Nuevo Proveedor" : "Editar Proveedor";

        new AlertDialog.Builder(this)
            .setTitle(titulo)
            .setView(ll)
            .setPositiveButton("Guardar", (d, w) -> {
                String nombre   = etNombre.getText().toString().trim();
                String telefono = etTelefono.getText().toString().trim();
                String correo   = etCorreo.getText().toString().trim();

                if (nombre.isEmpty()) {
                    Toast.makeText(this, "El nombre es requerido", Toast.LENGTH_SHORT).show();
                    return;
                }

                ApiService.CreateProveedorRequest req = new ApiService.CreateProveedorRequest(
                        nombre, telefono, correo);

                if (existente == null) {
                    crearProveedor(req);
                } else {
                    editarProveedor(existente.idProveedor, req);
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void crearProveedor(ApiService.CreateProveedorRequest req) {
        apiService.crearProveedor(idNegocio, req)
                .enqueue(new Callback<ApiResponse<ProveedorItem>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<ProveedorItem>> call,
                                           @NonNull Response<ApiResponse<ProveedorItem>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {
                            Toast.makeText(ProveedoresActivity.this,
                                    "✅ Proveedor creado", Toast.LENGTH_SHORT).show();
                            cargarProveedores();
                        } else {
                            String msg = response.body() != null ? response.body().message : "Error";
                            Toast.makeText(ProveedoresActivity.this, msg, Toast.LENGTH_LONG).show();
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<ProveedorItem>> call,
                                          @NonNull Throwable t) {
                        Toast.makeText(ProveedoresActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void editarProveedor(int id, ApiService.CreateProveedorRequest req) {
        apiService.editarProveedor(id, idNegocio, req)
                .enqueue(new Callback<ApiResponse<Object>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                           @NonNull Response<ApiResponse<Object>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {
                            Toast.makeText(ProveedoresActivity.this,
                                    "✅ Proveedor actualizado", Toast.LENGTH_SHORT).show();
                            cargarProveedores();
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {}
                });
    }

    private void confirmarEliminar(ProveedorItem prov) {
        new AlertDialog.Builder(this)
            .setTitle("Eliminar Proveedor")
            .setMessage("¿Eliminar \"" + prov.nombre + "\"?")
            .setPositiveButton("Eliminar", (d, w) -> {
                apiService.eliminarProveedor(prov.idProveedor, idNegocio)
                        .enqueue(new Callback<ApiResponse<Object>>() {
                            @Override
                            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                                   @NonNull Response<ApiResponse<Object>> response) {
                                if (response.isSuccessful() && response.body() != null
                                        && response.body().success) {
                                    Toast.makeText(ProveedoresActivity.this,
                                            "✅ Eliminado", Toast.LENGTH_SHORT).show();
                                    cargarProveedores();
                                }
                            }
                            @Override
                            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {}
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

    private class ProveedorAdapter extends RecyclerView.Adapter<ProveedorAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = getLayoutInflater().inflate(R.layout.item_proveedor, parent, false);
            return new VH(v);
        }
        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            ProveedorItem p = lista.get(pos);
            h.tvNombre.setText(p.nombre);

            // Info de contacto
            String contacto = "";
            if (p.telefono != null && !p.telefono.isEmpty()) contacto += "📞 " + p.telefono;
            if (p.correo   != null && !p.correo.isEmpty())   contacto += (contacto.isEmpty() ? "" : "  ") + "📧 " + p.correo;
            h.tvSub.setText(contacto.isEmpty() ? "Sin contacto" : contacto);

            if (p.totalCompras > 0) {
                h.tvExtra.setVisibility(View.VISIBLE);
                h.tvExtra.setText(p.totalCompras + " compra(s) registrada(s)");
            } else {
                h.tvExtra.setVisibility(View.GONE);
            }

            h.btnEditar.setOnClickListener(v -> mostrarDialogoAgregar(p));
            h.btnEliminar.setOnClickListener(v -> confirmarEliminar(p));
        }
        @Override public int getItemCount() { return lista.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvNombre, tvSub, tvExtra, btnEditar, btnEliminar;
            VH(@NonNull View v) {
                super(v);
                tvNombre   = v.findViewById(R.id.tvNombreItem);
                tvSub      = v.findViewById(R.id.tvSubtituloItem);
                tvExtra    = v.findViewById(R.id.tvExtraItem);
                btnEditar  = v.findViewById(R.id.btnEditar);
                btnEliminar= v.findViewById(R.id.btnEliminar);
            }
        }
    }
}
