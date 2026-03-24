package cruz.moises.multistock.fragments;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import cruz.moises.multistock.R;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.ItemCategoria;
import cruz.moises.multistock.models.ItemGananciaCategoria;
import cruz.moises.multistock.models.ItemProveedor;
import cruz.moises.multistock.models.ItemRentable;
import cruz.moises.multistock.models.ItemReporte;
import cruz.moises.multistock.models.ItemSinVentas;
import cruz.moises.multistock.models.ItemStock;
import cruz.moises.multistock.models.ReporteCompras;
import cruz.moises.multistock.models.ReporteGanancias;
import cruz.moises.multistock.models.ReporteInventario;
import cruz.moises.multistock.models.ReporteVentas;
import cruz.moises.multistock.models.ResumenFinanciero;
import cruz.moises.multistock.models.TopProducto;
import cruz.moises.multistock.models.VentaCategoria;
import cruz.moises.multistock.models.VentaDia;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportesFragment extends Fragment {

    private Spinner      spinnerPeriodo;
    private ProgressBar  progressReportes;
    private TextView     tvIngresos, tvEgresos, tvGanancia, tvMargen;
    private TextView     tvPctIngresos, tvPctEgresos, tvPctGanancia;
    private LinearLayout layoutGrafica;
    private TextView     tvGraficaVacia;
    private LinearLayout layoutTopProductos;
    private TextView     tvSinTopProductos;
    private LinearLayout layoutCategorias;

    private Button       btnReporteVentas, btnReporteCompras, btnReporteGanancias, btnReporteInventario;
    private LinearLayout layoutBotonesExportar;
    private Button       btnExportarPdf, btnExportarExcel;

    private LinearLayout layoutSeccionVentas;
    private TextView     tvVentasTotal, tvVentasTrans, tvVentasTicket, tvVentasUnidades;
    private LinearLayout layoutTopVentas, layoutCatVentas, layoutEmpleadoVentas;

    private LinearLayout layoutSeccionCompras;
    private TextView     tvComprasTotal, tvComprasNum, tvComprasPromedio, tvComprasUnidades;
    private LinearLayout layoutProveedores, layoutMasComprados;

    private LinearLayout layoutSeccionGanancias;
    private TextView     tvGananciasIngresos, tvGananciasCostos, tvGananciasNeta, tvGananciasMargen;
    private LinearLayout layoutRentables, layoutGananciasCat;

    private LinearLayout layoutSeccionInventario;
    private TextView     tvInvTotal, tvInvValor, tvInvNormal, tvInvBajo, tvInvCritico, tvInvSinStock;
    private LinearLayout layoutInvStockBajo, layoutInvRotacion, layoutInvSinVentas;

    private SessionManager  sessionManager;
    private ApiService       apiService;
    private int              idNegocio;
    private String           periodoActual = "mes";
    private String           tipoReporte   = "resumen";
    private String           negocioNombre = "";

    private ReporteVentas     datosVentas;
    private ReporteCompras    datosCompras;
    private ReporteGanancias  datosGanancias;
    private ReporteInventario datosInventario;

    private static final String[] PERIODOS_LABEL = {"Hoy","Esta semana","Este mes","Mes anterior","Trimestre"};
    private static final String[] PERIODOS_API   = {"hoy","semana","mes","mes_anterior","trimestre"};
    private final NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("es","MX"));

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reportes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new SessionManager(requireContext());
        apiService     = ApiClient.getApiService();
        idNegocio      = sessionManager.getBusinessId();
        negocioNombre  = sessionManager.getBusinessName() != null ? sessionManager.getBusinessName() : "MultiStock";
        bindViews(view);
        setupSpinnerPeriodo();
        setupBotonesReporte();
        setupBotonesExportar();
        cargarResumen();
    }

    private void bindViews(View v) {
        spinnerPeriodo     = v.findViewById(R.id.spinnerPeriodo);
        progressReportes   = v.findViewById(R.id.progressReportes);
        tvIngresos         = v.findViewById(R.id.tvIngresos);
        tvEgresos          = v.findViewById(R.id.tvEgresos);
        tvGanancia         = v.findViewById(R.id.tvGanancia);
        tvMargen           = v.findViewById(R.id.tvMargen);
        tvPctIngresos      = v.findViewById(R.id.tvPctIngresos);
        tvPctEgresos       = v.findViewById(R.id.tvPctEgresos);
        tvPctGanancia      = v.findViewById(R.id.tvPctGanancia);
        layoutGrafica      = v.findViewById(R.id.layoutGrafica);
        tvGraficaVacia     = v.findViewById(R.id.tvGraficaVacia);
        layoutTopProductos = v.findViewById(R.id.layoutTopProductos);
        tvSinTopProductos  = v.findViewById(R.id.tvSinTopProductos);
        layoutCategorias   = v.findViewById(R.id.layoutCategorias);
        btnReporteVentas     = v.findViewById(R.id.btnReporteVentas);
        btnReporteCompras    = v.findViewById(R.id.btnReporteCompras);
        btnReporteGanancias  = v.findViewById(R.id.btnReporteGanancias);
        btnReporteInventario = v.findViewById(R.id.btnReporteInventario);
        layoutBotonesExportar = v.findViewById(R.id.layoutBotonesExportar);
        btnExportarPdf   = v.findViewById(R.id.btnExportarPdf);
        btnExportarExcel = v.findViewById(R.id.btnExportarExcel);
        layoutSeccionVentas  = v.findViewById(R.id.layoutSeccionVentas);
        tvVentasTotal        = v.findViewById(R.id.tvVentasTotal);
        tvVentasTrans        = v.findViewById(R.id.tvVentasTrans);
        tvVentasTicket       = v.findViewById(R.id.tvVentasTicket);
        tvVentasUnidades     = v.findViewById(R.id.tvVentasUnidades);
        layoutTopVentas      = v.findViewById(R.id.layoutTopVentas);
        layoutCatVentas      = v.findViewById(R.id.layoutCatVentas);
        layoutEmpleadoVentas = v.findViewById(R.id.layoutEmpleadoVentas);
        layoutSeccionCompras = v.findViewById(R.id.layoutSeccionCompras);
        tvComprasTotal       = v.findViewById(R.id.tvComprasTotal);
        tvComprasNum         = v.findViewById(R.id.tvComprasNum);
        tvComprasPromedio    = v.findViewById(R.id.tvComprasPromedio);
        tvComprasUnidades    = v.findViewById(R.id.tvComprasUnidades);
        layoutProveedores    = v.findViewById(R.id.layoutProveedoresReporte);
        layoutMasComprados   = v.findViewById(R.id.layoutMasComprados);
        layoutSeccionGanancias = v.findViewById(R.id.layoutSeccionGanancias);
        tvGananciasIngresos    = v.findViewById(R.id.tvGananciasIngresos);
        tvGananciasCostos      = v.findViewById(R.id.tvGananciasCostos);
        tvGananciasNeta        = v.findViewById(R.id.tvGananciasNeta);
        tvGananciasMargen      = v.findViewById(R.id.tvGananciasMargen);
        layoutRentables        = v.findViewById(R.id.layoutRentables);
        layoutGananciasCat     = v.findViewById(R.id.layoutGananciasCat);
        layoutSeccionInventario = v.findViewById(R.id.layoutSeccionInventario);
        tvInvTotal    = v.findViewById(R.id.tvInvTotal);
        tvInvValor    = v.findViewById(R.id.tvInvValor);
        tvInvNormal   = v.findViewById(R.id.tvInvNormal);
        tvInvBajo     = v.findViewById(R.id.tvInvBajo);
        tvInvCritico  = v.findViewById(R.id.tvInvCritico);
        tvInvSinStock = v.findViewById(R.id.tvInvSinStock);
        layoutInvStockBajo  = v.findViewById(R.id.layoutInvStockBajo);
        layoutInvRotacion   = v.findViewById(R.id.layoutInvRotacion);
        layoutInvSinVentas  = v.findViewById(R.id.layoutInvSinVentas);
    }

    private void setupSpinnerPeriodo() {
        ArrayAdapter<String> a = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, PERIODOS_LABEL);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriodo.setAdapter(a);
        spinnerPeriodo.setSelection(2);
        spinnerPeriodo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { periodoActual = PERIODOS_API[pos]; cargarSegunTipo(); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    private void setupBotonesReporte() {
        btnReporteVentas.setOnClickListener(v -> cambiarTipo("ventas"));
        btnReporteCompras.setOnClickListener(v -> cambiarTipo("compras"));
        btnReporteGanancias.setOnClickListener(v -> cambiarTipo("ganancias"));
        btnReporteInventario.setOnClickListener(v -> cambiarTipo("inventario"));
    }

    private void cambiarTipo(String tipo) {
        tipoReporte = tipo;
        int cA = requireContext().getColor(R.color.primary);
        int cN = requireContext().getColor(android.R.color.white);
        int tA = requireContext().getColor(android.R.color.white);
        int tN = requireContext().getColor(R.color.primary);
        btnReporteVentas.setBackgroundTintList(android.content.res.ColorStateList.valueOf("ventas".equals(tipo) ? cA : cN));
        btnReporteCompras.setBackgroundTintList(android.content.res.ColorStateList.valueOf("compras".equals(tipo) ? cA : cN));
        btnReporteGanancias.setBackgroundTintList(android.content.res.ColorStateList.valueOf("ganancias".equals(tipo) ? cA : cN));
        btnReporteInventario.setBackgroundTintList(android.content.res.ColorStateList.valueOf("inventario".equals(tipo) ? cA : cN));
        btnReporteVentas.setTextColor("ventas".equals(tipo) ? tA : tN);
        btnReporteCompras.setTextColor("compras".equals(tipo) ? tA : tN);
        btnReporteGanancias.setTextColor("ganancias".equals(tipo) ? tA : tN);
        btnReporteInventario.setTextColor("inventario".equals(tipo) ? tA : tN);
        layoutBotonesExportar.setVisibility(View.GONE);
        cargarSegunTipo();
    }

    private void setupBotonesExportar() {
        btnExportarPdf.setOnClickListener(v -> exportarPdf());
        btnExportarExcel.setOnClickListener(v -> exportarCsv());
    }

    private void cargarSegunTipo() {
        ocultarSecciones();
        switch (tipoReporte) {
            case "ventas":     cargarReporteVentas();     break;
            case "compras":    cargarReporteCompras();    break;
            case "ganancias":  cargarReporteGanancias();  break;
            case "inventario": cargarReporteInventario(); break;
            default:
                progressReportes.setVisibility(View.VISIBLE);
                cargarResumen(); cargarVentasPorDia(); cargarTopProductos(); cargarCategorias();
                break;
        }
    }

    private void ocultarSecciones() {
        if (layoutSeccionVentas != null)     layoutSeccionVentas.setVisibility(View.GONE);
        if (layoutSeccionCompras != null)    layoutSeccionCompras.setVisibility(View.GONE);
        if (layoutSeccionGanancias != null)  layoutSeccionGanancias.setVisibility(View.GONE);
        if (layoutSeccionInventario != null) layoutSeccionInventario.setVisibility(View.GONE);
    }

    // ── Resumen original ──────────────────────────────────────────────────
    private void cargarResumen() {
        apiService.getResumenFinanciero(idNegocio, periodoActual).enqueue(new Callback<ApiResponse<ResumenFinanciero>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<ResumenFinanciero>> c, @NonNull Response<ApiResponse<ResumenFinanciero>> r) {
                if (!isAdded()) return;
                progressReportes.setVisibility(View.GONE);
                if (r.isSuccessful() && r.body() != null && r.body().success && r.body().data != null) actualizarResumenUI(r.body().data);
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<ResumenFinanciero>> c, @NonNull Throwable t) { if (!isAdded()) return; progressReportes.setVisibility(View.GONE); }
        });
    }
    private void actualizarResumenUI(ResumenFinanciero r) {
        tvIngresos.setText(fmt.format(r.ingresos)); tvEgresos.setText(fmt.format(r.egresos));
        tvGanancia.setText(fmt.format(r.ganancia)); tvMargen.setText(String.format(Locale.getDefault(),"%.1f%%",r.margen));
        setVar(tvPctIngresos,r.pctIngresos); setVar(tvPctEgresos,r.pctEgresos); setVar(tvPctGanancia,r.pctGanancia);
    }
    private void setVar(TextView tv, double p) {
        tv.setText(String.format(Locale.getDefault(),"%s%.1f%% vs período ant.", p>=0?"+":"", p));
        tv.setTextColor(p>=0 ? requireContext().getColor(R.color.success) : requireContext().getColor(R.color.error));
    }
    private void cargarVentasPorDia() {
        apiService.getVentasPorDia(idNegocio,7).enqueue(new Callback<ApiResponse<List<VentaDia>>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<List<VentaDia>>> c, @NonNull Response<ApiResponse<List<VentaDia>>> r) {
                if (!isAdded()) return;
                if (r.isSuccessful() && r.body()!=null && r.body().success && r.body().data!=null) dibujarGrafica(r.body().data);
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<VentaDia>>> c, @NonNull Throwable t) {}
        });
    }
    private void dibujarGrafica(List<VentaDia> datos) {
        layoutGrafica.removeAllViews();
        if (datos.isEmpty()) { tvGraficaVacia.setVisibility(View.VISIBLE); return; }
        tvGraficaVacia.setVisibility(View.GONE);
        double mx=1; for (VentaDia d:datos) if(d.total>mx) mx=d.total;
        int bw=(int)(getResources().getDisplayMetrics().density*36), mh=(int)(getResources().getDisplayMetrics().density*100);
        for (VentaDia dia:datos) {
            LinearLayout col=new LinearLayout(requireContext()); col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(android.view.Gravity.BOTTOM|android.view.Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f);
            cp.setMargins(4,0,4,0); col.setLayoutParams(cp);
            View b=new View(requireContext()); int h=dia.total>0?(int)(mh*dia.total/mx):4;
            b.setLayoutParams(new LinearLayout.LayoutParams(bw,h));
            b.setBackgroundColor(requireContext().getColor(R.color.primary));
            TextView lbl=new TextView(requireContext()); lbl.setTextSize(9);
            lbl.setTextColor(requireContext().getColor(R.color.text_secondary));
            lbl.setGravity(android.view.Gravity.CENTER);
            try { String[] p=dia.fecha.toString().split("-"); lbl.setText(p[2]+"/"+p[1]); } catch(Exception e){lbl.setText("---");}
            TextView mt=new TextView(requireContext()); mt.setTextSize(8);
            mt.setTextColor(requireContext().getColor(R.color.primary));
            mt.setGravity(android.view.Gravity.CENTER);
            mt.setText(dia.total>0?"$"+(int)(dia.total/1000)+"k":"");
            col.addView(mt); col.addView(b); col.addView(lbl); layoutGrafica.addView(col);
        }
    }
    private void cargarTopProductos() {
        apiService.getTopProductos(idNegocio,periodoActual,5).enqueue(new Callback<ApiResponse<List<TopProducto>>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<List<TopProducto>>> c, @NonNull Response<ApiResponse<List<TopProducto>>> r) {
                if (!isAdded()) return;
                if (r.isSuccessful() && r.body()!=null && r.body().success && r.body().data!=null) mostrarTop(r.body().data);
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<TopProducto>>> c, @NonNull Throwable t) {}
        });
    }
    private void mostrarTop(List<TopProducto> lista) {
        layoutTopProductos.removeAllViews();
        if (lista.isEmpty()) { tvSinTopProductos.setVisibility(View.VISIBLE); return; }
        tvSinTopProductos.setVisibility(View.GONE);
        for (int i=0;i<lista.size();i++) {
            TopProducto tp=lista.get(i);
            View item=LayoutInflater.from(requireContext()).inflate(R.layout.item_top_producto,layoutTopProductos,false);
            ((TextView)item.findViewById(R.id.tvPosicion)).setText(String.valueOf(i+1));
            ((TextView)item.findViewById(R.id.tvNombreTop)).setText(tp.nombreProducto);
            ((TextView)item.findViewById(R.id.tvUnidadesTop)).setText(tp.cantidadVendida+" uds  |  "+fmt.format(tp.totalVentas));
            View bf=item.findViewById(R.id.barraFill);
            LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)bf.getLayoutParams();
            lp.weight=(float)tp.porcentaje; bf.setLayoutParams(lp);
            ((TextView)item.findViewById(R.id.tvPorcentaje)).setText(String.format(Locale.getDefault(),"%.0f%%",tp.porcentaje));
            layoutTopProductos.addView(item);
        }
    }
    private void cargarCategorias() {
        apiService.getVentasPorCategoria(idNegocio,periodoActual).enqueue(new Callback<ApiResponse<List<VentaCategoria>>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<List<VentaCategoria>>> c, @NonNull Response<ApiResponse<List<VentaCategoria>>> r) {
                if (!isAdded()) return;
                if (r.isSuccessful() && r.body()!=null && r.body().success && r.body().data!=null) mostrarCats(r.body().data);
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<VentaCategoria>>> c, @NonNull Throwable t) {}
        });
    }
    private void mostrarCats(List<VentaCategoria> lista) {
        layoutCategorias.removeAllViews();
        for (VentaCategoria cat:lista) {
            TextView tv=new TextView(requireContext());
            tv.setText(cat.nombreCategoria+":  "+cat.cantidadVentas+" ventas  |  "+fmt.format(cat.totalVentas));
            tv.setTextSize(13); tv.setTextColor(requireContext().getColor(R.color.text_primary)); tv.setPadding(0,8,0,8);
            layoutCategorias.addView(tv);
            View div=new View(requireContext());
            div.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,1));
            div.setBackgroundColor(requireContext().getColor(R.color.divider));
            layoutCategorias.addView(div);
        }
    }

    // ── Reportes específicos ──────────────────────────────────────────────
    private void cargarReporteVentas() {
        progressReportes.setVisibility(View.VISIBLE);
        apiService.getReporteVentas(idNegocio,periodoActual).enqueue(new Callback<ApiResponse<ReporteVentas>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<ReporteVentas>> c, @NonNull Response<ApiResponse<ReporteVentas>> r) {
                if (!isAdded()) return; progressReportes.setVisibility(View.GONE);
                if (r.isSuccessful() && r.body()!=null && r.body().success && r.body().data!=null) {
                    datosVentas=r.body().data; mostrarVentas(datosVentas); layoutBotonesExportar.setVisibility(View.VISIBLE);
                } else Toast.makeText(requireContext(),"Sin datos de ventas para este período",Toast.LENGTH_SHORT).show();
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<ReporteVentas>> c, @NonNull Throwable t) {
                if (!isAdded()) return; progressReportes.setVisibility(View.GONE);
                Toast.makeText(requireContext(),"Error de conexión",Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void mostrarVentas(ReporteVentas r) {
        layoutSeccionVentas.setVisibility(View.VISIBLE);
        tvVentasTotal.setText(fmt.format(r.totalVentas));
        tvVentasTrans.setText(r.numTransacciones+" transacciones");
        tvVentasTicket.setText("Ticket promedio: "+fmt.format(r.ticketPromedio));
        tvVentasUnidades.setText(r.unidadesVendidas+" unidades vendidas");
        layoutTopVentas.removeAllViews();
        if (r.topProductos!=null) for (int i=0;i<r.topProductos.size();i++) { ItemReporte it=r.topProductos.get(i); addFila(layoutTopVentas,(i+1)+". "+it.nombreProducto,it.cantidadVendida+" uds  |  "+fmt.format(it.totalVentas)); }
        layoutCatVentas.removeAllViews();
        if (r.ventasPorCategoria!=null) for (ItemCategoria cat:r.ventasPorCategoria) addFila(layoutCatVentas,cat.nombreCategoria,cat.cantidadVentas+" ventas  |  "+fmt.format(cat.totalVentas));
        layoutEmpleadoVentas.removeAllViews();
        if (r.ventasPorEmpleado!=null) for (cruz.moises.multistock.models.ItemEmpleado e:r.ventasPorEmpleado) addFila(layoutEmpleadoVentas,e.nombreEmpleado,e.cantidadVentas+" ventas  |  "+fmt.format(e.totalVentas));
    }

    private void cargarReporteCompras() {
        progressReportes.setVisibility(View.VISIBLE);
        apiService.getReporteCompras(idNegocio,periodoActual).enqueue(new Callback<ApiResponse<ReporteCompras>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<ReporteCompras>> c, @NonNull Response<ApiResponse<ReporteCompras>> r) {
                if (!isAdded()) return; progressReportes.setVisibility(View.GONE);
                if (r.isSuccessful() && r.body()!=null && r.body().success && r.body().data!=null) {
                    datosCompras=r.body().data; mostrarCompras(datosCompras); layoutBotonesExportar.setVisibility(View.VISIBLE);
                } else Toast.makeText(requireContext(),"Sin datos de compras para este período",Toast.LENGTH_SHORT).show();
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<ReporteCompras>> c, @NonNull Throwable t) {
                if (!isAdded()) return; progressReportes.setVisibility(View.GONE);
                Toast.makeText(requireContext(),"Error de conexión",Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void mostrarCompras(ReporteCompras r) {
        layoutSeccionCompras.setVisibility(View.VISIBLE);
        tvComprasTotal.setText(fmt.format(r.totalInvertido));
        tvComprasNum.setText(r.numCompras+" compras");
        tvComprasPromedio.setText("Promedio: "+fmt.format(r.compraPromedio));
        tvComprasUnidades.setText(r.unidadesCompradas+" unidades compradas");
        layoutProveedores.removeAllViews();
        if (r.porProveedor!=null) for (ItemProveedor p:r.porProveedor) addFila(layoutProveedores,p.nombreProveedor,p.numCompras+" compras  |  "+fmt.format(p.totalComprado));
        layoutMasComprados.removeAllViews();
        if (r.masComprados!=null) for (int i=0;i<r.masComprados.size();i++) { ItemReporte it=r.masComprados.get(i); addFila(layoutMasComprados,(i+1)+". "+it.nombreProducto,it.cantidadVendida+" uds  |  "+fmt.format(it.totalVentas)); }
    }

    private void cargarReporteGanancias() {
        progressReportes.setVisibility(View.VISIBLE);
        apiService.getReporteGanancias(idNegocio,periodoActual).enqueue(new Callback<ApiResponse<ReporteGanancias>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<ReporteGanancias>> c, @NonNull Response<ApiResponse<ReporteGanancias>> r) {
                if (!isAdded()) return; progressReportes.setVisibility(View.GONE);
                if (r.isSuccessful() && r.body()!=null && r.body().success && r.body().data!=null) {
                    datosGanancias=r.body().data; mostrarGanancias(datosGanancias); layoutBotonesExportar.setVisibility(View.VISIBLE);
                } else Toast.makeText(requireContext(),"Sin datos de ganancias para este período",Toast.LENGTH_SHORT).show();
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<ReporteGanancias>> c, @NonNull Throwable t) {
                if (!isAdded()) return; progressReportes.setVisibility(View.GONE);
                Toast.makeText(requireContext(),"Error de conexión",Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void mostrarGanancias(ReporteGanancias r) {
        layoutSeccionGanancias.setVisibility(View.VISIBLE);
        tvGananciasIngresos.setText("Ingresos: "+fmt.format(r.ingresos));
        tvGananciasCostos.setText("Costos: "+fmt.format(r.costos));
        tvGananciasNeta.setText(fmt.format(r.ganancia));
        tvGananciasNeta.setTextColor(requireContext().getColor(r.ganancia>=0 ? R.color.success : R.color.error));
        tvGananciasMargen.setText(String.format(Locale.getDefault(),"Margen: %.1f%%",r.margenPct));
        layoutRentables.removeAllViews();
        if (r.masRentables!=null) for (int i=0;i<r.masRentables.size();i++) { ItemRentable it=r.masRentables.get(i); addFila(layoutRentables,(i+1)+". "+it.nombreProducto,fmt.format(it.ganancia)+String.format(Locale.getDefault()," (%.1f%%)",it.margenPct)); }
        layoutGananciasCat.removeAllViews();
        if (r.porCategoria!=null) for (ItemGananciaCategoria cat:r.porCategoria) addFila(layoutGananciasCat,cat.nombreCategoria,"Ventas: "+fmt.format(cat.totalVentas)+"  Ganancia: "+fmt.format(cat.ganancia));
    }

    private void cargarReporteInventario() {
        progressReportes.setVisibility(View.VISIBLE);
        apiService.getReporteInventario(idNegocio).enqueue(new Callback<ApiResponse<ReporteInventario>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<ReporteInventario>> c, @NonNull Response<ApiResponse<ReporteInventario>> r) {
                if (!isAdded()) return; progressReportes.setVisibility(View.GONE);
                if (r.isSuccessful() && r.body()!=null && r.body().success && r.body().data!=null) {
                    datosInventario=r.body().data; mostrarInventario(datosInventario); layoutBotonesExportar.setVisibility(View.VISIBLE);
                } else Toast.makeText(requireContext(),"Error al cargar inventario",Toast.LENGTH_SHORT).show();
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<ReporteInventario>> c, @NonNull Throwable t) {
                if (!isAdded()) return; progressReportes.setVisibility(View.GONE);
                Toast.makeText(requireContext(),"Error de conexión",Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void mostrarInventario(ReporteInventario r) {
        layoutSeccionInventario.setVisibility(View.VISIBLE);
        tvInvTotal.setText(r.totalProductos+" productos en inventario");
        tvInvValor.setText("Valor total: "+fmt.format(r.valorInventario));
        tvInvNormal.setText("✅ Normal: "+r.productosNormal); tvInvNormal.setTextColor(requireContext().getColor(R.color.success));
        tvInvBajo.setText("⚠️ Stock bajo: "+r.productosBajo); tvInvBajo.setTextColor(requireContext().getColor(R.color.warning));
        tvInvCritico.setText("🚨 Crítico: "+r.productosCritico); tvInvCritico.setTextColor(requireContext().getColor(R.color.error));
        tvInvSinStock.setText("❌ Sin stock: "+r.productosSinStock); tvInvSinStock.setTextColor(requireContext().getColor(R.color.error));
        layoutInvStockBajo.removeAllViews();
        if (r.stockBajo!=null) for (ItemStock s:r.stockBajo) { if ("normal".equals(s.estado)) continue; String e="sin_stock".equals(s.estado)?"❌":"critico".equals(s.estado)?"🚨":"⚠️"; addFila(layoutInvStockBajo,e+" "+s.nombreProducto,"Actual: "+s.cantidadActual+"  Mínimo: "+s.cantidadMinima); }
        layoutInvRotacion.removeAllViews();
        if (r.mayorRotacion!=null) for (int i=0;i<r.mayorRotacion.size();i++) { ItemReporte it=r.mayorRotacion.get(i); addFila(layoutInvRotacion,(i+1)+". "+it.nombreProducto,it.cantidadVendida+" ventas últimos 30 días"); }
        layoutInvSinVentas.removeAllViews();
        if (r.menorRotacion!=null) for (ItemSinVentas s:r.menorRotacion) addFila(layoutInvSinVentas,s.nombreProducto,s.ultimaVenta!=null?"Última venta: "+s.ultimaVenta:"Sin ventas registradas");
    }

    // ── Exportar PDF ──────────────────────────────────────────────────────
    private void exportarPdf() {
        String contenido = buildTextoReporte();
        if (contenido == null) { Toast.makeText(requireContext(),"No hay datos para exportar",Toast.LENGTH_SHORT).show(); return; }
        String fecha  = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String nombre = "Reporte_"+tipoReporte+"_"+fecha+".pdf";
        try {
            PdfDocument doc = new PdfDocument();
            int pw=595, ph=842, mg=40, pn=1;
            PdfDocument.PageInfo pi = new PdfDocument.PageInfo.Builder(pw,ph,pn).create();
            PdfDocument.Page page = doc.startPage(pi);
            Canvas cv = page.getCanvas();
            int y = mg+20;
            Paint hp=new Paint(); hp.setColor(Color.rgb(25,118,210)); hp.setTextSize(18); hp.setFakeBoldText(true);
            cv.drawText(negocioNombre,mg,y,hp); y+=24;
            Paint sp=new Paint(); sp.setColor(Color.GRAY); sp.setTextSize(10);
            cv.drawText("Reporte "+tipoReporte+" · "+periodoActual,mg,y,sp); y+=20;
            Paint lp=new Paint(); lp.setColor(Color.LTGRAY);
            cv.drawLine(mg,y,pw-mg,y,lp); y+=16;
            Paint pp=new Paint(); pp.setColor(Color.BLACK); pp.setTextSize(11);
            Paint bp=new Paint(); bp.setColor(Color.rgb(25,118,210)); bp.setTextSize(12); bp.setFakeBoldText(true);
            for (String ln:contenido.split("\n")) {
                if (y > ph-mg) { doc.finishPage(page); pn++; pi=new PdfDocument.PageInfo.Builder(pw,ph,pn).create(); page=doc.startPage(pi); cv=page.getCanvas(); y=mg; }
                if (ln.startsWith("===")) cv.drawText(ln.replace("===","").trim(),mg,y,bp);
                else cv.drawText(ln,mg,y,pp);
                y+=16;
            }
            doc.finishPage(page);
            OutputStream os = getOs(requireContext(),nombre,"application/pdf");
            if (os!=null) { doc.writeTo(os); os.close(); Toast.makeText(requireContext(),"✅ PDF guardado en Descargas:\n"+nombre,Toast.LENGTH_LONG).show(); }
            else Toast.makeText(requireContext(),"Error al guardar PDF",Toast.LENGTH_SHORT).show();
            doc.close();
        } catch (Exception e) { Toast.makeText(requireContext(),"Error PDF: "+e.getMessage(),Toast.LENGTH_SHORT).show(); }
    }

    // ── Exportar CSV ──────────────────────────────────────────────────────
    private void exportarCsv() {
        String csv = buildCsv();
        if (csv==null) { Toast.makeText(requireContext(),"No hay datos para exportar",Toast.LENGTH_SHORT).show(); return; }
        String fecha  = new SimpleDateFormat("yyyyMMdd_HHmmss",Locale.getDefault()).format(new Date());
        String nombre = "Reporte_"+tipoReporte+"_"+fecha+".csv";
        try {
            OutputStream os = getOs(requireContext(),nombre,"text/csv");
            if (os!=null) { os.write(('\uFEFF'+csv).getBytes("UTF-8")); os.close(); Toast.makeText(requireContext(),"✅ CSV guardado en Descargas:\n"+nombre+"\n(Ábrelo con Excel)",Toast.LENGTH_LONG).show(); }
            else Toast.makeText(requireContext(),"Error al guardar CSV",Toast.LENGTH_SHORT).show();
        } catch (Exception e) { Toast.makeText(requireContext(),"Error CSV: "+e.getMessage(),Toast.LENGTH_SHORT).show(); }
    }

    private OutputStream getOs(Context ctx, String nombre, String mime) throws IOException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues cv=new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME,nombre);
            cv.put(MediaStore.Downloads.MIME_TYPE,mime);
            cv.put(MediaStore.Downloads.IS_PENDING,1);
            Uri uri=ctx.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,cv);
            if (uri==null) return null;
            OutputStream os=ctx.getContentResolver().openOutputStream(uri);
            cv.clear(); cv.put(MediaStore.Downloads.IS_PENDING,0);
            ctx.getContentResolver().update(uri,cv,null,null);
            return os;
        } else {
            File folder=new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),"MultiStock");
            if (!folder.exists()) folder.mkdirs();
            return new FileOutputStream(new File(folder,nombre));
        }
    }

    private String buildTextoReporte() {
        StringBuilder sb=new StringBuilder();
        switch(tipoReporte) {
            case "ventas":
                if (datosVentas==null) return null;
                sb.append("=== REPORTE DE VENTAS\n");
                sb.append("Total: ").append(fmt.format(datosVentas.totalVentas)).append("\n");
                sb.append("Transacciones: ").append(datosVentas.numTransacciones).append("\n");
                sb.append("Ticket promedio: ").append(fmt.format(datosVentas.ticketPromedio)).append("\n");
                sb.append("Unidades vendidas: ").append(datosVentas.unidadesVendidas).append("\n\n");
                sb.append("=== TOP PRODUCTOS\n");
                if (datosVentas.topProductos!=null) for (int i=0;i<datosVentas.topProductos.size();i++) { ItemReporte it=datosVentas.topProductos.get(i); sb.append((i+1)).append(". ").append(it.nombreProducto).append("  ").append(it.cantidadVendida).append(" uds  ").append(fmt.format(it.totalVentas)).append("\n"); }
                sb.append("\n=== POR EMPLEADO\n");
                if (datosVentas.ventasPorEmpleado!=null) for (cruz.moises.multistock.models.ItemEmpleado e:datosVentas.ventasPorEmpleado) sb.append(e.nombreEmpleado).append(": ").append(e.cantidadVentas).append(" ventas  ").append(fmt.format(e.totalVentas)).append("\n");
                break;
            case "compras":
                if (datosCompras==null) return null;
                sb.append("=== REPORTE DE COMPRAS\n");
                sb.append("Total invertido: ").append(fmt.format(datosCompras.totalInvertido)).append("\n");
                sb.append("Compras: ").append(datosCompras.numCompras).append("\n");
                sb.append("Promedio: ").append(fmt.format(datosCompras.compraPromedio)).append("\n");
                sb.append("Unidades: ").append(datosCompras.unidadesCompradas).append("\n\n");
                sb.append("=== POR PROVEEDOR\n");
                if (datosCompras.porProveedor!=null) for (ItemProveedor p:datosCompras.porProveedor) sb.append(p.nombreProveedor).append(": ").append(p.numCompras).append(" compras  ").append(fmt.format(p.totalComprado)).append("\n");
                break;
            case "ganancias":
                if (datosGanancias==null) return null;
                sb.append("=== REPORTE DE GANANCIAS\n");
                sb.append("Ingresos: ").append(fmt.format(datosGanancias.ingresos)).append("\n");
                sb.append("Costos: ").append(fmt.format(datosGanancias.costos)).append("\n");
                sb.append("Ganancia neta: ").append(fmt.format(datosGanancias.ganancia)).append("\n");
                sb.append(String.format(Locale.getDefault(),"Margen: %.1f%%\n\n",datosGanancias.margenPct));
                sb.append("=== MÁS RENTABLES\n");
                if (datosGanancias.masRentables!=null) for (int i=0;i<datosGanancias.masRentables.size();i++) { ItemRentable it=datosGanancias.masRentables.get(i); sb.append((i+1)).append(". ").append(it.nombreProducto).append("  ").append(fmt.format(it.ganancia)).append(String.format(Locale.getDefault()," (%.1f%%)\n",it.margenPct)); }
                break;
            case "inventario":
                if (datosInventario==null) return null;
                sb.append("=== REPORTE DE INVENTARIO\n");
                sb.append("Productos: ").append(datosInventario.totalProductos).append("\n");
                sb.append("Valor: ").append(fmt.format(datosInventario.valorInventario)).append("\n");
                sb.append("Normal: ").append(datosInventario.productosNormal).append("  Bajo: ").append(datosInventario.productosBajo).append("  Crítico: ").append(datosInventario.productosCritico).append("  Sin stock: ").append(datosInventario.productosSinStock).append("\n\n");
                sb.append("=== STOCK BAJO/CRÍTICO\n");
                if (datosInventario.stockBajo!=null) for (ItemStock s:datosInventario.stockBajo) if (!"normal".equals(s.estado)) sb.append(s.nombreProducto).append(": actual=").append(s.cantidadActual).append(" mín=").append(s.cantidadMinima).append("\n");
                break;
            default: return null;
        }
        return sb.toString();
    }

    private String buildCsv() {
        StringBuilder sb=new StringBuilder();
        switch(tipoReporte) {
            case "ventas":
                if (datosVentas==null) return null;
                sb.append("REPORTE DE VENTAS\nTotal ventas,Transacciones,Ticket promedio,Unidades\n");
                sb.append(datosVentas.totalVentas).append(",").append(datosVentas.numTransacciones).append(",").append(datosVentas.ticketPromedio).append(",").append(datosVentas.unidadesVendidas).append("\n\n");
                sb.append("TOP PRODUCTOS\nProducto,Cantidad,Total ventas\n");
                if (datosVentas.topProductos!=null) for (ItemReporte it:datosVentas.topProductos) sb.append(it.nombreProducto).append(",").append(it.cantidadVendida).append(",").append(it.totalVentas).append("\n");
                sb.append("\nPOR EMPLEADO\nEmpleado,Ventas,Total\n");
                if (datosVentas.ventasPorEmpleado!=null) for (cruz.moises.multistock.models.ItemEmpleado e:datosVentas.ventasPorEmpleado) sb.append(e.nombreEmpleado).append(",").append(e.cantidadVentas).append(",").append(e.totalVentas).append("\n");
                break;
            case "compras":
                if (datosCompras==null) return null;
                sb.append("REPORTE DE COMPRAS\nTotal invertido,Num compras,Promedio,Unidades\n");
                sb.append(datosCompras.totalInvertido).append(",").append(datosCompras.numCompras).append(",").append(datosCompras.compraPromedio).append(",").append(datosCompras.unidadesCompradas).append("\n\n");
                sb.append("POR PROVEEDOR\nProveedor,Compras,Total\n");
                if (datosCompras.porProveedor!=null) for (ItemProveedor p:datosCompras.porProveedor) sb.append(p.nombreProveedor).append(",").append(p.numCompras).append(",").append(p.totalComprado).append("\n");
                break;
            case "ganancias":
                if (datosGanancias==null) return null;
                sb.append("REPORTE DE GANANCIAS\nIngresos,Costos,Ganancia neta,Margen %\n");
                sb.append(datosGanancias.ingresos).append(",").append(datosGanancias.costos).append(",").append(datosGanancias.ganancia).append(",").append(String.format(Locale.getDefault(),"%.2f",datosGanancias.margenPct)).append("\n\n");
                sb.append("PRODUCTOS MÁS RENTABLES\nProducto,Ventas,Costo,Ganancia,Margen %\n");
                if (datosGanancias.masRentables!=null) for (ItemRentable it:datosGanancias.masRentables) sb.append(it.nombreProducto).append(",").append(it.totalVentas).append(",").append(it.costoTotal).append(",").append(it.ganancia).append(",").append(String.format(Locale.getDefault(),"%.2f",it.margenPct)).append("\n");
                break;
            case "inventario":
                if (datosInventario==null) return null;
                sb.append("REPORTE DE INVENTARIO\nTotal productos,Valor inventario,Normal,Bajo,Crítico,Sin stock\n");
                sb.append(datosInventario.totalProductos).append(",").append(datosInventario.valorInventario).append(",").append(datosInventario.productosNormal).append(",").append(datosInventario.productosBajo).append(",").append(datosInventario.productosCritico).append(",").append(datosInventario.productosSinStock).append("\n\n");
                sb.append("PRODUCTOS CON STOCK BAJO\nProducto,SKU,Actual,Mínimo,Estado\n");
                if (datosInventario.stockBajo!=null) for (ItemStock s:datosInventario.stockBajo) if (!"normal".equals(s.estado)) sb.append(s.nombreProducto).append(",").append(s.sku).append(",").append(s.cantidadActual).append(",").append(s.cantidadMinima).append(",").append(s.estado).append("\n");
                break;
            default: return null;
        }
        return sb.toString();
    }

    private void addFila(LinearLayout parent, String titulo, String detalle) {
        LinearLayout f=new LinearLayout(requireContext()); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(0,8,0,8);
        TextView t=new TextView(requireContext()); t.setText(titulo); t.setTextSize(13); t.setTextColor(requireContext().getColor(R.color.text_primary)); t.setTypeface(null,android.graphics.Typeface.BOLD);
        TextView d=new TextView(requireContext()); d.setText(detalle); d.setTextSize(12); d.setTextColor(requireContext().getColor(R.color.text_secondary));
        f.addView(t); f.addView(d);
        View div=new View(requireContext()); div.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,1)); div.setBackgroundColor(requireContext().getColor(R.color.divider));
        parent.addView(f); parent.addView(div);
    }
}
