package cruz.moises.multistock.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import cruz.moises.multistock.R;
import cruz.moises.multistock.models.Producto;

public class ProductosAdapter extends RecyclerView.Adapter<ProductosAdapter.ViewHolder> {

    private final List<Producto> productos;
    private final Context context;
    private final boolean isOwner;
    private OnProductoClickListener listener;

    public interface OnProductoClickListener {
        void onVerDetalles(Producto producto);
        void onEditar(Producto producto);      // solo dueño
        void onRegistrarEntrada(Producto producto);
        void onRegistrarSalida(Producto producto);
    }

    public ProductosAdapter(Context context, List<Producto> productos, boolean isOwner) {
        this.context   = context;
        this.productos = productos;
        this.isOwner   = isOwner;
    }

    public void setOnProductoClickListener(OnProductoClickListener l) { this.listener = l; }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_producto, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Producto p = productos.get(position);
        NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

        h.tvNombre.setText(p.nombre);
        h.tvSku.setText("SKU: " + p.sku);
        h.tvCategoria.setText(p.nombreCategoria);
        h.tvPrecioVenta.setText(fmt.format(p.precioVenta));
        h.tvStock.setText("📦 Stock: " + p.cantidadActual);

        // Color de fondo y badge según estado de stock
        switch (p.estadoStock != null ? p.estadoStock : "normal") {
            case "sin_stock":
                h.card.setCardBackgroundColor(
                        ContextCompat.getColor(context, R.color.stock_sin_stock_bg));
                h.tvBadgeStock.setText("❌ SIN STOCK");
                h.tvBadgeStock.setTextColor(
                        ContextCompat.getColor(context, R.color.error));
                h.btnSalida.setEnabled(false);
                h.btnSalida.setAlpha(0.4f);
                break;
            case "critico":
                h.card.setCardBackgroundColor(
                        ContextCompat.getColor(context, R.color.stock_critico_bg));
                h.tvBadgeStock.setText("🚨 CRÍTICO");
                h.tvBadgeStock.setTextColor(
                        ContextCompat.getColor(context, R.color.error));
                h.btnSalida.setEnabled(true);
                h.btnSalida.setAlpha(1f);
                break;
            case "bajo":
                h.card.setCardBackgroundColor(
                        ContextCompat.getColor(context, R.color.stock_bajo_bg));
                h.tvBadgeStock.setText("⚠️ BAJO");
                h.tvBadgeStock.setTextColor(
                        ContextCompat.getColor(context, R.color.warning));
                h.btnSalida.setEnabled(true);
                h.btnSalida.setAlpha(1f);
                break;
            default: // normal
                h.card.setCardBackgroundColor(
                        ContextCompat.getColor(context, R.color.white));
                h.tvBadgeStock.setText("✅ OK");
                h.tvBadgeStock.setTextColor(
                        ContextCompat.getColor(context, R.color.success));
                h.btnSalida.setEnabled(true);
                h.btnSalida.setAlpha(1f);
                break;
        }

        // Mostrar stock mínimo solo si hay alerta
        if (!p.esStockNormal()) {
            h.tvStockMin.setVisibility(View.VISIBLE);
            h.tvStockMin.setText("🎯 Mín: " + p.cantidadMinima);
        } else {
            h.tvStockMin.setVisibility(View.GONE);
        }

        // Botón editar solo para dueño
        h.btnEditar.setVisibility(isOwner ? View.VISIBLE : View.GONE);

        // Precio de compra solo para dueño
        if (isOwner) {
            h.tvPrecioCompra.setVisibility(View.VISIBLE);
            h.tvPrecioCompra.setText("Compra: " + fmt.format(p.precioCompra));
        } else {
            h.tvPrecioCompra.setVisibility(View.GONE);
        }

        // Clicks
        h.card.setOnClickListener(v -> { if (listener != null) listener.onVerDetalles(p); });
        h.btnEditar.setOnClickListener(v -> { if (listener != null) listener.onEditar(p); });
        h.btnEntrada.setOnClickListener(v -> { if (listener != null) listener.onRegistrarEntrada(p); });
        h.btnSalida.setOnClickListener(v -> { if (listener != null) listener.onRegistrarSalida(p); });
    }

    @Override
    public int getItemCount() { return productos.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvNombre, tvSku, tvCategoria, tvPrecioVenta, tvPrecioCompra;
        TextView tvStock, tvStockMin, tvBadgeStock;
        TextView btnEditar, btnEntrada, btnSalida;

        ViewHolder(@NonNull View v) {
            super(v);
            card           = v.findViewById(R.id.cardProducto);
            tvNombre       = v.findViewById(R.id.tvNombreProducto);
            tvSku          = v.findViewById(R.id.tvSkuProducto);
            tvCategoria    = v.findViewById(R.id.tvCategoriaProducto);
            tvPrecioVenta  = v.findViewById(R.id.tvPrecioVenta);
            tvPrecioCompra = v.findViewById(R.id.tvPrecioCompra);
            tvStock        = v.findViewById(R.id.tvStockActual);
            tvStockMin     = v.findViewById(R.id.tvStockMinimo);
            tvBadgeStock   = v.findViewById(R.id.tvBadgeStock);
            btnEditar      = v.findViewById(R.id.btnEditarProducto);
            btnEntrada     = v.findViewById(R.id.btnEntradaProducto);
            btnSalida      = v.findViewById(R.id.btnSalidaProducto);
        }
    }
}
