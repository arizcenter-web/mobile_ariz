# mobile_ariz

App móvil nativa (Android) de **Ariz Proyectos**. Usa el mismo backend NestJS y el mismo diseño
(colores, logo, tipografía) que el sitio web.

**Stack:** Kotlin · Jetpack Compose · MVVM · Hilt · Retrofit/OkHttp · Room · Navigation Compose.

## Empezar

1. Abrir la carpeta en Android Studio (JDK 17+) y sincronizar Gradle.
2. Levantar el backend en `http://localhost:4000` (el emulador lo ve como `10.0.2.2:4000`).
3. Ejecutar la configuración `app`, o por terminal:

```bash
./gradlew assembleDebug   # compilar
./gradlew test            # tests unitarios
```

## APK apuntando a producción

El release usa por defecto `https://arizinmobiliaria.com/api/` (Nginx quita `/api` antes de llegar al backend). Comprobación sin sesión: `GET https://arizinmobiliaria.com/api/health`.

```bash
./gradlew :app:assembleRelease -ParizSignWithDebug=true
```

## APK de prueba para otros dispositivos

El emulador ve el backend como `10.0.2.2`, pero un celular real necesita la IP de tu PC en la misma red Wi-Fi:

```bash
./gradlew :app:assembleRelease -ParizApiBaseUrl=http://<IP-de-tu-PC>:4000/ -ParizSignWithDebug=true
# APK: app/build/outputs/apk/release/app-release.apk (~4 MB)
```

- La URL debe terminar en `/`. Con `http://` la app permite tráfico sin HTTPS; con `https://` no.
- `-ParizSignWithDebug=true` lo firma con la llave de debug para poder instalarlo. **No sirve para publicar.**
- Con el backend encendido y el firewall de Windows permitiendo el puerto 4000 en red privada.
- Para el APK final, definir la URL pública con `-ParizApiBaseUrl=https://...` y firmar con la llave de release.

## Datos de pago

Los datos para pagar por Yape, Plin o transferencia (los mismos `NEXT_PUBLIC_PAYMENT_*` del web) se definen en `~/.gradle/gradle.properties`, no en el repo:

```properties
arizPaymentYapePlin=999888777
arizPaymentBankName=BCP
arizPaymentBankAccount=...
arizPaymentBankCci=...
arizPaymentAccountHolder=...
```

Sin ellos, la app pide contactar a ARIZ al momento de pagar. Las fotos de los servicios del Ecosistema se cargan desde `https://<arizWebHost>/arizclub/`: define `arizWebHost` (ver más abajo) para que aparezcan.

## Mapas (clave de Google Maps)

El editor de planos del administrador, el mapa de proyectos y el selector de punto del proyecto usan Google Maps.
Sin clave el mapa se ve gris. Crea una clave con **Maps SDK for Android** en Google Cloud, restríngela al paquete
`com.inmobiliaria.app_ariz` y al SHA-1 de la firma que uses, y ponla en `~/.gradle/gradle.properties` (no en el repo):

```properties
arizMapsApiKey=TU_CLAVE
```

## Qué incluye

**Público:** autenticación completa, Inicio, Buscar con filtros, detalle de propiedad (aviso de precio y consulta),
proyectos (directorio, detalle, mapa y plano con código de acceso y fichas PDF, y plano de departamentos del CRM), favoritos, directorio de asesores y perfil del agente (con código y marca de agente ARIZ), política de privacidad, Ariz
Club (puntos y canjes), inversiones con calculadora, cuenta, contacto, Libro de Reclamaciones y páginas informativas.

**Paneles** (Cuenta → "Mi panel", según el rol):
- **Profesional** (inmobiliaria, agente, desarrolladora): propiedades, proyectos (crear y editar), consultas,
  estadísticas, suscripción, perfil y configuración.
- **Cliente:** dashboard con prueba gratuita, mis propiedades y alquileres, favoritos, membresía y perfil.
- **Administrador:** dashboard con gráficos, cuentas, propiedades y proyectos de ARIZ, planos (lotes con mapa,
  departamentos con edificios y pisos, importación de Excel y PDF), membresías, planes, referidos, premios,
  campañas, reclamos, inversiones y exportaciones a Excel y PDF.

**Menú y pagos:** la pestaña **Cuenta** muestra tu perfil, los accesos en cuadrícula según el rol y «Cerrar sesión». El cliente tiene **Mis pagos** con dos secciones: **Mi membresía** (ARIZ Club, Business e Impulsa con su comprobante, y la vigencia y mensualidades de sus empresas) y **Mis lotes** (cuotas por pagar, envío de boletas, recibos y proformas en PDF, vinculación de la cuenta con el DNI). Además tiene **Avisos** (campana con contador).
n**Inicio:** tiene las mismas secciones que el web, incluido el carrusel de promociones vigentes (se administra en el panel web, sin sacar otra versión de la app), y, cada vez que se abre, los dos avisos de bienvenida (publicar propiedad y Ariz Rewards). Los textos e imágenes van dentro de la app, igual que en el web van en el código: cambiarlos requiere una versión nueva.

**Simulador de cuotas** (`feature:simulator`): desde «¿Qué quieres hacer hoy?», sin iniciar sesión; calcula la cuota mensual estimada con el precio, la inicial, el plazo y el interés anual. Se calcula en el teléfono, igual que en la web (`/simulador`).
El administrador revisa los comprobantes de aliadas en **Pagos de aliados** (aprobar con 1, 3, 6 o 12 meses, o rechazar con motivo), las membresías ARIZ (Business, Impulsa y Club), las solicitudes de Club, los tipos de membresía de Club, los precios y prefijos de los programas ARIZ, el historial de pagos, las empresas aliadas y las vinculaciones de cuentas con el CRM.

**ARIZ Club** muestra las membresías vitalicias y permite solicitarlas con el formulario completo; **Ariz Rewards** es el programa de puntos y canjes.

El **Ecosistema ARIZ** (ARCLUB, Business, Impulsa, Manager Estate, Capital, Plus) muestra cada servicio; ARCLUB tiene su propia página con las experiencias y contacto por WhatsApp, y en Business e Impulsa se ven las empresas aliadas y se puede suscribir un negocio.

Todo con el diseño y los textos de la web.

## Documentación

La estructura de módulos, las reglas de dependencia, las convenciones y los pendientes
(URL de release, dominio web, Google Sign-In, firma) están en [ARCHITECTURE.md](ARCHITECTURE.md).
