# Instrucciones de IA para MultiStock

## Idioma
**IMPORTANTE**: Todas las respuestas, comentarios de código, documentación y comunicaciones deben ser en **español**. Las respuestas siempre deben dirigirse al usuario en español.

## Descripción del Proyecto
MultiStock es una aplicación Android moderna que utiliza navegación basada en Fragments con Material Design 3. La aplicación sigue patrones de arquitectura Android contemporáneos con View Binding, Navigation Component y layouts edge-to-edge.

- **Lenguaje**: Java (objetivo 11), XML para layouts/recursos
- **SDK mínimo/objetivo**: API 24 / 36 | **SDK compilación**: 36
- **Sistema de construcción**: Gradle Kotlin DSL con catálogos de versiones
- **Módulo único**: `app/` solamente (sin módulos de características)

## Arquitectura

### Estructura de Dos Capas de Actividades
1. **[LoadingActivity](app/src/main/java/cruz/moises/multistock/LoadingActivity.java)** – Punto de entrada del iniciador (exportada en manifest)
   - Configuración mínima con layout EdgeToEdge y manejo de insets del sistema
   - Diseñada como pantalla de carga/inicialización

2. **[MainActivity](app/src/main/java/cruz/moises/multistock/MainActivity.java)** – Contenedor de navegación principal
   - Aloja NavHostFragment a través de [nav_graph.xml](app/src/main/res/navigation/nav_graph.xml)
   - Gestiona ActionBar, Toolbar y AppBarConfiguration
   - Plantilla de Botón de Acción Flotante (FAB) para acciones principales

### Navegación de Fragmentos
- **[FirstFragment](app/src/main/java/cruz/moises/multistock/FirstFragment.java)** / **[SecondFragment](app/src/main/java/cruz/moises/multistock/SecondFragment.java)** – Implementan patrón Fragment + binding
  - Navega mediante `NavHostFragment.findNavController().navigate(R.id.action_*)`
  - Siempre anular binding en `onDestroyView()` para evitar fugas de memoria
  - Acciones de navegación bidireccionales definidas en [nav_graph.xml](app/src/main/res/navigation/nav_graph.xml)

## Tecnologías y Patrones Clave

| Componente | Biblioteca | Versión | Uso |
|-----------|---------|---------|-------|
| Navegación | androidx.navigation | 2.9.6 | Navegación basada en Fragments + acciones |
| Material Design | com.google.android.material | 1.13.0 | Toolbar, AppBar, FAB, Snackbar |
| View Binding | androidx.appcompat | 1.7.1 | Referencias de vistas type-safe |
| Constraint Layout | androidx.constraintlayout | 2.2.1 | Contenedor de layout principal |
| Testing | JUnit 4 + Espresso | 4.13.2 + 3.7.0 | Pruebas unitarias e instrumentadas |

### Convención de View Binding
- Se genera automáticamente desde archivos de layout (ej: `activity_main.xml` → `ActivityMainBinding`)
- **Patrón**: `binding = XxxBinding.inflate(getLayoutInflater()); setContentView(binding.getRoot());`
- En fragmentos: anular binding a `null` en `onDestroyView()` para evitar mantener referencias

## Comandos de Construcción y Pruebas

```bash
# Pruebas (gradle wrapper en la raíz del proyecto)
./gradlew test                    # Pruebas unitarias
./gradlew connectedAndroidTest   # Pruebas instrumentadas

# Construcción
./gradlew build                   # Construcción completa
./gradlew assembleDebug           # APK de depuración
./gradlew assembleRelease         # APK de lanzamiento (reglas ProGuard en proguard-rules.pro)

# Limpiar
./gradlew clean build
```

## Convenciones Específicas del Proyecto

1. **Estructura de paquetes**: `cruz.moises.multistock.*` – Coincidir con el namespace existente
2. **Nombrado de recursos**:
   - Layouts: `activity_*.xml`, `fragment_*.xml`, `content_main.xml` (incluido), layouts organizados por contexto
   - Strings: [values/strings.xml](app/src/main/res/values/strings.xml) para localización
   - Dimensiones: [values/dimens.xml](app/src/main/res/values/dimens.xml) para espaciado/tamaño (puntos de quiebre responsivos en values-w600dp/, values-w1240dp/)

3. **Componentes Material**: Usar Material 3 (ej: `MaterialToolbar`, `FloatingActionButton`) no widgets legacy AppCompat para nuevas características

4. **Reglas del Manifest**:
   - Solo actividades exportadas en manifest (LoadingActivity = true, MainActivity = false)
   - Filtro de intención de lanzamiento solo en LoadingActivity
   - Herencia de tema desde [values/themes.xml](app/src/main/res/values/themes.xml) (variantes light/dark/land)

## Tareas Comunes de Desarrollo

- **Agregar nueva pantalla**: Crear Fragment + layout en res/layout/, agregar acción a [nav_graph.xml](app/src/main/res/navigation/nav_graph.xml), implementar patrón binding
- **Navegar entre pantallas**: Usar `NavHostFragment.findNavController(this).navigate(R.id.action_*)`
- **Estilos/Temas**: Modificar [values/themes.xml](app/src/main/res/values/themes.xml) y archivos variantes
- **Dimensiones/Espaciado**: Definir en [values/dimens.xml](app/src/main/res/values/dimens.xml), referenciar con `@dimen/*`

## Arquitectura de Datos

El proyecto utiliza una base de datos **relacional** (SQL) para gestionar inventario multi-empresa. Consultar [database-schema.md](database-schema.md) para:
- **Entidades principales**: Empresa, Sucursal, Producto, Stock, Movimiento, Usuario, Transferencia
- **Relaciones**: 1-a-N entre Empresa/Sucursal, Producto/Stock, Stock/Movimiento
- **Reglas de negocio**: Unicidad de SKU, alertas de stock mínimo, auditoría de movimientos
- **Tabla crítica**: `Stock` (cantidad disponible por producto/sucursal), `Movimiento` (historial de transacciones)

Cuando implementes funcionalidades, referencia el esquema para entender la estructura de datos esperada.

## Notas Importantes

- **Sin APIs externas integradas aún** – proyecto en etapa de plantilla/fundación, backend por definir
- **ProGuard**: Configurado pero minificación deshabilitada actualmente (`isMinifyEnabled = false`)
- **Layouts edge-to-edge**: Solo en LoadingActivity; aplicar a MainActivity/Fragments si se agrega contenido pantalla completa
- **Plantilla FAB**: En MainActivity con Snackbar placeholder – reemplazar con acción real
- **Base de datos**: Ver [database-schema.md](database-schema.md) para estructura y entidades disponibles
