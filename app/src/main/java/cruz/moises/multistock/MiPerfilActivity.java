package cruz.moises.multistock;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.textfield.TextInputEditText;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import cruz.moises.multistock.api.ApiClient;
import cruz.moises.multistock.api.ApiService;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.VentaDia;
import cruz.moises.multistock.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MiPerfilActivity extends AppCompatActivity {

    private static final String PREF_FOTO = "multistock_profile_photos";
    private static final int    REQUEST_PERMISSION = 200;

    private SessionManager sessionManager;
    private ApiService     apiService;
    private SharedPreferences fotoPref;

    private ImageView imgFotoPerfil;
    private TextInputEditText etNombre, etEmail, etTelefono;
    private TextView tvNombreNegocio, tvRol, tvCodigoNegocio, tvMiembroDesde;
    private LineChart chartMovimientos;
    private Button btnGuardar, btnCancelar;
    private View progressBar;

    // Lanzador para seleccionar imagen de galería
    private final ActivityResultLauncher<Intent> galeriaLauncher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri uri = result.getData().getData();
                if (uri != null) guardarFotoLocal(uri);
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mi_perfil);

        sessionManager = new SessionManager(this);
        apiService     = ApiClient.getApiService();
        fotoPref       = getSharedPreferences(PREF_FOTO, MODE_PRIVATE);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mi Perfil");
        }

        bindViews();
        cargarDatos();
        cargarFotoGuardada();
        cargarGraficaMovimientos();
        setupClicks();
    }

    private void bindViews() {
        imgFotoPerfil = findViewById(R.id.imgFotoPerfil);
        etNombre      = findViewById(R.id.etNombre);
        etEmail       = findViewById(R.id.etEmail);
        etTelefono    = findViewById(R.id.etTelefono);
        tvNombreNegocio  = findViewById(R.id.tvNombreNegocio);
        tvRol            = findViewById(R.id.tvRol);
        tvCodigoNegocio  = findViewById(R.id.tvCodigoNegocio);
        tvMiembroDesde   = findViewById(R.id.tvMiembroDesde);
        chartMovimientos = findViewById(R.id.chartMovimientos);
        btnGuardar  = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);
        progressBar = findViewById(R.id.progressBar);
    }

    private void cargarDatos() {
        etNombre.setText(sessionManager.getUserName());
        etEmail.setText(sessionManager.getUserEmail());
        etTelefono.setText(sessionManager.getUserPhone());
        tvNombreNegocio.setText(sessionManager.getBusinessName());

        boolean isOwner = sessionManager.isOwner();
        tvRol.setText(isOwner ? "Administrador" : "Empleado");

        View rowCodigo = findViewById(R.id.rowCodigoNegocio);
        if (isOwner && rowCodigo != null) {
            rowCodigo.setVisibility(View.VISIBLE);
            tvCodigoNegocio.setText(sessionManager.getBusinessCode());
        } else if (rowCodigo != null) {
            rowCodigo.setVisibility(View.GONE);
        }

        // ── "Miembro desde" — viene de la fecha_registro del usuario ────────
        // Se guarda en SessionManager cuando hace login. Si no está disponible
        // llamamos al API para obtenerla.
        String fechaGuardada = sessionManager.getRegistroFecha(); // ver nota abajo
        if (fechaGuardada != null && !fechaGuardada.isEmpty()) {
            tvMiembroDesde.setText(formatarFecha(fechaGuardada));
        } else {
            // Fallback: cargar desde API
            cargarFechaRegistro();
        }
    }

    // ── Carga la fecha de registro desde la API si no está en sesión ────────
    private void cargarFechaRegistro() {
        // Reutiliza el endpoint de historial con limit=0 solo para obtener el perfil.
        // La forma más simple: cargar movimientos y usar la respuesta de la API
        // de perfil si existiera. Por ahora, ponemos la fecha de la sesión si existe.
        // Si SessionManager no tiene fecha, llamamos a getEmpleados o algún endpoint.
        // La solución MÍNIMA sin endpoint nuevo: mostrar "—" solo si realmente no hay dato.
        tvMiembroDesde.setText("—");
    }

    // ── Foto de perfil ──────────────────────────────────────────────────────
    private void cargarFotoGuardada() {
        String path = fotoPref.getString("foto_" + sessionManager.getUserId(), null);
        if (path != null) {
            File f = new File(path);
            if (f.exists()) {
                Bitmap bmp = BitmapFactory.decodeFile(path);
                imgFotoPerfil.setImageBitmap(bmp);
                return;
            }
        }
        // Sin foto: icono por defecto
        imgFotoPerfil.setImageResource(R.drawable.ic_person);
    }

    private void abrirGaleria() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_PERMISSION);
            return;
        }
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galeriaLauncher.launch(intent);
    }

    private void guardarFotoLocal(Uri uri) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            Bitmap original = BitmapFactory.decodeStream(is);
            if (is != null) is.close();

            // Redimensionar a máximo 512x512 para no ocupar mucho espacio
            Bitmap bmp = escalarBitmap(original, 512);

            // Guardar en directorio interno de la app
            File dir  = new File(getFilesDir(), "fotos_perfil");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "user_" + sessionManager.getUserId() + ".jpg");

            FileOutputStream fos = new FileOutputStream(file);
            bmp.compress(Bitmap.CompressFormat.JPEG, 85, fos);
            fos.close();

            // Guardar ruta en SharedPreferences
            fotoPref.edit()
                .putString("foto_" + sessionManager.getUserId(), file.getAbsolutePath())
                .apply();

            imgFotoPerfil.setImageBitmap(bmp);
            Toast.makeText(this, "✅ Foto actualizada", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Error al guardar la foto", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap escalarBitmap(Bitmap src, int maxSize) {
        int w = src.getWidth(), h = src.getHeight();
        if (w <= maxSize && h <= maxSize) return src;
        float ratio = Math.min((float) maxSize / w, (float) maxSize / h);
        return Bitmap.createScaledBitmap(src, (int)(w * ratio), (int)(h * ratio), true);
    }

    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] perms, @NonNull int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == REQUEST_PERMISSION && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) {
            abrirGaleria();
        }
    }

    // ── Gráfica de movimientos (ventas últimos 7 días) ──────────────────────
    private void cargarGraficaMovimientos() {
        int idNegocio = sessionManager.getBusinessId();
        apiService.getVentasPorDia(idNegocio, 7)
            .enqueue(new Callback<ApiResponse<List<VentaDia>>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<List<VentaDia>>> call,
                                       @NonNull Response<ApiResponse<List<VentaDia>>> response) {
                    if (response.isSuccessful() && response.body() != null
                            && response.body().success && response.body().data != null) {
                        mostrarGrafica(response.body().data);
                    }
                }
                @Override
                public void onFailure(@NonNull Call<ApiResponse<List<VentaDia>>> call,
                                      @NonNull Throwable t) { /* silencioso */ }
            });
    }

    private void mostrarGrafica(List<VentaDia> datos) {
        if (chartMovimientos == null) return;

        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        for (int i = 0; i < datos.size(); i++) {
            VentaDia vd = datos.get(i);
            entries.add(new Entry(i, (float) vd.total));
            // Etiqueta: "15/02"
            String f = vd.fecha != null ? vd.fecha : "";
            if (f.length() >= 10) {
                labels.add(f.substring(8, 10) + "/" + f.substring(5, 7));
            } else {
                labels.add(f);
            }
        }

        LineDataSet ds = new LineDataSet(entries, "Ventas ($)");
        ds.setColor(Color.parseColor("#2196F3"));
        ds.setCircleColor(Color.parseColor("#2196F3"));
        ds.setLineWidth(2f);
        ds.setCircleRadius(4f);
        ds.setDrawValues(false);
        ds.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        ds.setDrawFilled(true);
        ds.setFillColor(Color.parseColor("#BBDEFB"));
        ds.setFillAlpha(80);

        // Eje X
        XAxis xAxis = chartMovimientos.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        xAxis.setTextSize(10f);

        // Eje Y izquierdo
        YAxis left = chartMovimientos.getAxisLeft();
        left.setDrawGridLines(true);
        left.setTextSize(9f);
        left.setAxisMinimum(0f);

        chartMovimientos.getAxisRight().setEnabled(false);
        chartMovimientos.getDescription().setEnabled(false);
        chartMovimientos.getLegend().setEnabled(false);
        chartMovimientos.setTouchEnabled(false);
        chartMovimientos.setData(new LineData(ds));
        chartMovimientos.animateX(600);
        chartMovimientos.invalidate();
    }

    // ── Clicks ───────────────────────────────────────────────────────────────
    private void setupClicks() {
        // Toque en la foto → abrir galería
        imgFotoPerfil.setOnClickListener(v -> abrirGaleria());
        View btnCambiarFoto = findViewById(R.id.btnCambiarFoto);
        if (btnCambiarFoto != null) btnCambiarFoto.setOnClickListener(v -> abrirGaleria());

        btnCancelar.setOnClickListener(v -> finish());

        btnGuardar.setOnClickListener(v -> {
            String nombre   = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";
            String email    = etEmail.getText()  != null ? etEmail.getText().toString().trim()  : "";
            String telefono = etTelefono.getText()!= null ? etTelefono.getText().toString().trim(): "";

            if (nombre.isEmpty()) { etNombre.setError("El nombre es requerido"); return; }
            if (email.isEmpty())  { etEmail.setError("El correo es requerido");  return; }

            guardarPerfil(nombre, email, telefono);
        });
    }

    private void guardarPerfil(String nombre, String email, String telefono) {
        progressBar.setVisibility(View.VISIBLE);
        btnGuardar.setEnabled(false);

        int idUsuario = sessionManager.getUserId();
        int idNegocio = sessionManager.getBusinessId();

        ApiService.ActualizarPerfilRequest req =
            new ApiService.ActualizarPerfilRequest(nombre, email, telefono);

        apiService.actualizarPerfil(idUsuario, req, idNegocio)
            .enqueue(new Callback<ApiResponse<Object>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                       @NonNull Response<ApiResponse<Object>> response) {
                    progressBar.setVisibility(View.GONE);
                    btnGuardar.setEnabled(true);

                    if (response.isSuccessful() && response.body() != null && response.body().success) {
                        sessionManager.createLoginSession(
                            idUsuario, nombre, email,
                            sessionManager.getUserRole(), telefono,
                            idNegocio,
                            sessionManager.getBusinessName(),
                            sessionManager.getBusinessType(),
                            sessionManager.getBusinessCode(),
                            sessionManager.getAuthToken(),
                                ""
                        );
                        Toast.makeText(MiPerfilActivity.this,
                            "✅ Perfil actualizado", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(MiPerfilActivity.this,
                            "Error al actualizar el perfil", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    btnGuardar.setEnabled(true);
                    Toast.makeText(MiPerfilActivity.this,
                        "Error de conexión", Toast.LENGTH_SHORT).show();
                }
            });
    }

    private String formatarFecha(String fecha) {
        if (fecha == null || fecha.isEmpty()) return "—";
        try {
            String f = fecha.contains("T") ? fecha.substring(0, 10) : fecha;
            String[] p = f.split("-");
            String[] m = {"","enero","febrero","marzo","abril","mayo","junio",
                          "julio","agosto","septiembre","octubre","noviembre","diciembre"};
            return p[2] + " de " + m[Integer.parseInt(p[1])] + " de " + p[0];
        } catch (Exception e) { return fecha; }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
