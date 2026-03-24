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
import java.util.List;
import cruz.moises.multistock.R;
import cruz.moises.multistock.models.AlertaStock;

public class AlertasAdapter extends RecyclerView.Adapter<AlertasAdapter.ViewHolder> {

    private final List<AlertaStock> alertas;
    private final Context context;
    private OnAlertaClickListener listener;

    public interface OnAlertaClickListener {
        void onRegistrarEntrada(AlertaStock alerta);
        void onVerDetalles(AlertaStock alerta);
    }

    public AlertasAdapter(Context context, List<AlertaStock> alertas) {
        this.context = context;
        this.alertas = alertas;
    }

    public void setOnAlertaClickListener(OnAlertaClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_alerta_stock, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AlertaStock alerta = alertas.get(position);

        holder.tvNombreProducto.setText(alerta.nombreProducto);
        holder.tvSku.setText("SKU: " + alerta.sku);
        holder.tvStockInfo.setText(
                "Stock: " + alerta.cantidadActual + " / Mínimo: " + alerta.cantidadMinima);

        // Color e ícono según nivel
        if (alerta.esSinStock()) {
            holder.tvNivelAlerta.setText("❌ SIN STOCK");
            holder.tvNivelAlerta.setTextColor(
                    ContextCompat.getColor(context, R.color.error));
            holder.cardAlerta.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.stock_sin_stock_bg));
        } else if (alerta.esCritico()) {
            holder.tvNivelAlerta.setText("🚨 STOCK CRÍTICO");
            holder.tvNivelAlerta.setTextColor(
                    ContextCompat.getColor(context, R.color.error));
            holder.cardAlerta.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.stock_critico_bg));
        } else {
            holder.tvNivelAlerta.setText("⚠️ STOCK BAJO");
            holder.tvNivelAlerta.setTextColor(
                    ContextCompat.getColor(context, R.color.warning));
            holder.cardAlerta.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.stock_bajo_bg));
        }

        holder.btnRegistrarEntrada.setOnClickListener(v -> {
            if (listener != null) listener.onRegistrarEntrada(alerta);
        });
        holder.btnVerDetalles.setOnClickListener(v -> {
            if (listener != null) listener.onVerDetalles(alerta);
        });
    }

    @Override
    public int getItemCount() { return alertas.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardAlerta;
        TextView tvNombreProducto, tvSku, tvStockInfo, tvNivelAlerta;
        TextView btnRegistrarEntrada, btnVerDetalles;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardAlerta           = itemView.findViewById(R.id.cardAlerta);
            tvNombreProducto     = itemView.findViewById(R.id.tvNombreProducto);
            tvSku                = itemView.findViewById(R.id.tvSku);
            tvStockInfo          = itemView.findViewById(R.id.tvStockInfo);
            tvNivelAlerta        = itemView.findViewById(R.id.tvNivelAlerta);
            btnRegistrarEntrada  = itemView.findViewById(R.id.btnRegistrarEntrada);
            btnVerDetalles       = itemView.findViewById(R.id.btnVerDetalles);
        }
    }
}
