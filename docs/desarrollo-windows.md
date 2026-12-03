# Desarrollo local en Windows

Usa esta guía para ejecutar YourPeak en tu PC. Para una instalación en una máquina que aloje la aplicación para la demo, consulta la [guía de despliegue en Ubuntu Server](despliegue.md).

## Requisitos

- Git, Java 21 para Spring Boot, Python 3.12 o posterior compatible con Django, y Node.js 24 con npm.
- MySQL o MariaDB. Si usas XAMPP, inicia **MySQL** desde su panel. Puedes usar SQLyog o MySQL Workbench para importar los scripts.
- Android Studio y un emulador o teléfono, si vas a ejecutar la app móvil. Para Gradle, usa el JDK 25 que requiere la configuración de `Mobile`.

## Preparar la base de datos

En una instalación nueva, ejecuta los scripts de [Backend-spring/database](../Backend-spring/database) en este orden:

1. `yourpeak_schema.sql` crea la base `yourpeak_db` y las tablas.
2. `yourpeak_nutricion.sql` agrega el campo de perfil que usa Nutrición.
3. `yourpeak_datos_iniciales.sql` agrega ejercicios y alimentos de demostración.

Si ya tienes una base, conserva sus datos y revisa [qué actualizaciones aplicar a una base existente](despliegue.md#base-existente). La sección incluye las comprobaciones SQL que puedes ejecutar también en Windows.

## Arrancar la web

Abre tres terminales de PowerShell desde la raíz del repositorio y mantenlas abiertas.

### Terminal 1 · Spring Boot

```powershell
cd .\Backend-spring
java -version
.\mvnw.cmd spring-boot:run
```

Spring usa Java 21 y escucha en el puerto `8080`. Si tu instalación de MySQL tiene otro puerto, usuario o contraseña, configura `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` en esta terminal antes de iniciar Spring. El valor predeterminado de `DB_URL` es `jdbc:mysql://localhost:3306/yourpeak_db`.

### Terminal 2 · Django

En la primera ejecución, crea el entorno virtual, instala dependencias y prepara la base SQLite de Django.

```powershell
cd .\Backend-django
py -3.12 -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe manage.py migrate
```

Si ya tienes el entorno configurado, entra a `Backend-django` y arranca Django con el bloque siguiente. Si Spring está en otro puerto, ajusta `SPRING_API_BASE_URL`.
Si creas el entorno con Python 3.13 o 3.14, sustituye `-3.12` por la versión que tengas instalada.

```powershell
$env:SPRING_API_BASE_URL = "http://127.0.0.1:8080"
.\.venv\Scripts\python.exe manage.py runserver 127.0.0.1:8000
```

### Terminal 3 · React

```powershell
cd .\Frontend-web\react
npm.cmd ci
npm.cmd run dev
```

Ejecuta `npm.cmd ci` la primera vez o cuando cambie el archivo de dependencias. Abre [la pantalla de inicio](http://localhost:5173/) o [el login](http://localhost:5173/login). Para preparar el panel en una instalación nueva, sigue [cómo crear el primer administrador](referencia-tecnica.md#preparar-el-primer-administrador).

## Acceso con Google de Tecsup

### Configuración inicial

1. En [Google Auth Platform](https://console.cloud.google.com/auth/clients), usa un cliente OAuth de tipo **Aplicación web** del proyecto YourPeak. El ID termina en `.apps.googleusercontent.com`. Registra `http://localhost` y `http://localhost:5173` como orígenes autorizados de JavaScript. Si el proyecto está en modo de prueba, agrega la cuenta institucional como usuario de prueba.
2. El esquema nuevo ya incluye `usuario.google_subject`. En una base anterior, comprueba si falta esa columna antes de aplicar [yourpeak_acceso_google.sql](../Backend-spring/database/yourpeak_acceso_google.sql).
3. Si ya tenías un entorno de Django antes de integrar Google, actualízalo con `.\.venv\Scripts\python.exe -m pip install -r requirements.txt` desde `Backend-django`.

### Variables al iniciar Spring y Django

Define el mismo ID de cliente web en ambas terminales. Para el flujo web, los dos servidores también necesitan la misma clave interna de YourPeak. Puedes generar una para tu entorno con este comando desde `Backend-django`:

```powershell
.\.venv\Scripts\python.exe -c "import secrets; print(secrets.token_urlsafe(32))"
```

En cada terminal, antes del comando de arranque, ejecuta el siguiente bloque y pega los valores correspondientes cuando se soliciten. Si los servicios ya estaban ejecutándose, detén cada uno con **Ctrl+C** y vuelve a iniciarlo desde esa terminal.

```powershell
$env:GOOGLE_OAUTH_CLIENT_ID = Read-Host "ID OAuth web"
$env:YOURPEAK_GOOGLE_INTERNAL_KEY = Read-Host "Clave interna compartida"
```

Mantén la clave fuera del repositorio. Las variables se pierden al cerrar la terminal. Entra por [localhost:5173/login](http://localhost:5173/login) con una cuenta `@tecsup.edu.pe`. Si aparece `origin_mismatch`, comprueba el host y el puerto de la URL. Si falta el botón, revisa [la configuración de Google en local](http://localhost:5173/api/web/google/config/) y comprueba las variables de Django. El registro nuevo solicita la fecha de nacimiento y queda pendiente de aprobación.

### Google en Android

En el mismo proyecto de Google Cloud, registra un cliente OAuth de tipo **Android** con el paquete `com.ramirez.yourpeak` y el SHA-1 del certificado que firma tu compilación. Obtén el SHA-1 con `.\gradlew.bat :app:signingReport` desde `Mobile`. En la terminal de Spring, usa como `GOOGLE_OAUTH_CLIENT_ID` el **ID del cliente web**. Spring entrega ese ID a la app.

## Ejecutar Android

1. Inicia MySQL y Spring Boot. Para probar Android por separado, esos dos servicios son suficientes.
2. Abre `Mobile` en Android Studio y ejecuta la app. El emulador usa `http://10.0.2.2:8080/` para conectar con Spring en tu PC.
3. Para un teléfono conectado a la misma red, sustituye la IP del ejemplo por la de tu PC. Desde `Mobile`, ejecuta:

```powershell
.\gradlew.bat installDebug "-Pyourpeak.apiUrl=http://192.168.1.50:8080/"
```

Usa el puerto real de Spring en la URL. Para una demo compartida, la [guía de despliegue](despliegue.md#5-conectar-android-y-habilitar-integraciones) muestra cómo apuntar la app al servidor por HTTPS.

## Problemas frecuentes

- Si aparece un error al abrir el login, comprueba que los tres servicios web estén activos. React consulta la sesión de Django al cargar.
- Si el panel administrativo no aparece, comprueba el rol de la cuenta en MySQL y vuelve a iniciar sesión.
- Si el panel devuelve HTTP 409 al aprobar, actualiza la lista y verifica si la solicitud ya fue atendida.
- Tras cambiar código Java, reinicia Spring Boot. Django y Vite pueden recargar los cambios de desarrollo.

[Volver al README](../README.md)
