# Arquitectura de app_ariz (Android nativo)

App móvil de Ariz. Consume el **mismo backend NestJS** que `Ariz_Web_frontend` (sin prefijo `/api`;
ese prefijo es solo del proxy de Next.js) y usa **el mismo diseño y paleta** (`tokens.css`).

**Stack:** Kotlin · Jetpack Compose + Material3 · MVVM (UiState + StateFlow) · Hilt · Retrofit/OkHttp +
kotlinx.serialization · Room · DataStore · Navigation Compose (rutas tipadas) · Coil · Paging 3.

## 1. Mapa de módulos

```
app/                  Ensambla: Application, MainActivity, NavHost, barra inferior
core/
  common/             AppResult, AppError, dispatchers, utilidades Kotlin puras
  model/              Modelos de dominio compartidos (Kotlin puro, sin Android)
  network/            Retrofit, OkHttp, SessionCookieJar, safeApiCall, DTOs/interceptores compartidos
  session/            SessionManager: usuario autenticado, restaurar (/auth/me), cerrar sesión, expiración
  catalog/            Catálogo público compartido (propiedades y proyectos con filtros): Inicio, Buscar, listings, projects
  favorites/          Favoritos del usuario: ids en vivo, guardar/quitar, FavoritesViewModel y rememberFavorites()
  media/              Subida de imágenes a Cloudinary (firma del backend): fotos de propiedades y comprobantes
  leads/              Formulario "Contacta al anunciante" (hoja inferior) de propiedades y proyectos
  database/           Room: @Database, DAOs y entidades compartidas (caché offline)
  datastore/          Preferencias no sensibles
  designsystem/       Tema (colores, tipografía, formas) y componentes base Ariz
  ui/                 Componentes de UI compartidos entre features (estados, imágenes, listas)
feature/<nombre>/     Una feature = un módulo (ver §2)
build-logic/          Convention plugins (toda la config de Gradle compartida)
```

### Features y su módulo del backend

| Feature      | Módulos del backend (`backend/src/modules`) |
|--------------|---------------------------------------------|
| `auth`       | `auth`                                      |
| `home`       | `properties`, `projects` (vía `core:catalog`) |
| `search`     | `properties` (vía `core:catalog`)           |
| `listings`   | `properties`, `alerts` (detalle y aviso de precio) |
| `projects`   | `projects` (directorio, detalle y plano publicado con código de acceso + fichas PDF; avance de ventas y buscador de lotes por presupuesto) |
| `favorites`  | `favorites` (lista; el estado vive en `core:favorites`) |
| `agents`     | `agents` (directorio de asesores y perfil público con código)    |
| `account`    | sesión (`core:session`): perfil y accesos   |
| `rewards`    | `referrals`, `redemptions` (Ariz Club)      |
| `investments`| `investment-opportunities`                  |
| `professional` | `professionals`, `properties`, `projects`, `leads`, `plans` (panel de inmobiliaria, agente y desarrolladora) |
| `customer`   | `customer-account`, `customer/membership` (panel del propietario particular; reutiliza las pantallas de propiedades de `professional` vía rutas públicas que `:app` conecta) |
| `admin`      | `admin/*` (profesionales, inmobiliarias, desarrolladoras, propiedades, proyectos, suscripciones, planes, referidos, canjes, incentivos, campañas, promociones, reclamos, contactos, inversiones) |
| `info`       | `contact-reports`, `claims` (Libro de Reclamaciones) + páginas estáticas del web (nosotros, servicios, construye, ayuda, términos, privacidad) |
| `map`        | `projects` (mapa público de proyectos con marcadores, vía `core:catalog`) |
| `payments`   | `crm-link` (portal de lotes: cuotas, boletas, recibos y proformas en PDF, vinculación con DNI), `ariz-memberships` (Club, Business e Impulsa), `partner-payments` (comprobantes de empresas aliadas) |
| `notifications` | `notifications` (avisos del usuario: lista, marcar leídos y la campana con su contador) |
| `menu`       | sesión (`core:session`): cuadrícula de accesos según el rol |
| `club`       | `club-memberships` (membresías vitalicias de ARIZ Club: planes, estado de tus solicitudes y solicitud completa) |
| `ecosystem`  | `ecosystem-partners` (servicios del ecosistema ARIZ, empresas aliadas visibles y alta de un negocio en Business e Impulsa) |

**Menú (dentro de la pestaña "Cuenta")**: `BuildMenuUseCase` decide los accesos por rol (sin sesión, `USER`, `REAL_ESTATE`, `ADMIN`) y
devuelve `MenuDestination`s, no rutas: `:app` los traduce a pantallas (`openMenuDestination` en `ArizApp`), porque las
features no se conocen entre sí. La campana de avisos la dibuja `:app` en la cabecera de Cuenta (parámetro `bell`) con
`NoticesBell`; solo existe con la sesión iniciada, porque sin ella el backend responde 401. Los enlaces de los avisos
(`/panel/client/payments`...) los traduce `noticeTarget` en `:app`.

**ARIZ Club** (`feature:club`) son las membresías vitalicias (planes que el equipo administra, formulario de solicitud con las reglas del web y los proyectos de ARIZ para declarar la compra); **Ariz Rewards** es el programa de puntos y canjes (`feature:rewards`). El menú los separa.
n**Simulador** (`feature:simulator`): cálculo puro en `domain/` y una pantalla; sin datos que cargar no necesita ViewModel. Es referencial: si cambia la fórmula, cambiarla también en el web (`features/quote-simulator`).

**Datos de pago**: `PaymentInstructions` (`core:common`) trae el celular de Yape/Plin y la cuenta de ARIZ desde las propiedades de Gradle `arizPaymentYapePlin`, `arizPaymentBankName`, `arizPaymentBankAccount`, `arizPaymentBankCci` y `arizPaymentAccountHolder`; `PaymentInstructionsCard` (`core:ui`) los muestra donde la persona va a pagar. Sin configurar, pide contactar a ARIZ.

**Ecosistema**: `EcosystemServices` es el catálogo de servicios (mismo contenido que el web). Business e Impulsa listan empresas aliadas y permiten suscribir un negocio con un formulario (`PartnerFormValidator` replica las reglas del web y del backend; el logo se sube con `core:media`). ARIZ Club abre su propia pantalla (Ariz Club) por el callback `onClubClick`. ARCLUB (`ArclubScreen`) es una página propia dentro de la feature; su texto está en `Arclub` y las imágenes en `drawable-nodpi`. Cuando `site-plan` trae `apartmentOverview` (plano de departamentos del CRM), `:feature:projects` dibuja ese plano con `ApartmentOverviewContent` en lugar de la lista. Las fechas de vigencia usan `formatDay` y `todayLima` de `core:common`.

**Administrador**: además de lo anterior, el catálogo incluye `ariz-memberships` (revisión de Business, Impulsa y Club), `club-memberships` (solicitudes de Club) y `ecosystem-partners` (empresas aliadas). `AdminSection.idPath` permite ids compuestos (`program+userId`) para registros sin `id` propio, `pageSize` declara las listas simples paginadas y `customScreen` marca las secciones con pantalla propia (`crm-links`: vincular y desvincular cuentas con fichas del CRM). Las listas se piden por páginas con el botón "Cargar más".

**Mis pagos** tiene dos secciones (`PaymentsTab`): **Mi membresía** (membresías ARIZ y los comprobantes de tus empresas) y **Mis lotes** (portal del CRM). Cada una tiene su ViewModel y `PaymentsScreen` solo las junta; `PaymentsRoute(tab)` decide con cuál abre (los avisos de lotes abren Mis lotes; los de membresía y empresas, Mi membresía).

**Boletas y comprobantes**: la boleta de un pago del portal y el comprobante de una empresa aliada se envían como
adjunto (`multipart`) al backend, que valida el archivo y lo guarda en un almacenamiento privado; no pasan por
Cloudinary desde la app. `VoucherSubmitter` (estado y lógica) y `VoucherSheet` (hoja con vista previa y aviso al salir
con cambios) los comparten las dos secciones de "Mis pagos". La imagen de una membresía (Club, Business, Impulsa) sí se sube a Cloudinary (`core:media`), igual que en el web, porque ese endpoint recibe la URL. Los PDF (recibos y proformas) se descargan a la caché y se
abren con el `FileProvider` de la feature (`<applicationId>.paymentfiles`). La bandeja de comprobantes de aliadas del
administrador es una sección más de `AdminSections` (`partner-payments`).

Los tres paneles (profesional, cliente, administrador) se abren desde **Cuenta → "Mi panel"** según el rol de la
sesión (`REAL_ESTATE`, `USER`, `ADMIN`). El panel de administración es **dirigido por un catálogo**
(`AdminSections`): cada sección declara endpoint, campos y acciones, y una sola pantalla genérica las muestra; agregar
una sección es agregar un elemento al catálogo.

Las propiedades y los proyectos de lotización de ARIZ los crea el admin con los mismos formularios del panel
profesional (`OwnerPropertyFormRoute(admin = true)` y `ProProjectFormRoute(admin = true)`; los endpoints `admin/...`
cambian solo en el alta y la publicación). La app los conecta por callbacks en `ArizApp`, porque las features no se
conocen entre sí.

Editar un proyecto es seguro porque el backend reemplaza el proyecto completo en cada PATCH: la app carga el detalle,
guarda en `ProjectDraft.extras` lo que no edita (financiamiento, hitos, videos, servicios...) y lo reenvía. Si el
proyecto es de departamentos o tiene plano interactivo, se muestra el motivo y se edita en el web.

Las exportaciones (Excel/PDF) se declaran en el catálogo (`AdminExport`), se descargan a la caché y se abren con un
`FileProvider` (autoridad `<applicationId>.exports`). Las acciones pueden mostrar un dato de la respuesta (`resultKey`),
por ejemplo el código de acceso a planos, que el backend entrega una sola vez.

El **plano del proyecto** (solo admin, `SitePlanScreen`) edita el JSON completo del plano (`SitePlans`, funciones puras con
tests) para no perder lo que la app no dibuja. En lotes: editar, agregar, quitar e importar desde Excel; en
departamentos: edificios (rectángulo por medidas alrededor del punto del proyecto), pisos con su imagen y departamentos
dibujados tocando el plano del piso. El guardado usa `revision` (control de concurrencia) y puede publicar.

Con **Google Maps** (`maps-compose`) el administrador también dibuja sobre el mapa (`PlanMapEditor`): coloca la imagen del
plano (subida o una página de PDF convertida con `PdfRenderer`) con centro, tamaño, giro y opacidad; dibuja lotes y zonas
tocando el mapa (con área y perímetro medidos y las mismas reglas de polígono del backend); y asigna cada dibujo a un lote
del inventario o a uno nuevo. El formulario de proyecto usa el mismo mapa para elegir el punto exacto.

El dashboard del admin dibuja con `Canvas` los mismos gráficos del web (tendencias por mes, evolución, perfiles, top por
lotes); los filtros de periodo y perfil se aplican en el dispositivo (`buildAnalytics`, función pura con tests). Cada
tarjeta del catálogo tiene "Ver detalle" con todos los campos del registro.

### Qué va en `core` y qué en una feature

Una capacidad que usan **varias features** (favoritos, formulario de consulta, catálogo público) vive en
`core:*` para que las features no se dependan entre sí. La feature que la necesita recibe lo que ofrece
`core` y, para navegar a otra pantalla, pide el destino por un callback que `:app` resuelve.

## 2. Estructura interna de una feature

```
feature/<nombre>/src/main/kotlin/com/inmobiliaria/app_ariz/feature/<nombre>/
├─ data/
│  ├─ remote/api/        Interfaz Retrofit (@GET/@POST...)
│  ├─ remote/dto/        DTOs @Serializable (espejo del JSON del backend)
│  ├─ local/dao/         DAOs Room de la feature (si hay caché)
│  ├─ local/entity/      Entidades Room
│  ├─ mapper/            DTO/Entity -> modelo de dominio
│  └─ repository/        Implementación de los repositorios de domain/
├─ domain/
│  ├─ model/             Modelos propios de la feature
│  ├─ repository/        Interfaces de repositorio
│  └─ usecase/           Un caso de uso por acción (operator fun invoke)
├─ ui/
│  ├─ component/         Composables propios de la feature
│  └─ <pantalla>/        XxxContract.kt (UiState + Action + Event) · XxxViewModel.kt · XxxScreen.kt
│                        (una carpeta por pantalla). Referencia: feature/auth/ui/login
├─ navigation/           XxxRoute (@Serializable) + NavGraphBuilder.xxxScreen()
└─ di/                   Módulo Hilt: @Binds repositorio, @Provides api
```

Tests en `src/test/kotlin/.../feature/<nombre>/{data,domain,ui}`.

## 3. Reglas de dependencia (no negociables)

```
app ──> feature:* ──> core:*
```

- `feature` **nunca** depende de otra `feature`. Si dos features necesitan lo mismo, sube a `core`.
- `core` **nunca** depende de `feature` ni de `app`.
- `domain/` es Kotlin puro: sin Android, sin Retrofit, sin Room, sin DTOs.
- Los DTOs y entidades **no salen de `data/`**: se mapean a modelos de dominio.
- La UI solo habla con el ViewModel; el ViewModel solo con casos de uso; estos con interfaces de repositorio.
- `app` solo conoce de cada feature su función pública `xxxScreen()` y su `XxxRoute`.
- Navegar entre features: desde `app` con rutas (`navController.navigate(XxxRoute)`), o recibiendo
  lambdas (`onOpenProject: (id) -> Unit`) en el grafo de la feature. Nunca importando su UI.

Flujo: `Screen → ViewModel → UseCase → Repository(interfaz) → RepositoryImpl → Api / Dao`.

## 4. Convenciones

- **Estado de pantalla:** un `XxxUiState` inmutable expuesto como `StateFlow`; eventos de una sola vez
  (navegar, snackbar) por `Channel`. Cada pantalla se divide en `XxxScreen` (con ViewModel: recoge el
  estado y los eventos) y `XxxContent(state, onAction)` sin ViewModel, que es la UI real y lleva `@Preview`.
  `XxxRoute` queda reservado para el destino `@Serializable` de navegación.
- **Validación de formularios:** reglas puras en `domain/validation` que devuelven un enum `FieldError`;
  la UI lo traduce a texto con `strings.xml`. El ViewModel valida antes de llamar al caso de uso.
- **Sesión compartida:** vive en `core:session` (`SessionManager`). Cualquier feature puede leer
  `sessionManager.state` (`Restoring | SignedOut | SignedIn(user)`) para saber quién está autenticado;
  solo `feature:auth` llama a `onSignedIn` (desde sus casos de uso) y solo `feature:account` cierra sesión.
  Para proteger una pantalla: si `state` es `SignedOut`, navegar a `AuthRoute` (la feature recibe una
  lambda, no importa `feature:auth`).
- **Errores:** los repositorios devuelven `AppResult<T>`; nunca lanzan. Usa `safeApiCall { api.xxx() }`.
  `AppError` ya mapea 401, 403, 404, 400/422, 429 (throttler) y 503 (BD caída del backend).
- **Sesión:** el backend usa cookie httpOnly `ariz_session`. `SessionCookieJar` (cifrada) la guarda y
  reenvía sola. Un 401 en ruta protegida emite `SessionEvents.expired` y la app abre `AuthRoute`.
  Las rutas `/auth/*` no disparan ese evento (un 401 en login es "credenciales inválidas").
- **Diseño:** nunca hardcodear colores ni radios. Usa `MaterialTheme.colorScheme` / `.shapes` /
  `.typography` y `ArizTheme.extraColors` (éxito, aviso, info, WhatsApp). Los valores vienen de
  `Ariz_Web_frontend/src/shared/styles/tokens.css`; si cambian allá, se actualizan en
  `core/designsystem/.../theme/Color.kt`.
- **Nombres:** `XxxDto`, `XxxEntity`, `XxxRepository` (interfaz) / `XxxRepositoryImpl`, `GetXxxUseCase`,
  `XxxViewModel`, `XxxUiState`, `XxxScreen`, `XxxRoute`.
- **Idioma:** código y nombres en inglés; textos visibles al usuario en español (en `strings.xml` de
  cada módulo cuando sean más de un par).
- **Contratos del backend:** no hay Swagger. Los DTOs se escriben a mano leyendo el controller y los
  `dto/` del módulo en `backend/src/modules/<modulo>`. `Json` ya ignora claves desconocidas.

## 5. Cómo agregar una feature nueva

1. Crear `feature/<nombre>/` copiando la estructura de §2 y un `build.gradle.kts`:
   ```kotlin
   plugins { id("ariz.android.feature") }
   android { namespace = "com.inmobiliaria.app_ariz.feature.<nombre>" }
   ```
2. Registrar `include(":feature:<nombre>")` en `settings.gradle.kts`.
3. Agregar `implementation(project(":feature:<nombre>"))` en `app/build.gradle.kts`.
4. Llamar su `xxxScreen()` dentro del `NavHost` de `app/.../navigation/ArizApp.kt`.

## 6. Configuración y entornos

| Qué | Dónde |
|---|---|
| Versiones de librerías | `gradle/libs.versions.toml` (única fuente) |
| Config común de módulos | `build-logic/convention` (plugins `ariz.android.*`) |
| URL del backend | `core/network/build.gradle.kts` → `buildConfigField("API_BASE_URL")` |
| Debug | `http://10.0.2.2:4000/` (localhost del PC desde el emulador); HTTP permitido solo en debug |
| Release | **Pendiente:** reemplazar el placeholder `https://api.example.com/` por la URL real |
| ProGuard (release, minify activo) | `app/proguard-rules.pro` |
| Clave de Google Maps | propiedad Gradle `arizMapsApiKey` (en `~/.gradle/gradle.properties`, no en el repo) → `manifestPlaceholders` → `com.google.android.geo.API_KEY`. Crear la clave en Google Cloud con "Maps SDK for Android" y restringirla al paquete `com.inmobiliaria.app_ariz` + SHA-1 de la firma. Sin clave el mapa sale gris. |
| Estilo de código | `.editorconfig` |

Plugins disponibles: `ariz.android.application`, `ariz.android.library`, `ariz.jvm.library`,
`ariz.android.compose`, `ariz.android.hilt`, `ariz.android.room`, `ariz.android.feature`
(= library + compose + hilt + serialization + dependencias a core, navegación, Retrofit y Coil).

Compilar: `./gradlew assembleDebug` · Tests unitarios: `./gradlew test`.

## 7. Pendiente de definir por el equipo

- URL pública del backend para release.
- **Dominio web** (`arizWebHost` en `gradle.properties`, hoy `ariz.example.com`): lo usan el enlace de
  "restablecer contraseña" y el `intent-filter` del manifest. Para que el enlace abra la app directo (App
  Links verificados), el sitio web debe publicar `/.well-known/assetlinks.json` con el SHA-256 de la firma.
  Sin eso el enlace abre el navegador (la página web de reset sigue funcionando).
- **Login con Google:** el código está listo, pero el botón solo aparece si existe `app/google-services.json`
  (Firebase Console → app Android `com.inmobiliaria.app_ariz` con el SHA-1 de debug/release, y proveedor Google
  activado). El proyecto Firebase debe ser el mismo del backend (`FIREBASE_PROJECT_ID`).
- Mapas: ya usa `maps-compose`; falta la API key de Android (ver sección 6, `arizMapsApiKey`).
- Firma de release (keystore) y CI.
