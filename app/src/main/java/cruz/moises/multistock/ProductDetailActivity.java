package cruz.moises.multistock;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import java.text.NumberFormat;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    // ── Extras ─────────────────────────────────────────────────────────────
    public static final String EXTRA_PRODUCTO_ID  = "productoId";
    public static final String EXTRA_NOMBRE       = "nombre";
    public static final String EXTRA_SKU          = "sku";
    public static final String EXTRA_DESCRIPCION  = "descripcion";
    public static final String EXTRA_CATEGORIA    = "categoria";
    public static final String EXTRA_PRECIO_VENTA = "precioVenta";
    public static final String EXTRA_PRECIO_COMPRA= "precioCompra";
    public static final String EXTRA_STOCK_ACTUAL = "stockActual";
    public static final String EXTRA_STOCK_MINIMO = "stockMinimo";
    public static final String EXTRA_UNIDAD       = "unidad";
    public static final String EXTRA_MARCA        = "marca";
    public static final String EXTRA_ESTADO_STOCK = "estadoStock";
    public static final String EXTRA_IS_OWNER     = "isOwner";

    private final NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Detalle de Producto");
        }

        // Leer datos del intent
        int    productoId  = getIntent().getIntExtra(EXTRA_PRODUCTO_ID, 0);
        String nombre      = getIntent().getStringExtra(EXTRA_NOMBRE);
        String sku         = getIntent().getStringExtra(EXTRA_SKU);
        String descripcion = getIntent().getStringExtra(EXTRA_DESCRIPCION);
        String categoria   = getIntent().getStringExtra(EXTRA_CATEGORIA);
        double precioVenta = getIntent().getDoubleExtra(EXTRA_PRECIO_VENTA, 0);
        double precioCompra= getIntent().getDoubleExtra(EXTRA_PRECIO_COMPRA, 0);
        int    stockActual = getIntent().getIntExtra(EXTRA_STOCK_ACTUAL, 0);
        int    stockMin    = getIntent().getIntExtra(EXTRA_STOCK_MINIMO, 0);
        String unidad      = getIntent().getStringExtra(EXTRA_UNIDAD);
        String marca       = getIntent().getStringExtra(EXTRA_MARCA);
        String estadoStock = getIntent().getStringExtra(EXTRA_ESTADO_STOCK);
        boolean isOwner    = getIntent().getBooleanExtra(EXTRA_IS_OWNER, false);

        // ── Llenar views ───────────────────────────────────────────────────
        ((TextView) findViewById(R.id.tvNombreDetalle)).setText(nombre != null ? nombre : "");
        ((TextView) findViewById(R.id.tvSkuDetalle)).setText("SKU: " + (sku != null ? sku : ""));
        ((TextView) findViewById(R.id.tvCategoriaDetalle)).setText(
                "📁 " + (categoria != null ? categoria : "Sin categoría"));
        ((TextView) findViewById(R.id.tvMarcaDetalle)).setText(
                "🏷️ Marca: " + (marca != null && !marca.isEmpty() ? marca : "—"));
        ((TextView) findViewById(R.id.tvUnidadDetalle)).setText(
                "📏 Unidad: " + (unidad != null ? unidad : "pieza"));
        ((TextView) findViewById(R.id.tvDescripcionDetalle)).setText(
                descripcion != null && !descripcion.isEmpty() ? descripcion : "Sin descripción");
        ((TextView) findViewById(R.id.tvPrecioVentaDetalle)).setText(fmt.format(precioVenta));
        ((TextView) findViewById(R.id.tvStockActualDetalle)).setText(
                stockActual + " " + (unidad != null ? unidad : "unidades"));
        ((TextView) findViewById(R.id.tvStockMinimoDetalle)).setText(
                stockMin + " " + (unidad != null ? unidad : "unidades"));

        // Badge y color de estado
        TextView tvEstado = findViewById(R.id.tvEstadoStockDetalle);
        if (estadoStock != null) {
            switch (estadoStock) {
                case "sin_stock":
                    tvEstado.setText("❌ SIN STOCK");
                    tvEstado.setTextColor(getColor(R.color.error));
                    break;
                case "critico":
                    tvEstado.setText("🚨 CRÍTICO");
                    tvEstado.setTextColor(getColor(R.color.error));
                    break;
                case "bajo":
                    tvEstado.setText("⚠️ STOCK BAJO");
                    tvEstado.setTextColor(getColor(R.color.warning));
                    break;
                default:
                    tvEstado.setText("✅ NORMAL");
                    tvEstado.setTextColor(getColor(R.color.success));
            }
        }

        // Precio de compra solo para dueño
        TextView tvPrecioCompra = findViewById(R.id.tvPrecioCompraDetalle);
        TextView labelCompra    = findViewById(R.id.labelPrecioCompra);
        if (isOwner) {
            tvPrecioCompra.setVisibility(View.VISIBLE);
            labelCompra.setVisibility(View.VISIBLE);
            tvPrecioCompra.setText(fmt.format(precioCompra));

            double margen = precioVenta > 0
                ? ((precioVenta - precioCompra) / precioVenta) * 100 : 0;
            ((TextView) findViewById(R.id.tvMargenDetalle)).setText(
                    String.format(Locale.getDefault(),
                            "Margen: %s (%.1f%%)",
                            fmt.format(precioVenta - precioCompra), margen));
            findViewById(R.id.tvMargenDetalle).setVisibility(View.VISIBLE);
        } else {
            tvPrecioCompra.setVisibility(View.GONE);
            labelCompra.setVisibility(View.GONE);
            findViewById(R.id.tvMargenDetalle).setVisibility(View.GONE);
        }

        // ── Botones de acción ──────────────────────────────────────────────
        MaterialButton btnEntrada = findViewById(R.id.btnEntradaDetalle);
        MaterialButton btnSalida  = findViewById(R.id.btnSalidaDetalle);

        btnEntrada.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterEntryActivity.class);
            intent.putExtra(RegisterEntryActivity.EXTRA_PRODUCTO_ID,     productoId);
            intent.putExtra(RegisterEntryActivity.EXTRA_PRODUCTO_NOMBRE, nombre);
            intent.putExtra(RegisterEntryActivity.EXTRA_PRODUCTO_SKU,    sku);
            intent.putExtra(RegisterEntryActivity.EXTRA_STOCK_ACTUAL,    stockActual);
            intent.putExtra(RegisterEntryActivity.EXTRA_STOCK_MIN,       stockMin);
            startActivity(intent);
            finish(); // regresar al inventario después
        });

        btnSalida.setOnClickListener(v -> {
            if (stockActual <= 0) {
                btnSalida.setEnabled(false);
                return;
            }
            Intent intent = new Intent(this, RegisterSaleActivity.class);
            intent.putExtra(RegisterSaleActivity.EXTRA_PRODUCTO_ID,     productoId);
            intent.putExtra(RegisterSaleActivity.EXTRA_PRODUCTO_NOMBRE, nombre);
            intent.putExtra(RegisterSaleActivity.EXTRA_PRODUCTO_SKU,    sku);
            intent.putExtra(RegisterSaleActivity.EXTRA_PRECIO_VENTA,    precioVenta);
            intent.putExtra(RegisterSaleActivity.EXTRA_STOCK_ACTUAL,    stockActual);
            intent.putExtra(RegisterSaleActivity.EXTRA_STOCK_MIN,       stockMin);
            startActivity(intent);
            finish();
        });

        if (stockActual <= 0) {
            btnSalida.setEnabled(false);
            btnSalida.setAlpha(0.5f);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
