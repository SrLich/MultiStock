package cruz.moises.multistock.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import cruz.moises.multistock.R;
import cruz.moises.multistock.CategoriasActivity;
import cruz.moises.multistock.EmpleadosActivity;
import cruz.moises.multistock.ProveedoresActivity;
import cruz.moises.multistock.MiPerfilActivity;
import cruz.moises.multistock.CambiarContrasenaActivity;
import cruz.moises.multistock.DatosNegocioActivity;
import cruz.moises.multistock.StartActivity;
import cruz.moises.multistock.utils.SessionManager;

public class ConfigFragment extends Fragment {

    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_config, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new SessionManager(requireContext());

        boolean isOwner = sessionManager.isOwner();

        // ── Secciones visibles solo para dueño ──────────────────────────────
        View sectionGestionUsuarios = view.findViewById(R.id.sectionGestionUsuarios);
        View sectionGestionProductos = view.findViewById(R.id.sectionGestionProductos);
        View cardDatosNegocio = view.findViewById(R.id.cardDatosNegocio);
        View cardEmpleados = view.findViewById(R.id.cardEmpleados);
        View cardCodigoNegocio = view.findViewById(R.id.cardCodigoNegocio);
        View cardCategorias = view.findViewById(R.id.cardCategorias);
        View cardProveedores = view.findViewById(R.id.cardProveedores);

        // Solo dueño ve estas secciones
        if (isOwner) {
            sectionGestionUsuarios.setVisibility(View.VISIBLE);
            sectionGestionProductos.setVisibility(View.VISIBLE);
            cardDatosNegocio.setVisibility(View.VISIBLE);
            cardEmpleados.setVisibility(View.VISIBLE);
            cardCodigoNegocio.setVisibility(View.VISIBLE);
            cardCategorias.setVisibility(View.VISIBLE);
            cardProveedores.setVisibility(View.VISIBLE);
        } else {
            sectionGestionUsuarios.setVisibility(View.GONE);
            sectionGestionProductos.setVisibility(View.GONE);
            cardDatosNegocio.setVisibility(View.GONE);
            cardEmpleados.setVisibility(View.GONE);
            cardCodigoNegocio.setVisibility(View.GONE);
            cardCategorias.setVisibility(View.GONE);
            cardProveedores.setVisibility(View.GONE);
        }

        // Empleado: ver info del negocio (solo lectura)
        View cardInfoNegocioEmpleado = view.findViewById(R.id.cardInfoNegocioEmpleado);
        if (!isOwner) {
            cardInfoNegocioEmpleado.setVisibility(View.VISIBLE);
        } else {
            cardInfoNegocioEmpleado.setVisibility(View.GONE);
        }

        // ── Código del negocio (mostrar debajo del card) ───────────────────
        if (isOwner) {
            TextView tvCodigoNegocio = view.findViewById(R.id.tvCodigoNegocioValor);
            if (tvCodigoNegocio != null) {
                tvCodigoNegocio.setText(sessionManager.getBusinessCode());
            }
        }

        // ── Nombre del negocio (sección negocio para empleado) ─────────────
        TextView tvNombreNegocioEmpleado = view.findViewById(R.id.tvNombreNegocioEmpleado);
        if (tvNombreNegocioEmpleado != null) {
            tvNombreNegocioEmpleado.setText(sessionManager.getBusinessName());
        }

        setupClicks(view, isOwner);
    }

    private void setupClicks(View view, boolean isOwner) {
        // ── Perfil y Cuenta ─────────────────────────────────────────────────
        view.findViewById(R.id.cardMiPerfil).setOnClickListener(v ->
            startActivity(new Intent(requireContext(), MiPerfilActivity.class)));

        view.findViewById(R.id.cardCambiarContrasena).setOnClickListener(v ->
            startActivity(new Intent(requireContext(), CambiarContrasenaActivity.class)));

        if (isOwner) {
            view.findViewById(R.id.cardDatosNegocio).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), DatosNegocioActivity.class)));

            // ── Gestión de usuarios ──────────────────────────────────────────
            view.findViewById(R.id.cardEmpleados).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), EmpleadosActivity.class)));

            view.findViewById(R.id.cardCodigoNegocio).setOnClickListener(v ->
                mostrarCodigoNegocio());

            // ── Gestión de productos ─────────────────────────────────────────
            view.findViewById(R.id.cardCategorias).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CategoriasActivity.class)));

            view.findViewById(R.id.cardProveedores).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ProveedoresActivity.class)));
        } else {
            view.findViewById(R.id.cardInfoNegocioEmpleado).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), DatosNegocioActivity.class)));
        }

        // ── Información ──────────────────────────────────────────────────────
        view.findViewById(R.id.cardAcercaDe).setOnClickListener(v ->
            mostrarAcercaDe());

        view.findViewById(R.id.cardAyuda).setOnClickListener(v ->
            mostrarAyuda());

        view.findViewById(R.id.cardTerminos).setOnClickListener(v ->
            mostrarInfo("Términos y Condiciones",
                "Al usar MultiStock aceptas que el uso es bajo tu propia responsabilidad.\n\n" +
                "© 2026 MultiStock. Todos los derechos reservados."));

        view.findViewById(R.id.cardPrivacidad).setOnClickListener(v ->
            mostrarInfo("Política de Privacidad",
                "MultiStock protege tu información personal y no la comparte con terceros sin tu consentimiento.\n\n" +
                "Para más información: soporte@multistock.mx"));

        // ── Cerrar sesión ────────────────────────────────────────────────────
        view.findViewById(R.id.cardCerrarSesion).setOnClickListener(v ->
            confirmarCierreSesion());
    }

    private void mostrarCodigoNegocio() {
        String codigo = sessionManager.getBusinessCode();
        new AlertDialog.Builder(requireContext())
            .setTitle("🔑 Código del Negocio")
            .setMessage("Comparte este código con tus empleados para que puedan unirse:\n\n" + codigo + "\n\nEl empleado debe:\n1. Descargar MultiStock\n2. Seleccionar \"Soy Empleado\"\n3. Ingresar este código")
            .setPositiveButton("📋 Copiar", (d, w) -> {
                android.content.ClipboardManager cb =
                    (android.content.ClipboardManager) requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                cb.setPrimaryClip(android.content.ClipData.newPlainText("Código", codigo));
                android.widget.Toast.makeText(requireContext(), "✅ Código copiado", android.widget.Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cerrar", null)
            .show();
    }

    private void mostrarAcercaDe() {
        new AlertDialog.Builder(requireContext())
            .setTitle("ℹ️ Acerca de MultiStock")
            .setMessage("📦 MultiStock\nSistema de Gestión de Inventario\npara Microempresas Mexicanas\n\n" +
                "Versión: 2.0.1\n" +
                "Compatibilidad: Android 8.0+\n" +
                "Base de datos: MySQL 8.0\n" +
                "API: .NET 8\n\n" +
                "📧 soporte@multistock.mx\n" +
                "🌐 www.multistock.mx\n\n" +
                "© 2026 MultiStock. Todos los derechos reservados.")
            .setPositiveButton("Cerrar", null)
            .show();
    }

    private void mostrarAyuda() {
        new AlertDialog.Builder(requireContext())
            .setTitle("❓ Ayuda y Soporte")
            .setMessage("¿Necesitas ayuda?\n\n" +
                "📧 Correo: soporte@multistock.mx\n" +
                "Tiempo de respuesta: 24-48 horas\n\n" +
                "📞 WhatsApp: +52 55 1234 5678\n\n" +
                "Horario de atención:\nLunes a Viernes 9:00 - 18:00 hrs")
            .setPositiveButton("Cerrar", null)
            .show();
    }

    private void mostrarInfo(String titulo, String mensaje) {
        new AlertDialog.Builder(requireContext())
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton("Cerrar", null)
            .show();
    }

    private void confirmarCierreSesion() {
        new AlertDialog.Builder(requireContext())
            .setTitle("🚪 Cerrar Sesión")
            .setMessage("¿Estás seguro de que deseas cerrar sesión?\n\nTendrás que iniciar sesión nuevamente para acceder al sistema.")
            .setPositiveButton("Sí, salir", (d, w) -> {
                sessionManager.logout();
                startActivity(new Intent(requireContext(), StartActivity.class)
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                requireActivity().finish();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }
}
