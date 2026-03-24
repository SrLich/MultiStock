package cruz.moises.multistock.api;

import java.util.List;

import cruz.moises.multistock.DatosNegocioActivity;
import cruz.moises.multistock.models.ApiResponse;
import cruz.moises.multistock.models.AlertaStock;
import cruz.moises.multistock.models.Categoria;
import cruz.moises.multistock.models.CategoriaItem;
import cruz.moises.multistock.models.DashboardSummary;
import cruz.moises.multistock.models.LoginResponse;
import cruz.moises.multistock.models.MovimientoReciente;
import cruz.moises.multistock.models.Producto;
import cruz.moises.multistock.models.ProveedorItem;
import cruz.moises.multistock.models.ResumenFinanciero;
import cruz.moises.multistock.models.TopProducto;
import cruz.moises.multistock.models.VentaCategoria;
import cruz.moises.multistock.models.VentaDia;
import cruz.moises.multistock.models.EmpleadoItem;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Test endpoint
    @GET("Auth/test")
    Call<ApiResponse<Object>> test();

    // Login
    @POST("Auth/login")
    Call<ApiResponse<LoginResponse>> login(@Body LoginRequest body);

    // Register Owner
    @POST("Auth/register/owner")
    Call<ApiResponse<LoginResponse>> registerOwner(@Body RegisterOwnerRequest body);

    // Verify Code
    @POST("Auth/verify-code")
    Call<ApiResponse<VerifyCodeResponse>> verifyCode(@Body VerifyCodeRequest body);

    // Register Employee
    @POST("Auth/register/employee")
    Call<ApiResponse<LoginResponse>> registerEmployee(@Body RegisterEmployeeRequest body);

    // Forgot Password
    @POST("Auth/forgot-password")
    Call<ApiResponse<Object>> forgotPassword(@Body ForgotPasswordRequest body);

    // Reset Password
    @POST("Auth/reset-password")
    Call<ApiResponse<Object>> resetPassword(@Body ResetPasswordRequest body);


    // ══════════════════════════════════════════════════════════
    // DASHBOARD
    // ══════════════════════════════════════════════════════════
    @GET("Dashboard/summary")
    Call<ApiResponse<DashboardSummary>> getDashboardSummary(
            @Query("idNegocio") int idNegocio,
            @Query("isOwner")   boolean isOwner);

    @GET("Dashboard/movimientos-recientes")
    Call<ApiResponse<List<MovimientoReciente>>> getMovimientosRecientes(
            @Query("idNegocio") int idNegocio,
            @Query("idUsuario") int idUsuario,
            @Query("isOwner")   boolean isOwner,
            @Query("limit")     int limit);

    @GET("Dashboard/alertas-stock")
    Call<ApiResponse<List<AlertaStock>>> getAlertasStock(
            @Query("idNegocio") int idNegocio,
            @Query("limit")     int limit);

    @GET("Dashboard/mis-movimientos-hoy")
    Call<ApiResponse<MisMovimientosHoyResponse>> getMisMovimientosHoy(
            @Query("idNegocio") int idNegocio,
            @Query("idUsuario") int idUsuario);

    @GET("Empleados")
    Call<ApiResponse<List<EmpleadoItem>>> getEmpleados(@Query("idNegocio") int idNegocio);

    @DELETE("Empleados/{id}")
    Call<ApiResponse<Object>> eliminarEmpleado(
            @Path("id") int id, @Query("idNegocio") int idNegocio);
    // ══════════════════════════════════════════════════════════
    // PRODUCTOS
    // ══════════════════════════════════════════════════════════
    @GET("Productos")
    Call<ApiResponse<ProductosPageResponse>> getProductos(
            @Query("idNegocio")   int    idNegocio,
            @Query("busqueda")    String busqueda,
            @Query("estadoStock") String estadoStock,
            @Query("pagina")      int    pagina,
            @Query("porPagina")   int    porPagina);

    @GET("Productos/{id}")
    Call<ApiResponse<Producto>> getProductoById(
            @Path("id")         int id,
            @Query("idNegocio") int idNegocio);

    @POST("Productos")
    Call<ApiResponse<Producto>> createProducto(
            @Body               CreateProductoRequest body,
            @Query("idNegocio") int idNegocio);

    @PUT("Productos/{id}")
    Call<ApiResponse<Object>> updateProducto(
            @Path("id")         int id,
            @Body               UpdateProductoRequest body,
            @Query("idNegocio") int idNegocio);

    @DELETE("Productos/{id}")
    Call<ApiResponse<Object>> deleteProducto(
            @Path("id")         int id,
            @Query("idNegocio") int idNegocio);

    // Usado por AddProductActivity para el spinner de categorías
    @GET("Productos/categorias")
    Call<ApiResponse<List<Categoria>>> getCategorias(
            @Query("idNegocio") int idNegocio);


    // ══════════════════════════════════════════════════════════
    // CATEGORÍAS
    // ══════════════════════════════════════════════════════════

    // ← NUEVO: GET para CategoriasActivity (usa el nuevo controlador)
    @GET("Categorias")
    Call<ApiResponse<List<Categoria>>> getCategoriasAdmin(
            @Query("idNegocio") int idNegocio);

    @POST("Categorias")
    Call<ApiResponse<Categoria>> crearCategoria(
            @Query("idNegocio") int idNegocio,
            @Body               NombreRequest body);

    @PUT("Categorias/{id}")
    Call<ApiResponse<Object>> editarCategoria(
            @Path("id")         int id,
            @Query("idNegocio") int idNegocio,
            @Body               NombreRequest body);

    @DELETE("Categorias/{id}")
    Call<ApiResponse<Object>> eliminarCategoria(
            @Path("id")         int id,
            @Query("idNegocio") int idNegocio);


    // ══════════════════════════════════════════════════════════
    // PROVEEDORES
    // ══════════════════════════════════════════════════════════
    @GET("Proveedores")
    Call<ApiResponse<List<ProveedorItem>>> getProveedoresCatalogo(
            @Query("idNegocio") int idNegocio);

    @POST("Proveedores")
    Call<ApiResponse<ProveedorItem>> crearProveedor(
            @Query("idNegocio") int idNegocio,
            @Body               CreateProveedorRequest body);

    @PUT("Proveedores/{id}")
    Call<ApiResponse<Object>> editarProveedor(
            @Path("id")         int id,
            @Query("idNegocio") int idNegocio,
            @Body               CreateProveedorRequest body);

    @DELETE("Proveedores/{id}")
    Call<ApiResponse<Object>> eliminarProveedor(
            @Path("id")         int id,
            @Query("idNegocio") int idNegocio);


    // ══════════════════════════════════════════════════════════
    // MOVIMIENTOS
    // ══════════════════════════════════════════════════════════
    @POST("Movimientos/entrada")
    Call<ApiResponse<MovimientoResult>> registrarEntrada(
            @Body RegistrarEntradaRequest body,
            @Query("idNegocio") int idNegocio,
            @Query("idUsuario") int idUsuario);

    @POST("Movimientos/salida")
    Call<ApiResponse<MovimientoResult>> registrarSalida(
            @Body RegistrarSalidaRequest body,
            @Query("idNegocio") int idNegocio,
            @Query("idUsuario") int idUsuario);

    @GET("Movimientos/folio-preview")
    Call<ApiResponse<FolioResponse>> getFolioPreview(
            @Query("tipo") String tipo, @Query("idNegocio") int idNegocio);

    @GET("Movimientos/proveedores")
    Call<ApiResponse<List<ProveedorResponse>>> getProveedores(@Query("idNegocio") int idNegocio);

    @GET("Movimientos/stock-producto")
    Call<ApiResponse<Producto>> getStockProducto(
            @Query("idProducto") int idProducto, @Query("idNegocio") int idNegocio);

    @GET("Movimientos/historial")
    Call<ApiResponse<List<cruz.moises.multistock.models.MovimientoHistorial>>> getHistorialMovimientos(
            @Query("idNegocio") int    idNegocio,
            @Query("idUsuario") int    idUsuario,
            @Query("tipo")      String tipo,
            @Query("periodo")   String periodo,
            @Query("limit")     int    limit);

    @POST("Movimientos/{id}/anular")
    Call<ApiResponse<Object>> anularMovimiento(
            @Path("id")         int id,
            @Query("idNegocio") int idNegocio,
            @Body               AnularMovimientoRequest body);


    // ══════════════════════════════════════════════════════════
    // REPORTES
    // ══════════════════════════════════════════════════════════
    @GET("Reportes/resumen")
    Call<ApiResponse<ResumenFinanciero>> getResumenFinanciero(
            @Query("idNegocio") int idNegocio, @Query("periodo") String periodo);

    @GET("Reportes/ventas-por-dia")
    Call<ApiResponse<List<VentaDia>>> getVentasPorDia(
            @Query("idNegocio") int idNegocio, @Query("dias") int dias);

    @GET("Reportes/top-productos")
    Call<ApiResponse<List<TopProducto>>> getTopProductos(
            @Query("idNegocio") int idNegocio, @Query("periodo") String periodo,
            @Query("top") int top);

    @GET("Reportes/ventas-por-categoria")
    Call<ApiResponse<List<VentaCategoria>>> getVentasPorCategoria(
            @Query("idNegocio") int idNegocio, @Query("periodo") String periodo);

    @GET("Reportes/ventas")
    Call<ApiResponse<cruz.moises.multistock.models.ReporteVentas>> getReporteVentas(
            @Query("idNegocio") int    idNegocio,
            @Query("periodo")   String periodo);

    @GET("Reportes/compras")
    Call<ApiResponse<cruz.moises.multistock.models.ReporteCompras>> getReporteCompras(
            @Query("idNegocio") int    idNegocio,
            @Query("periodo")   String periodo);

    @GET("Reportes/ganancias")
    Call<ApiResponse<cruz.moises.multistock.models.ReporteGanancias>> getReporteGanancias(
            @Query("idNegocio") int    idNegocio,
            @Query("periodo")   String periodo);

    @GET("Reportes/inventario")
    Call<ApiResponse<cruz.moises.multistock.models.ReporteInventario>> getReporteInventario(
            @Query("idNegocio") int idNegocio);

    // ── USUARIOS / PERFIL ──────────────────────────────────────────────────────

    // PUT /api/Usuarios/{id}/perfil?idNegocio=1
    @PUT("Usuarios/{id}/perfil")
    Call<ApiResponse<Object>> actualizarPerfil(
            @Path("id")         int idUsuario,
            @Body               ActualizarPerfilRequest body,
            @Query("idNegocio") int idNegocio);

    // PUT /api/Usuarios/{id}/cambiar-contrasena?idNegocio=1
    @PUT("Usuarios/{id}/cambiar-contrasena")
    Call<ApiResponse<Object>> cambiarContrasena(
            @Path("id")         int idUsuario,
            @Body               CambiarContrasenaRequest body,
            @Query("idNegocio") int idNegocio);

    // PUT /api/Usuarios/negocios/{idNegocio}
    @PUT("Usuarios/negocios/{idNegocio}")
    Call<ApiResponse<Object>> actualizarNegocio(
            @Path("idNegocio")  int idNegocio,
            @Body               ActualizarNegocioRequest body);

    // GET /api/Usuarios/negocios/{idNegocio}  — obtener datos actuales del negocio
    @GET("Usuarios/negocios/{idNegocio}")
    Call<ApiResponse<DatosNegocioActivity.NegocioDetalleResponse>> getNegocio(
            @Path("idNegocio") int idNegocio);


    // ==================== REQUEST CLASSES ====================

    class LoginRequest {
        public String email;
        public String password;
        public LoginRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    class RegisterOwnerRequest {
        public String nombre;
        public String email;
        public String telefono;
        public String password;
        public String nombreNegocio;
        public String tipoNegocio;
        public String emailNegocio;
        public String telefonoNegocio;
        public String direccion;
        public String rfc;
    }

    class VerifyCodeRequest {
        public String codigoNegocio;
        public VerifyCodeRequest(String codigo) {
            this.codigoNegocio = codigo;
        }
    }

    class RegisterEmployeeRequest {
        public String codigoNegocio;
        public String nombre;
        public String email;
        public String telefono;
        public String password;
    }

    class ForgotPasswordRequest {
        public String email;
        public ForgotPasswordRequest(String email) {
            this.email = email;
        }
    }

    class ResetPasswordRequest {
        public String email;
        public String codigo;
        public String newPassword;
        public ResetPasswordRequest(String email, String codigo, String newPassword) {
            this.email = email;
            this.codigo = codigo;
            this.newPassword = newPassword;
        }
    }

    class CreateProductoRequest {
        public String nombre, descripcion, sku, marca, unidadMedida;
        public double precioCompra, precioVenta;
        public int    idCategoria, cantidadInicial, cantidadMinima;
    }

    class UpdateProductoRequest {
        public String nombre, descripcion, marca, unidadMedida;
        public double precioCompra, precioVenta;
        public int    idCategoria, cantidadMinima;
    }

    class RegistrarEntradaRequest {
        public int idProducto, idProveedor, cantidad;
        public double precioUnitario;
        public String fecha, hora, notas;
    }

    class RegistrarSalidaRequest {
        public int idProducto, cantidad;
        public double precioUnitario;
        public String fecha, hora, notas;
    }

    class NombreRequest {
        public String nombre;
        public NombreRequest(String n) { this.nombre = n; }
    }

    class CreateProveedorRequest {
        public String nombre, telefono, correo;
        public CreateProveedorRequest(String nombre, String telefono, String correo) {
            this.nombre   = nombre;
            this.telefono = telefono;
            this.correo   = correo;
        }
    }


    // ==================== RESPONSE CLASSES ====================

    class VerifyCodeResponse {
        public int idNegocio;
        public String nombre;
        public String tipo;
    }

    class MisMovimientosHoyResponse {
        public int count;
    }

    class ProductosPageResponse {
        public List<Producto> productos;
        public int total, pagina, porPagina;
    }

    class MovimientoResult {
        public int idMovimiento;
        public String folio, tipoMovimiento, nombreProducto, sku, fecha, hora;
        public int cantidad, stockAnterior, stockNuevo;
        public double precioUnitario, total;
    }

    class FolioResponse {
        public String folio;
    }

    class ProveedorResponse {
        public int idProveedor;
        public String nombre, telefono, correo;
    }

    class AnularMovimientoRequest {
        public String motivo;
        public AnularMovimientoRequest(String motivo) {
            this.motivo = motivo;
        }
    }

    class ActualizarPerfilRequest {
        public String nombre;
        public String email;
        public String telefono;
        public ActualizarPerfilRequest(String nombre, String email, String telefono) {
            this.nombre   = nombre;
            this.email    = email;
            this.telefono = telefono;
        }
    }

    class CambiarContrasenaRequest {
        public String email;
        public String contrasenaActual;
        public String nuevaContrasena;
        public CambiarContrasenaRequest(String email, String contrasenaActual, String nuevaContrasena) {
            this.email            = email;
            this.contrasenaActual = contrasenaActual;
            this.nuevaContrasena  = nuevaContrasena;
        }
    }

    class ActualizarNegocioRequest {
        public String nombre;
        public String email;
        public String telefono;
        public String direccion;
        public String rfc;
        public ActualizarNegocioRequest(String nombre, String email, String telefono,
                                        String direccion, String rfc) {
            this.nombre    = nombre;
            this.email     = email;
            this.telefono  = telefono;
            this.direccion = direccion;
            this.rfc       = rfc;
        }
    }

    class ForgotPasswordResponse {
        public String codigo;
    }
}