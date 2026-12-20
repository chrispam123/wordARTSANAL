# wordARTESANAL

Procesador de textos artesanal para Windows construido con **Kotlin**, **Compose Desktop** y **Skia / OpenGL**. Diseñado como una mesa de trabajo física con hojas pautadas, tipografía de autor, modo Zen con orbe 3D en shader y salida editorial A4 lista para imprimir o exportar a PDF.

---

## Características principales

- **3 Mundos Artísticos completos** (mesa de trabajo, papel, barra superior y panel tipográfico cambian de material en conjunto):
  1. **Taller Ferroviario:** cartulina manila tostada, ocre ámbar, sello lacre carmín y mesa de lino crudo.
  2. **Sastrería Satén Coral:** mesa terciopelo carbón noche, billete satén coral vivo y tinta noche.
  3. **Tránsito Europeo:** billete azul cobalto ultramar, sellos amarillo sol y carmín, y mesa postal.
- **Barra Ticket superior (`TicketTopBar`):** controles de archivo (Nuevo, Abrir, Guardar `.art`), Deshacer / Rehacer, acceso directo a **Orden de Imprenta**, estado de guardado en sello visual y ventana sin marco con controles propios.
- **Panel Tipográfico Cubista (`PicassoTypographyPanel`):**
  - **13 tipografías integradas** en 6 categorías: *Literatura & Clásica* (`EB Garamond`, `Lora`), *Modernismo & Estructura* (`Inter`, `Bauhaus`), *Máquina de Escribir* (`Courier Prime`, `Olivetti Neue`, `Olivetti Studio 21`, `Adler Typewriter`), *Monumental & Epigráfica* (`Trajan Pro`), *Vanguardias Históricas* (`Peignot`, `Behrens Schrift`) y *Atmósfera & Display* (`Ukiyo Mind`, `Lunatix`).
  - Formato por selección (`Negrita`, `Cursiva`, `Subrayado`), tamaños tipográficos, alineación (`Izquierda`, `Centro`, `Derecha`) y muestras de pigmento de tinta.
- **Orbe 3D flotante en SkSL (`FloatingOrbShader`):**
  - **1 clic:** oculta las barras de herramientas para escribir sin distracciones (modo Zen).
  - **Doble clic:** vuelve a mostrar las barras.
  - **Clic mantenido:** pasa a modo *gota dormida* discreta (otro clic lo reactiva).
- **Menú contextual artesanal:** clic derecho sobre el papel para **Cortar**, **Copiar**, **Pegar** y **Seleccionar todo**.
- **Orden de Imprenta propia (`ArtesanalPrintDialog`) y PDF A4:** papel blanco editorial limpio con vista previa (*lupa*), selección de impresora (incluyendo *Microsoft Print to PDF*), rango de páginas, número de copias y control de numeración al pie.
- **Formato nativo `.art`:** guardado estructurado en JSON conservando párrafos, alineación, fuentes y estilos por rango.
- **Soporte nativo de teclado:** entrada fluida en español e inglés (tildes, `AltGr` y combinaciones `Fn`).

---

## Atajos de teclado

| Atajo | Acción |
| --- | --- |
| `Ctrl + N` | Nuevo documento |
| `Ctrl + O` | Abrir archivo `.art` |
| `Ctrl + S` | Guardar documento |
| `Ctrl + Z` | Deshacer |
| `Ctrl + Y` / `Ctrl + Shift + Z` | Rehacer |
| `Ctrl + B` | Negrita |
| `Ctrl + I` | Cursiva |
| `Ctrl + U` | Subrayado |
| `Ctrl + C` / `Ctrl + X` / `Ctrl + V` | Copiar / Cortar / Pegar |
| `Ctrl + A` | Seleccionar todo |
| `Esc` | Cerrar menú contextual o diálogo abierto |

---

## Arquitectura del proyecto

```text
src/main/kotlin/com/artesanal/word/
├── Main.kt                  # Ventana sin marco, controles de ventana y arranque OpenGL
├── core/
│   ├── model/               # Document, Paragraph, TextRun, Style, TextPosition, ArtesanalFont
│   ├── command/             # EditorState, EditorHistory y comandos Undo/Redo
│   └── layout/              # PageLayoutEngine (paginación sobre papel físico)
├── io/                      # ArtDocumentStorage (.art), EditorialPageRenderer, DocumentPrinter, DocumentPdfExporter
└── ui/
    ├── editor/              # EditorScreen (flujo principal de escritura y atajos)
    ├── components/          # PaperSheet, TicketTopBar, PicassoTypographyPanel, FloatingOrbShader,
    │                        # ArtesanalPrintDialog, ArtesanalContextMenu, WindowControls
    ├── io/                  # ClipboardManager y NativeFileDialogs
    └── theme/               # ArtisticWorlds, FontRegistry, Theme, AppIcon
```

---

## Compilación y ejecución en local (Windows)

### Requisitos
- **JDK 21** (el script `run.bat` utiliza `.jdk` si existe en la raíz del proyecto, o puedes ejecutar directamente con tu `JAVA_HOME` configurado).
- **Windows 10/11 SDK** *(solo si deseas generar paquetes `.msix` en local con `makeappx.exe` y `signtool.exe`)*.

### Comandos principales

```powershell
# Ejecutar tests unitarios
.\gradlew.bat test

# Arrancar la aplicación en modo desarrollo
.\gradlew.bat run

# Generar carpeta distribuible con wordARTESANAL.exe portable
.\gradlew.bat createDistributable
# Salida: build\compose\binaries\main\app\wordARTESANAL\wordARTESANAL.exe

# Empaquetar y firmar un .msix de prueba local (requiere Windows SDK)
powershell -ExecutionPolicy Bypass -File .\packaging\msix\build_msix.ps1 -SignLocalTest
```

---

## CI/CD y publicación (GitHub Actions + Microsoft Store)

El repositorio incluye dos workflows en `.github/workflows/`:

1. **`.github/workflows/ci.yml`** *(en cada `push` o Pull Request hacia `main` y `develop`)*:
   - Ejecuta `.\gradlew.bat test --no-daemon`.
   - Compila `createDistributable` y valida el empaquetado `.msix`.
   - Sube el `.zip` portable y el `.msix` de verificación como artefactos durante 14 días.

2. **`.github/workflows/release.yml`** *(al crear un tag `v*`, p. ej. `v1.0.0`, o ejecución manual)*:
   - Genera **`wordARTESANAL-<ver>-windows-portable.zip`** (descarga directa).
   - Genera **`wordARTESANAL-<ver>-store.msix`** sin firma local, listo para subir a **Microsoft Partner Center** (donde Microsoft firma y distribuye la app en Microsoft Store).
   - Publica automáticamente el **GitHub Release** con ambos archivos.

### Secrets para Microsoft Store (GitHub → Settings → Secrets and variables → Actions)
Antes de publicar un release oficial para Store, configura estos 3 valores tomados de *Partner Center → Identidad del paquete*:
- `MSIX_PACKAGE_NAME`
- `MSIX_PUBLISHER`
- `MSIX_PUBLISHER_DISPLAY_NAME`
