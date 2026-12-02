# Despliegue de YourPeak en Ubuntu

Para ejecutar el proyecto en tu PC durante el desarrollo, consulta la [guía de Windows](desarrollo-windows.md).

Esta guía usa Ubuntu Server 24.04 LTS para una demostración en una red privada del equipo. El mismo servidor ejecuta MySQL, Spring Boot, Django y Nginx. La web y Android usan un dominio HTTPS de la red, como `yourpeak.ejemplo.com`. Sustitúyelo por el dominio real en todos los ejemplos. Restringe el acceso al servidor a la red o VPN de la demo y utiliza cuentas y datos de prueba. La API móvil de esta versión usa identificadores de cliente en cabeceras y requiere revisar su autenticación antes de publicarla en Internet.

| Desde | Destino en el servidor |
|---|---|
| Navegador | Nginx sirve React y reenvía `/api/web/` a Django en `127.0.0.1:8000`. |
| Django | Spring Boot en `127.0.0.1:8080`. Django guarda sus sesiones en SQLite. |
| Android | Nginx reenvía `/api/` a Spring Boot por HTTPS. |
| Spring Boot | MySQL en `127.0.0.1:3306`. Las imágenes cargadas se guardan en disco. |

## 1. Preparar el servidor

Usa una cuenta de Ubuntu con `sudo`. En los servicios de ejemplo, cambia `USUARIO_LINUX` por el nombre de esa cuenta (`id -un`). Configura el dominio para que resuelva a la IP del servidor desde el navegador y el celular. Ten a mano el certificado HTTPS y su clave para ese dominio. El navegador y Android deben confiar en el emisor del certificado.

```bash
sudo apt update
sudo apt install git openjdk-21-jdk python3-venv mysql-server nginx curl openssl unzip
sudo systemctl enable --now mysql
sudo install -d -o "$(id -un)" -g "$(id -gn)" /opt/yourpeak
git clone https://github.com/fabian-raam/YourPeak.git /opt/yourpeak
```

Instala Node.js 24 LTS y npm para la cuenta que hará la compilación. Comprueba las versiones con `java -version`, `python3 --version`, `node --version` y `npm --version`. Permite HTTPS (443) desde la red de la demo y limita el acceso SSH a quienes administran el servidor. Los puertos de MySQL, Django y Spring son internos. [Descargas oficiales de Node.js](https://nodejs.org/en/download)

## 2. Preparar MySQL

### Base nueva

Desde el repositorio, importa primero el esquema y luego el script que agrega `cliente.sexo`. Carga los datos iniciales si quieres mostrar el catálogo de ejercicios y alimentos durante la demo.

```bash
cd /opt/yourpeak
sudo mysql < Backend-spring/database/yourpeak_schema.sql
sudo mysql < Backend-spring/database/yourpeak_nutricion.sql
sudo mysql < Backend-spring/database/yourpeak_datos_iniciales.sql
```

El esquema actual ya incluye `exclusion_alimentaria`, `solicitud_acceso` y `usuario.google_subject`.

### Base existente

Antes de actualizar, guarda un respaldo y comprueba qué cambios ya fueron aplicados. Usa una sesión de MySQL con permisos para modificar el esquema.

```bash
sudo mysqldump --single-transaction yourpeak_db > "$HOME/yourpeak_db-respaldo.sql"
sudo mysql yourpeak_db
```

| Si falta | Script en `Backend-spring/database/` |
|---|---|
| Tabla `exclusion_alimentaria` | `yourpeak_exclusiones.sql` |
| Columna `cliente.sexo` | `yourpeak_nutricion.sql` |
| Columna `usuario.google_subject` | `yourpeak_acceso_google.sql` |
| Tabla `solicitud_acceso` | `yourpeak_solicitudes.sql` |

Puedes comprobarlo con `SHOW TABLES`, `SHOW COLUMNS FROM cliente` y `SHOW COLUMNS FROM usuario`. Sal de MySQL con `exit` y aplica solo los scripts que correspondan, por ejemplo:

```bash
sudo mysql < /opt/yourpeak/Backend-spring/database/yourpeak_exclusiones.sql
```

### Cuenta de la aplicación

En `sudo mysql`, crea una cuenta local para Spring. Sustituye `CLAVE_MYSQL` por una contraseña propia y usa el mismo valor en el archivo de Spring del paso siguiente. Si la cuenta ya existe, reutiliza sus credenciales o actualízalas en MySQL.

```sql
CREATE USER 'yourpeak'@'127.0.0.1' IDENTIFIED BY 'CLAVE_MYSQL';
GRANT SELECT, INSERT, UPDATE, DELETE ON yourpeak_db.* TO 'yourpeak'@'127.0.0.1';
```

## 3. Configurar Spring Boot y Django

Crea el directorio de configuración y el directorio persistente de imágenes. Usa `sudoedit` para crear los archivos de configuración y sustituye todos los valores de ejemplo. Genera una clave distinta para MySQL, la comunicación interna y las sesiones de Django. Puedes ejecutar `openssl rand -hex 32` una vez por cada clave.

```bash
sudo install -d -m 0755 /etc/yourpeak
sudo install -d -o "$(id -un)" -g "$(id -gn)" -m 0750 /var/lib/yourpeak/imagenes-ejercicios
```

Archivo `/etc/yourpeak/spring.env`:

```ini
SERVER_ADDRESS=127.0.0.1
SERVER_PORT=8080
DB_URL=jdbc:mysql://127.0.0.1:3306/yourpeak_db
DB_USERNAME=yourpeak
DB_PASSWORD=CLAVE_MYSQL
SPRING_APPLICATION_JSON='{"yourpeak":{"internal-api-key":"CLAVE_INTERNA_COMPARTIDA"}}'
YOURPEAK_IMAGENES_EJERCICIOS_DIR=/var/lib/yourpeak/imagenes-ejercicios
```

Archivo `/etc/yourpeak/django.env`:

```ini
DJANGO_SETTINGS_MODULE=yourpeak_deploy_settings
PYTHONPATH=/etc/yourpeak
DJANGO_DEBUG=false
DJANGO_SECRET_KEY=CLAVE_SESIONES_DJANGO
DJANGO_ALLOWED_HOSTS=yourpeak.ejemplo.com
DJANGO_CSRF_TRUSTED_ORIGINS=https://yourpeak.ejemplo.com
SPRING_API_BASE_URL=http://127.0.0.1:8080
SPRING_INTERNAL_API_KEY=CLAVE_INTERNA_COMPARTIDA
```

Archivo `/etc/yourpeak/yourpeak_deploy_settings.py`:

```python
import os

from config.settings import *

SPRING_INTERNAL_API_KEY = os.environ["SPRING_INTERNAL_API_KEY"]
SECURE_PROXY_SSL_HEADER = ("HTTP_X_FORWARDED_PROTO", "https")
SESSION_COOKIE_SECURE = True
CSRF_COOKIE_SECURE = True
```

Usa la misma clave interna en ambos servicios. Spring la recibe en `SPRING_APPLICATION_JSON` y Django mediante la configuración del servidor. Guarda los secretos en el servidor y limita la lectura de los archivos `.env` a root. [Configuración de Spring Boot](https://docs.spring.io/spring-boot/reference/features/external-config.html) · [Guía de despliegue de Django](https://docs.djangoproject.com/en/6.0/howto/deployment/checklist/)

```bash
sudo chown root:root /etc/yourpeak/spring.env /etc/yourpeak/django.env
sudo chmod 600 /etc/yourpeak/spring.env /etc/yourpeak/django.env
sudo chmod 644 /etc/yourpeak/yourpeak_deploy_settings.py

cd /opt/yourpeak/Backend-spring
bash ./mvnw -DskipTests package

cd /opt/yourpeak/Backend-django
python3 -m venv .venv
.venv/bin/python -m pip install -r requirements.txt gunicorn
```

Archivo `/etc/systemd/system/yourpeak-spring.service`:

```ini
[Unit]
Description=YourPeak Spring Boot
After=mysql.service
Requires=mysql.service

[Service]
User=USUARIO_LINUX
WorkingDirectory=/opt/yourpeak/Backend-spring
EnvironmentFile=/etc/yourpeak/spring.env
ExecStart=/usr/bin/java -jar /opt/yourpeak/Backend-spring/target/Backend-usuario-0.0.1-SNAPSHOT.jar --yourpeak.internal-api-key=${YOURPEAK_INTERNAL_API_KEY}
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

Archivo `/etc/systemd/system/yourpeak-django.service`:

```ini
[Unit]
Description=YourPeak Django
After=yourpeak-spring.service
Requires=yourpeak-spring.service

[Service]
User=USUARIO_LINUX
WorkingDirectory=/opt/yourpeak/Backend-django
EnvironmentFile=/etc/yourpeak/django.env
ExecStartPre=/opt/yourpeak/Backend-django/.venv/bin/python manage.py migrate --noinput
ExecStart=/opt/yourpeak/Backend-django/.venv/bin/gunicorn --bind 127.0.0.1:8000 --timeout 120 config.wsgi:application
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now yourpeak-spring yourpeak-django
sudo systemctl status yourpeak-spring yourpeak-django --no-pager
```

## 4. Compilar React y configurar Nginx

```bash
cd /opt/yourpeak/Frontend-web/react
npm ci
npm run build
sudo install -d -m 0755 /var/www/yourpeak
sudo cp -a dist/. /var/www/yourpeak/
```

Instala el certificado con su cadena en `/etc/yourpeak/tls/fullchain.pem` y la clave privada en `/etc/yourpeak/tls/privkey.pem`. Protege la clave con permisos `600`. Crea `/etc/nginx/sites-available/yourpeak` con esta configuración y sustituye el dominio de ejemplo:

```nginx
server {
    listen 443 ssl;
    server_name yourpeak.ejemplo.com;
    ssl_certificate /etc/yourpeak/tls/fullchain.pem;
    ssl_certificate_key /etc/yourpeak/tls/privkey.pem;
    root /var/www/yourpeak;
    client_max_body_size 2m;

    location /api/web/ {
        proxy_pass http://127.0.0.1:8000;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_read_timeout 120s;
    }

    location /api/admin/ { return 404; }
    location = /api/auth/google { return 404; }

    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
    }

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

La API administrativa web sigue disponible a través de Django en `/api/web/admin/`. La ruta general de Spring permite que Android use las rutas que espera Retrofit y que el cliente cargue las imágenes. [Referencia de `proxy_pass`](https://nginx.org/en/docs/http/ngx_http_proxy_module.html#proxy_pass)

```bash
sudo ln -sfn /etc/nginx/sites-available/yourpeak /etc/nginx/sites-enabled/yourpeak
sudo nginx -t
sudo systemctl reload nginx
```

## 5. Conectar Android y habilitar integraciones

Conecta el celular a la red o VPN que puede resolver el dominio y llegar al servidor. Desde `Mobile`, con el teléfono conectado por USB y la depuración habilitada, instala la app apuntando al dominio HTTPS. En Windows, ejecuta en PowerShell:

```powershell
.\gradlew.bat installDebug "-Pyourpeak.apiUrl=https://yourpeak.ejemplo.com/"
```

- **Google**. Para habilitarlo en web, registra el origen HTTPS del despliegue en el cliente OAuth web. Configura `GOOGLE_OAUTH_CLIENT_ID` y `YOURPEAK_GOOGLE_INTERNAL_KEY` en ambos servicios, con el mismo valor en cada uno de ellos. Android también requiere el cliente OAuth de su paquete y el SHA-1 de la firma de la compilación. Consulta el [paso a paso de Google](desarrollo-windows.md#acceso-con-google-de-tecsup).
- **Gemini**. Para usar el Coach IA, agrega `GEMINI_API_KEY` al archivo de Spring. El generador de rutinas y las ideas de comida cuentan con alternativas por reglas cuando Gemini no está disponible.

Después de cambiar las variables, reinicia los servicios con `sudo systemctl restart yourpeak-spring yourpeak-django`.

## 6. Comprobar la demostración

```bash
curl -fsS -o /dev/null -w '%{http_code}\n' https://yourpeak.ejemplo.com/login
curl -fsS https://yourpeak.ejemplo.com/api/web/csrf/
sudo journalctl -u yourpeak-spring -u yourpeak-django -n 80 --no-pager
```

La primera solicitud debe devolver `200`. La segunda debe devolver el token CSRF desde Django. Después, valida el acceso con cuentas de prueba:

| Perfil | Comprobación |
|---|---|
| Administrador | Prepara una cuenta según la [guía de configuración del administrador](referencia-tecnica.md#preparar-el-primer-administrador), entra al panel y abre Usuarios y Ejercicios. |
| Cliente web | Entra con una cuenta activa y con membresía vigente. Abre Nutrición y comprueba que puedes guardar una preferencia y pedir ideas de comida. |
| Cliente móvil | Entra desde el celular y comprueba que carga el catálogo de ejercicios, sus imágenes y el área de Nutrición. |

Para publicar una actualización, respalda MySQL y el directorio de imágenes, trae los cambios con `git pull --ff-only` y aplica las migraciones pendientes según el paso 2. Vuelve a compilar Spring y React, actualiza las dependencias de Django, copia el nuevo `dist/` y reinicia Spring y Django. Repite la comprobación de los tres perfiles.
