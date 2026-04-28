# 📱 Distribuidora Alimentos App — Semana 6

Aplicación móvil Android desarrollada para una empresa distribuidora de alimentos, integrando autenticación con Firebase, almacenamiento en Realtime Database y obtención de ubicación GPS.

**Asignatura:** Taller de Aplicaciones Móviles  
**Institución:** Instituto Profesional AIEP  
**Docente:** Marcelo Zepeda Aracena  
**Estudiante:** Yostin Guilarte Aldana (YGA)  
**Semana:** 6 — Base de Datos en la Nube  

---

## 📖 Descripción del caso

Una empresa de distribución de alimentos requiere una aplicación móvil para sus clientes con las siguientes características:

- Despacho a domicilio gratis para compras sobre **$50.000** (radio de 20 km).
- Tarifa de **$150 por kilómetro** para compras entre **$25.000 y $49.999**.
- Tarifa de **$300 por kilómetro** para compras menores a **$25.000**.
- Registro de usuarios con cuentas Gmail mediante Firebase Authentication.
- Monitoreo de cadena de frío para productos congelados (carnes y mariscos).
- Almacenamiento de la posición GPS del usuario en una base de datos en tiempo real.

---

## 🎯 Funcionalidades implementadas

- ✅ **Pantalla de Login** con Firebase Authentication (correo y contraseña).
- ✅ **MenuActivity** que se abre tras un login exitoso.
- ✅ **Captura de ubicación GPS** mediante `FusedLocationProviderClient`.
- ✅ **Almacenamiento en Firebase Realtime Database** del UID, correo, latitud, longitud y timestamp.
- ✅ **Manejo de permisos** en tiempo de ejecución para acceso a ubicación.
- ✅ **Cierre de sesión** que retorna a la pantalla de Login.

---

## 🛠️ Tecnologías utilizadas

| Tecnología | Versión |
|---|---|
| Android Studio | Última versión estable |
| Kotlin | 2.2.10 |
| Jetpack Compose | BOM 2026.02.01 |
| Firebase BoM | 33.5.1 |
| Firebase Authentication | (gestionado por BoM) |
| Firebase Realtime Database | (gestionado por BoM) |
| Google Play Services Location | 21.3.0 |
| minSdk | 23 (Android 6.0 Marshmallow) |
| targetSdk | 36 |

---

## 📋 Requerimientos

### Funcionales (RF)
- **RF-01:** El sistema permite a los usuarios autenticarse con correo electrónico y contraseña mediante Firebase Authentication.
- **RF-02:** El sistema redirige al MenuActivity tras un login exitoso.
- **RF-03:** El sistema obtiene la ubicación GPS del dispositivo (latitud y longitud).
- **RF-04:** El sistema almacena la ubicación GPS en Firebase Realtime Database.
- **RF-05:** El sistema permite cerrar la sesión y volver al Login.
- **RF-06:** El sistema valida campos vacíos antes de intentar el login.

### No Funcionales (RNF)
- **RNF-01:** Compatibilidad con Android 6.0 (API 23) o superior.
- **RNF-02:** Uso de protocolo HTTPS para la comunicación con Firebase.
- **RNF-03:** Tiempo de respuesta del login menor a 5 segundos.
- **RNF-04:** Manejo de errores con mensajes claros para el usuario (Toast).
- **RNF-05:** Solicitud de permisos en tiempo de ejecución conforme a estándares Android modernos.

---

## 👤 Historias de usuario

### HU-01: Inicio de sesión
> Como **usuario registrado**, quiero **iniciar sesión con mi correo y contraseña**, para **acceder al menú de la aplicación**.
- **Criterios de aceptación:**
  - El usuario ingresa correo y contraseña en la pantalla Login.
  - Si las credenciales son correctas, se abre MenuActivity.
  - Si las credenciales son incorrectas, se muestra un mensaje de error.

### HU-02: Captura de ubicación
> Como **usuario autenticado**, quiero **que la app capture mi ubicación GPS**, para **registrar mi posición en la base de datos de la empresa**.
- **Criterios de aceptación:**
  - La app solicita permisos de ubicación al usuario.
  - Si se conceden permisos, obtiene latitud y longitud.
  - Las coordenadas se muestran en pantalla.

### HU-03: Almacenamiento en la nube
> Como **administrador de la distribuidora**, quiero **que la ubicación de los usuarios se guarde en la nube**, para **monitorear la red de despachos en tiempo real**.
- **Criterios de aceptación:**
  - Las coordenadas se almacenan en Firebase Realtime Database.
  - Cada registro está asociado al UID del usuario autenticado.
  - Se incluye timestamp para auditar el momento del registro.

### HU-04: Cierre de sesión
> Como **usuario autenticado**, quiero **cerrar mi sesión cuando termine de usar la app**, para **proteger mi información personal**.
- **Criterios de aceptación:**
  - Existe un botón "Cerrar Sesión" en MenuActivity.
  - Al presionarlo, se cierra la sesión Firebase y vuelve al Login.

---

## 📅 Cronograma del proyecto

| Fase | Descripción | Estado |
|---|---|---|
| 1 | Configuración Firebase Console | ✅ Completado |
| 2 | Configuración Android Studio + dependencias | ✅ Completado |
| 3 | Desarrollo LoginActivity y MenuActivity | ✅ Completado |
| 4 | Pruebas en emulador y verificación en Firebase | ✅ Completado |
| 5 | Documentación en GitHub | ✅ Completado |
| 6 | Elaboración informe técnico | ✅ Completado |

---

## 📂 Estructura del proyecto
YGARadianes2/
├── app/
│   ├── src/main/
│   │   ├── java/com/yga/conversor/
│   │   │   ├── LoginActivity.kt        # Pantalla de Login
│   │   │   ├── MenuActivity.kt         # Menú principal con GPS
│   │   │   ├── MainActivity.kt         # Activity heredada de Semana 4
│   │   │   └── ConversorYGA.kt         # Conversor de radianes (Semana 4)
│   │   └── AndroidManifest.xml         # Permisos y declaración de Activities
│   ├── google-services.json            # Configuración de Firebase
│   └── build.gradle.kts                # Dependencias Firebase y GPS
├── gradle/libs.versions.toml           # Catálogo de versiones
└── README.md

---

## 🚀 Instalación y ejecución

1. Clonar el repositorio:
```bash
   git clone https://github.com/[tu-usuario]/DistribuidoraAlimentosApp-Semana6.git
```
2. Abrir el proyecto en Android Studio.
3. Sincronizar Gradle (puede tomar varios minutos la primera vez).
4. Ejecutar en un emulador con API 23 o superior, o en un dispositivo físico.
5. Iniciar sesión con un usuario registrado en Firebase Authentication.

---

## 📝 Notas técnicas

- El proyecto utiliza **Jetpack Compose**, framework declarativo recomendado por Google para el desarrollo Android moderno.
- Se estableció `minSdk = 23` debido a que las librerías modernas de Compose requieren mínimo Android 6.0 (Marshmallow).
- Se utiliza `getCurrentLocation` con prioridad alta como fallback de `lastLocation` para garantizar la obtención de coordenadas en emuladores y dispositivos sin caché GPS.

---

## 📧 Contacto

**Estudiante:** Yostin Guilarte Aldana  
**Asignatura:** Taller de Aplicaciones Móviles - AIEP Online
