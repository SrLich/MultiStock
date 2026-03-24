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
import cruz.moises.multistock.models.MovimientoReciente;

public class MovimientosAdapter extends RecyclerView.Adapter<MovimientosAdapter.ViewHolder> {

    private final List<MovimientoReciente> movimientos;
    private final Context context;
    private final boolean isOwner;
    private OnMovimientoClickListener listener;

    public interface OnMovimientoClickListener {
        void onMovimientoClick(MovimientoReciente movimiento);
    }

    public MovimientosAdapter(Context context, List<MovimientoReciente> movimientos,
                               boolean isOwner) {
        this.context     = context;
        this.movimientos = movimientos;
        this.isOwner     = isOwner;
    }

    public void setOnMovimientoClickListener(OnMovimientoClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_movimiento_reciente, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MovimientoReciente mov = movimientos.get(position);

        // Ícono y color según tipo
        if (mov.esEntrada()) {
            holder.tvTipoIcono.setText("📥");
            holder.tvTipo.setText("Compra");
            holder.tvTipo.setTextColor(ContextCompat.getColor(context, R.color.success));
        } else {
            holder.tvTipoIcono.setText("📤");
            holder.tvTipo.setText("Venta");
            holder.tvTipo.setTextColor(ContextCompat.getColor(context, R.color.primary));
        }

        holder.tvFolio.setText(mov.folio);
        holder.tvProducto.setText(mov.nombreProducto + " (" + mov.cantidad + " unid.)");

        // Formatear hora (viene como "HH:mm:ss" → mostrar "HH:mm")
        String hora = mov.hora != null && mov.hora.length() >= 5
                ? mov.hora.substring(0, 5) : "";
        holder.tvHora.setText(hora);

        // Solo dueño ve montos
        if (isOwner) {
            NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
            holder.tvTotal.setVisibility(View.VISIBLE);
            holder.tvTotal.setText(fmt.format(mov.total));
        } else {
            holder.tvTotal.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onMovimientoClick(mov);
        });
    }

    @Override
    public int getItemCount() { return movimientos.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTipoIcono, tvTipo, tvFolio, tvProducto, tvHora, tvTotal;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTipoIcono = itemView.findViewById(R.id.tvTipoIcono);
            tvTipo      = itemView.findViewById(R.id.tvTipo);
            tvFolio     = itemView.findViewById(R.id.tvFolio);
            tvProducto  = itemView.findViewById(R.id.tvProducto);
            tvHora      = itemView.findViewById(R.id.tvHora);
            tvTotal     = itemView.findViewById(R.id.tvTotal);
        }
    }
}
