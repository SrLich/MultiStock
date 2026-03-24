package cruz.moises.multistock.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;
import cruz.moises.multistock.AddProductActivity;
import cruz.moises.multistock.EditProductActivity;
import cruz.moises.multistock.ProductDetailActivity;
import cruz.moises.multistock.R;
import cruz.moises.multistock.RegisterEntryActivity;
import cruz.moises.multistock.RegisterSaleActivity;
import cruz.moises.multistock.adapters.ProductosAdapter;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.Producto;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InventarioFragment extends Fragment {

    private TextInputEditText    etBusqueda;
    private ChipGroup            chipGroupFiltros;
    private Chip                 chipTodos, chipStockBajo, chipCritico, chipSinStock;
    private RecyclerView         rvProductos;
    private ProgressBar          progressInventario;
    private TextView             tvContadorProductos;
    private LinearLayout         layoutSinProductos;
    private FloatingActionButton fabAgregarProducto;

    private SessionManager   sessionManager;
    private ApiService       apiService;
    private ProductosAdapter adapter;
    private final List<Producto> listaProductos = new ArrayList<>();

    private boolean isOwner;
    private int     idNegocio;
    private String  filtroActual   = null;
    private String  busquedaActual = "";
    private boolean cargando       = false;

    private static final int RC_ENTRY   = 101;
    private static final int RC_SALE    = 102;
    private static final int RC_PRODUCT = 103;
    private static final int RC_EDIT    = 104;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inventario, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        apiService     = ApiClient.getApiService();
        isOwner        = sessionManager.isOwner();
        idNegocio      = sessionManager.getBusinessId();

        bindViews(view);
        setupRecyclerView();
        setupBusqueda();
        setupFiltros();
        setupFab();
        cargarProductos();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargando = false;
        cargarProductos();
    }

    private void bindViews(View v) {
        etBusqueda          = v.findViewById(R.id.etBusqueda);
        chipGroupFiltros    = v.findViewById(R.id.chipGroupFiltros);
        chipTodos           = v.findViewById(R.id.chipTodos);
        chipStockBajo       = v.findViewById(R.id.chipStockBajo);
        chipCritico         = v.findViewById(R.id.chipCritico);
        chipSinStock        = v.findViewById(R.id.chipSinStock);
        rvProductos         = v.findViewById(R.id.rvProductos);
        progressInventario  = v.findViewById(R.id.progressInventario);
        tvContadorProductos = v.findViewById(R.id.tvContadorProductos);
        layoutSinProductos  = v.findViewById(R.id.layoutSinProductos);
        fabAgregarProducto  = v.findViewById(R.id.fabAgregarProducto);
    }

    private void setupRecyclerView() {
        adapter = new ProductosAdapter(requireContext(), listaProductos, isOwner);
        adapter.setOnProductoClickListener(new ProductosAdapter.OnProductoClickListener() {

            @Override
            public void onVerDetalles(Producto p) {
                Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
                intent.putExtra(ProductDetailActivity.EXTRA_PRODUCTO_ID,    p.idProducto);
                intent.putExtra(ProductDetailActivity.EXTRA_NOMBRE,         p.nombre);
                intent.putExtra(ProductDetailActivity.EXTRA_SKU,            p.sku);
                intent.putExtra(ProductDetailActivity.EXTRA_DESCRIPCION,    p.descripcion);
                intent.putExtra(ProductDetailActivity.EXTRA_CATEGORIA,      p.nombreCategoria);
                intent.putExtra(ProductDetailActivity.EXTRA_PRECIO_VENTA,   p.precioVenta);
                intent.putExtra(ProductDetailActivity.EXTRA_PRECIO_COMPRA,  p.precioCompra);
                intent.putExtra(ProductDetailActivity.EXTRA_STOCK_ACTUAL,   p.cantidadActual);
                intent.putExtra(ProductDetailActivity.EXTRA_STOCK_MINIMO,   p.cantidadMinima);
                intent.putExtra(ProductDetailActivity.EXTRA_UNIDAD,         p.unidadMedida);
                intent.putExtra(ProductDetailActivity.EXTRA_MARCA,          p.marca);
                intent.putExtra(ProductDetailActivity.EXTRA_ESTADO_STOCK,   p.estadoStock);
                intent.putExtra(ProductDetailActivity.EXTRA_IS_OWNER,       isOwner);
                startActivity(intent);
            }

            @Override
            public void onEditar(Producto p) {
                // Abrir EditProductActivity con todos los datos del producto
                Intent intent = new Intent(requireContext(), EditProductActivity.class);
                intent.putExtra(EditProductActivity.EXTRA_PRODUCTO_ID,       p.idProducto);
                intent.putExtra(EditProductActivity.EXTRA_NOMBRE,            p.nombre);
                intent.putExtra(EditProductActivity.EXTRA_SKU,               p.sku);
                intent.putExtra(EditProductActivity.EXTRA_DESCRIPCION,       p.descripcion);
                intent.putExtra(EditProductActivity.EXTRA_MARCA,             p.marca);
                intent.putExtra(EditProductActivity.EXTRA_PRECIO_COMPRA,     p.precioCompra);
                intent.putExtra(EditProductActivity.EXTRA_PRECIO_VENTA,      p.precioVenta);
                intent.putExtra(EditProductActivity.EXTRA_STOCK_ACTUAL,      p.cantidadActual);
                intent.putExtra(EditProductActivity.EXTRA_STOCK_MINIMO,      p.cantidadMinima);
                intent.putExtra(EditProductActivity.EXTRA_UNIDAD,            p.unidadMedida);
                intent.putExtra(EditProductActivity.EXTRA_CATEGORIA_ID, p.idCategoria);
                intent.putExtra(EditProductActivity.EXTRA_CATEGORIA_NOMBRE,  p.nombreCategoria);
                startActivityForResult(intent, RC_EDIT);
            }

            @Override
            public void onRegistrarEntrada(Producto p) {
                Intent intent = new Intent(requireContext(), RegisterEntryActivity.class);
                intent.putExtra(RegisterEntryActivity.EXTRA_PRODUCTO_ID,     p.idProducto);
                intent.putExtra(RegisterEntryActivity.EXTRA_PRODUCTO_NOMBRE, p.nombre);
                intent.putExtra(RegisterEntryActivity.EXTRA_PRODUCTO_SKU,    p.sku);
                intent.putExtra(RegisterEntryActivity.EXTRA_STOCK_ACTUAL,    p.cantidadActual);
                intent.putExtra(RegisterEntryActivity.EXTRA_STOCK_MIN,       p.cantidadMinima);
                startActivityForResult(intent, RC_ENTRY);
            }

            @Override
            public void onRegistrarSalida(Producto p) {
                if (p.esSinStock()) {
                    Toast.makeText(requireContext(),
                            "Sin stock disponible de " + p.nombre, Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent intent = new Intent(requireContext(), RegisterSaleActivity.class);
                intent.putExtra(RegisterSaleActivity.EXTRA_PRODUCTO_ID,     p.idProducto);
                intent.putExtra(RegisterSaleActivity.EXTRA_PRODUCTO_NOMBRE, p.nombre);
                intent.putExtra(RegisterSaleActivity.EXTRA_PRODUCTO_SKU,    p.sku);
                intent.putExtra(RegisterSaleActivity.EXTRA_PRECIO_VENTA,    p.precioVenta);
                intent.putExtra(RegisterSaleActivity.EXTRA_STOCK_ACTUAL,    p.cantidadActual);
                intent.putExtra(RegisterSaleActivity.EXTRA_STOCK_MIN,       p.cantidadMinima);
                startActivityForResult(intent, RC_SALE);
            }
        });
        rvProductos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvProductos.setAdapter(adapter);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_ENTRY || requestCode == RC_SALE
                || requestCode == RC_PRODUCT || requestCode == RC_EDIT) {
            cargando = false;
            cargarProductos();
        }
    }

    private void setupBusqueda() {
        etBusqueda.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int st, int b, int c) {
                busquedaActual = s.toString().trim();
                cargando = false;
                cargarProductos();
            }
        });
    }

    private void setupFiltros() {
        chipGroupFiltros.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if      (id == R.id.chipTodos)     filtroActual = null;
            else if (id == R.id.chipStockBajo) filtroActual = "bajo";
            else if (id == R.id.chipCritico)   filtroActual = "critico";
            else if (id == R.id.chipSinStock)  filtroActual = "sin_stock";
            cargando = false;
            cargarProductos();
        });
    }

    private void setupFab() {
        if (isOwner) {
            fabAgregarProducto.setVisibility(View.VISIBLE);
            fabAgregarProducto.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), AddProductActivity.class);
                startActivityForResult(intent, RC_PRODUCT);
            });
        } else {
            fabAgregarProducto.setVisibility(View.GONE);
        }
    }

    private void cargarProductos() {
        if (cargando) return;
        cargando = true;

        progressInventario.setVisibility(View.VISIBLE);
        rvProductos.setVisibility(View.GONE);
        layoutSinProductos.setVisibility(View.GONE);
        tvContadorProductos.setText("Buscando...");

        apiService.getProductos(idNegocio, busquedaActual, filtroActual, 1, 50)
                .enqueue(new Callback<ApiResponse<ApiService.ProductosPageResponse>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiResponse<ApiService.ProductosPageResponse>> call,
                            @NonNull Response<ApiResponse<ApiService.ProductosPageResponse>> response) {
                        if (!isAdded()) return;
                        cargando = false;
                        progressInventario.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {
                            ApiService.ProductosPageResponse data = response.body().data;
                            if (data != null && data.productos != null && !data.productos.isEmpty()) {
                                listaProductos.clear();
                                listaProductos.addAll(data.productos);
                                adapter.notifyDataSetChanged();
                                rvProductos.setVisibility(View.VISIBLE);
                                tvContadorProductos.setText(
                                        data.total + " producto(s) encontrado(s)");
                            } else {
                                mostrarSinProductos();
                            }
                        } else {
                            mostrarSinProductos();
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<ApiResponse<ApiService.ProductosPageResponse>> call,
                            @NonNull Throwable t) {
                        if (!isAdded()) return;
                        cargando = false;
                        progressInventario.setVisibility(View.GONE);
                        Toast.makeText(requireContext(),
                                "Error al cargar productos", Toast.LENGTH_SHORT).show();
                        tvContadorProductos.setText("Error al cargar");
                    }
                });
    }

    private void mostrarSinProductos() {
        layoutSinProductos.setVisibility(View.VISIBLE);
        tvContadorProductos.setText("0 productos encontrados");
        listaProductos.clear();
        adapter.notifyDataSetChanged();
    }
}
