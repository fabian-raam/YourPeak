# Referencia técnica de YourPeak

Consulta aquí las rutas y reglas de la aplicación. Para ejecutar el proyecto, usa la [guía de Windows](desarrollo-windows.md).

## Diseño de la interfaz web

La página pública incluye la bienvenida, una sección del gimnasio y accesos a **Iniciar sesión** y **Registrarse**. El diseño se adapta al tamaño de pantalla y respeta la preferencia de movimiento reducido. El acceso conserva el estilo del diseño de Figma del equipo. El atleta y el logo son recursos independientes, y los textos, el fondo y la figura azul se construyen en HTML y CSS.

El panel administrativo utiliza un menú lateral oscuro y un área de trabajo clara. **Usuarios**, **Membresías**, **Ejercicios** y **Alimentos** comparten el tratamiento de tarjetas y tablas. En las tablas de ejercicios y planes, **Desactivar** se distingue en rojo y tiene un diálogo de confirmación.

Los títulos usan **Barlow Condensed** y el texto y los controles usan **IBM Plex Sans**. Las fuentes y sus licencias OFL están en [la carpeta de tipografías del frontend](../Frontend-web/react/public/fonts).

![Panel administrativo de YourPeak en Solicitudes, con cuentas de prueba](images/panel-administrativo.png)

## Catálogos de ejercicios y alimentos

- **Ejercicios:** el administrador puede listar, consultar, crear, editar, desactivar y reactivar ejercicios. La desactivación conserva el registro con estado inactivo.
- **Alimentos:** el administrador puede listar, consultar, crear y editar alimentos. El modelo actual carece de un campo de estado y la API solo admite esas operaciones. Si se requiere ocultar alimentos conservando los registros de ingesta, queda pendiente definir esa regla y añadir soporte en el modelo y la API.

En **Agregar ejercicio** y **Editar ejercicio**, puedes seleccionar una imagen JPG o PNG de hasta 1 MB y 2048 × 2048 píxeles. La vista previa aparece en el formulario y el archivo se guarda al confirmar. Si editas el ejercicio sin seleccionar un archivo, se conserva su imagen.

Spring guarda los archivos en `imagenes-ejercicios/`, relativa a su directorio de arranque, y guarda la referencia en la columna existente `ejercicio.imagen_ruta`. Puedes configurar un directorio persistente con `YOURPEAK_IMAGENES_EJERCICIOS_DIR`. En una instalación compartida, web y Android cargan las imágenes del mismo Spring. Incluye el directorio de imágenes en las copias de seguridad junto con MySQL.

Para probar los catálogos, ejecuta [`yourpeak_datos_iniciales.sql`](../Backend-spring/database/yourpeak_datos_iniciales.sql) en tu base local `yourpeak_db`, una vez que las tablas estén creadas. El script agrega 16 ejercicios y 32 alimentos de demostración y omite los nombres que ya existen. Después, pulsa **Actualizar** en cada catálogo del panel.

## Área web del cliente

Los clientes activos con membresía vigente cuentan con menú lateral en escritorio y navegación inferior en móvil. **Mi perfil** y **Cerrar sesión** se abren desde el menú de cuenta. La interfaz usa **Barlow Condensed** para los títulos e **IBM Plex Sans** para los textos y controles. Las animaciones respetan la preferencia de movimiento reducido.

| Pantalla | Ruta | Funciones |
|---|---|---|
| Inicio | `/` | Entrenamiento de hoy o próximo, consumo nutricional de hoy, actividad reciente y última medición de peso. |
| Mi rutina | `/cliente/mi-rutina` | Planificación semanal con días disponibles y de descanso. Permite agregar o quitar ejercicios, configurar series, repeticiones o tiempo y descanso, guardar y restablecer. |
| Ejercicios | `/cliente/ejercicios` | Catálogo con búsqueda, filtros por grupo muscular y nivel, y detalle de ejecución. |
| Disponibilidad | `/cliente/disponibilidad` | Días y horarios semanales, resumen de horas y validación de rangos antes de guardar. |
| Nutrición | `/cliente/nutricion` | Diario por fecha. Permite registrar alimentos para hoy, editar cantidades y confirmar la eliminación. Muestra calorías y macros consumidos y el avance cuando hay una meta vigente. |
| Mi progreso | `/cliente/progreso` | Registro de peso, variación desde la primera medición, gráfico de evolución e historial. El gráfico aparece desde la segunda medición. |
| Mi membresía | `/mi-membresia` | Plan vigente, vencimiento, próxima renovación programada e historial de períodos. |
| Mi perfil | `/mi-perfil` | Objetivo, experiencia, nivel de actividad, peso y talla. El campo **Sexo** queda fijo tras su primer guardado. |

El catálogo **Ejercicios** y el selector de **Mi rutina** consultan los ejercicios activos en `GET /api/web/cliente/rutina/ejercicios/`.

Los 16 ejercicios del catálogo inicial tienen una ilustración en su tarjeta y en **Ver detalle → El movimiento**. Los ejercicios dinámicos muestran las posiciones de inicio y final. La plancha frontal muestra la posición de sostén. Cuando el administrador sube una imagen, esta se muestra en el catálogo y en el detalle. Los ejercicios sin ilustración conservan el ícono de mancuerna y su ficha de detalle.

### Comprobar el flujo del cliente en local

1. Inicia sesión con una cuenta de prueba activa y con membresía vigente. Completa **Mi perfil** para registrar la primera medición y permitir el cálculo de la meta nutricional.
2. Configura un día en **Disponibilidad**, agrega un ejercicio a ese día en **Mi rutina** y guarda. Comprueba que la sesión aparezca en **Inicio** cuando corresponda y abre su detalle desde **Ejercicios**.
3. En **Nutrición**, registra un alimento para hoy, cambia la cantidad y prueba la confirmación para eliminarlo. Revisa que el consumo de hoy también se refleje en **Inicio**.
4. En **Mi progreso**, registra otra medición y comprueba el gráfico y el historial. En **Mi membresía**, revisa el plan vigente y, si la cuenta tiene una renovación programada, su fecha de inicio.
5. Repite la navegación con el ancho de un teléfono y comprueba el acceso a **Mi perfil** desde el menú de cuenta.

## Endpoints de autenticación usados por Django

En el registro con contraseña se solicitan nombre, apellido, fecha de nacimiento, correo institucional y confirmación de contraseña. La fecha debe ser anterior a hoy, el correo debe pertenecer al dominio `@tecsup.edu.pe` y no estar registrado, y la contraseña debe tener entre 8 y 128 caracteres. Las cuentas anteriores pueden conservar la fecha de nacimiento vacía. El [registro con Google](desarrollo-windows.md#acceso-con-google-de-tecsup) tiene su propia configuración.

- `POST /api/auth/registro`: crea la cuenta en Spring/MySQL.
- `POST /api/auth/login`: valida el correo y la contraseña en Spring/MySQL.
- `GET /api/auth/usuarios/{idUsuario}`: Django consulta los datos del usuario con el encabezado `X-Internal-Api-Key`.

Si el login acepta las credenciales pero Django muestra que no puede cargar el perfil, comprueba que la clave interna de desarrollo coincida en `Backend-django/config/settings.py` y `Backend-spring/src/main/resources/application.properties`, y que `SPRING_API_BASE_URL` apunte al puerto donde está Spring.


## Aprobación administrativa de clientes

### Flujo y responsabilidades

1. Al registrarse, Spring crea el usuario y su perfil `CLIENTE` con estado `PENDIENTE` en MySQL. Las cuentas normales siempre comienzan como clientes; el rol administrador se asigna por separado en la tabla `administrador`.
2. El login devuelve `idUsuario`, `nombre`, `apellido`, `correo`, `rol`, `estado` y `membresiaVigente`. El campo `membresia` incluye `nombrePlan`, `duracionMeses`, `fechaInicio` y `fechaVencimiento` cuando el cliente tiene un período vigente. Los roles usados son `ADMINISTRADOR` y `CLIENTE`. Los estados de cliente incluyen `PENDIENTE`, `ACTIVO` e `INACTIVO`. El rol administrador tiene prioridad si una cuenta también tiene perfil de cliente.
3. Django conserva el `id_usuario` en su sesion SQLite. Para las rutas administrativas, Django consulta el perfil actual a Spring y exige que `rol` sea `ADMINISTRADOR`; no confia en un ID de administrador enviado por React.
4. Si el rol es valido, Django llama a Spring con `X-Internal-Api-Key` y `X-Admin-User-Id`. Spring vuelve a verificar la clave y confirma que el ID exista en la tabla `administrador` antes de listar, consultar o aprobar clientes.
5. Spring realiza en una sola transacción el cambio `PENDIENTE` -> `ACTIVO` y el registro del primer período de membresía. El administrador debe seleccionar un plan activo. Si falla el registro del período, también se revierte la aprobación.
6. La fecha de vencimiento es inclusiva: un plan de N meses cubre desde la fecha de inicio hasta `fechaInicio + N meses - 1 día`. Renovar antes del vencimiento programa el nuevo período para el día siguiente al vencimiento más lejano; si ya venció, empieza hoy. El historial conserva cada período por separado.
7. Un proceso de Spring revisa vencimientos al iniciar y cada medianoche en la zona horaria de Lima. Cuando el período inclusivo ya terminó, cambia el estado del cliente de `ACTIVO` a `INACTIVO`. Si Spring estuvo apagado a medianoche, procesa el vencimiento al volver a iniciar.
8. Desde **Clientes > Inactivos**, el administrador puede revisar el historial y renovar. La renovación registra el período y devuelve al cliente a `ACTIVO` en una sola transacción. `membresiaVigente` se conserva como dato derivado en el login.

La clave interna de desarrollo esta definida en `Backend-spring/src/main/resources/application.properties` y `Backend-django/config/settings.py`. React nunca debe recibirla ni enviarla. El navegador solo llama a Django; Django actua como intermediario entre React y Spring.

### Rutas internas de Spring

Estas rutas son llamadas servidor-a-servidor desde Django; no son endpoints para el navegador.

| Metodo | Ruta Spring | Funcion |
|---|---|---|
| GET | `/api/admin/clientes/pendientes` | Lista clientes pendientes, en orden de registro. |
| GET | `/api/admin/clientes/pendientes/{idCliente}` | Devuelve el detalle si el cliente aun esta pendiente. |
| POST | `/api/admin/clientes/{idCliente}/aprobar` | Aprueba al cliente y registra el primer período. Requiere `idPlanMembresia` y opcionalmente `observacion`. |
| GET | `/api/admin/clientes/{idCliente}/membresias` | Lista el historial de períodos del cliente. |
| POST | `/api/admin/clientes/{idCliente}/membresias` | Registra una renovación con el plan seleccionado. Requiere `idPlanMembresia` y opcionalmente `observacion`. |
| GET | `/api/admin/clientes/activos` | Lista clientes aprobados con la fecha y el estado de su período más reciente. |
| GET | `/api/admin/clientes/inactivos` | Lista clientes inactivos con la fecha y el estado de su período más reciente. |

Las tres requieren `X-Internal-Api-Key` y `X-Admin-User-Id`. Spring valida la clave y vuelve a comprobar el rol administrador en MySQL.

### Rutas que consume React

Todas las rutas usan la sesion Django existente. Las solicitudes `POST` deben incluir CSRF, igual que el resto de la API web.

| Metodo | Ruta Django | Respuesta / uso |
|---|---|---|
| GET | `/api/web/admin/clientes/pendientes/` | Lista JSON de clientes en estado `PENDIENTE`. |
| GET | `/api/web/admin/clientes/pendientes/{idCliente}/` | Detalle de un cliente que sigue pendiente. |
| POST | `/api/web/admin/clientes/{idCliente}/aprobar/` | Aprueba al cliente y le asigna el plan indicado en el JSON. |
| GET | `/api/web/admin/clientes/{idCliente}/membresias/` | Consulta el historial de membresías del cliente. |
| POST | `/api/web/admin/clientes/{idCliente}/membresias/` | Registra una renovación. |
| GET | `/api/web/admin/clientes/activos/` | Lista los clientes aprobados para administrar sus membresías. |
| GET | `/api/web/admin/clientes/inactivos/` | Lista los clientes inactivos y permite abrir su historial para renovarlos. |

Ejemplos de uso con `Frontend-web/react/src/services/auth.js`:

```js
const clientes = await request('admin/clientes/pendientes/')
const cliente = await request(`admin/clientes/pendientes/${idCliente}/`)
const resultado = await request(`admin/clientes/${idCliente}/aprobar/`, {
  idPlanMembresia: 1,
  observacion: null,
})
const historial = await request(`admin/clientes/${idCliente}/membresias/`)
const clientes = await request('admin/clientes/activos/')
const clientesInactivos = await request('admin/clientes/inactivos/')
const renovacion = await request(`admin/clientes/${idCliente}/membresias/`, {
  idPlanMembresia: 2,
  observacion: 'Renovación solicitada en administración',
})
```

El helper `request` conserva las cookies de sesion y obtiene automaticamente un token CSRF para los `POST`. No se debe llamar desde React directamente a `localhost:8080` ni copiar al frontend los encabezados internos de Spring.

### Formatos y estados esperados

La lista y el detalle contienen los campos seguros `idCliente`, `idUsuario`, `nombre`, `apellido`, `correo`, `fechaNacimiento`, `fechaAlta` y `estado`. No incluyen contrasenas ni hashes.

La aprobacion exitosa responde con este formato:

```json
{
  "detail": "El cliente fue aprobado.",
  "estado": "ACTIVO",
  "idMembresia": "1",
  "fechaInicio": "2026-11-01",
  "fechaVencimiento": "2026-11-30"
}

La lista del historial informa cada período como `PROGRAMADA`, `VIGENTE` o `VENCIDA`.
```

Maneja estos codigos en la interfaz:

- `401`: no hay una sesion valida; volver al login.
- `403`: la sesion no corresponde a un administrador; no mostrar el panel administrativo.
- `404`: el cliente no existe o ya no aparece como pendiente; actualizar la lista.
- `409`: ya no esta pendiente y no se puede aprobar otra vez; actualizar la lista.
- `503`: Spring no esta disponible o falta configuracion interna; mostrar un error reintentable.

### Flujo de aprobación en React

El flujo descrito ya esta implementado en `Frontend-web/react/src`: despues del login, React dirige administradores al panel, clientes pendientes a la pantalla de espera y clientes activos a su cuenta. El panel administrativo lista, busca, ordena y pagina solicitudes; permite abrir el detalle y aprobar. Tambien maneja expiracion de sesion, errores, estados vacios y actualizacion de la lista despues de aprobar.

La sección **Clientes** muestra las membresías de clientes aprobados y permite consultar el historial y registrar renovaciones. La sección **Membresías** permite gestionar el catálogo de planes.

## Administración de planes de membresía

### Reglas actuales del esquema

- Un plan tiene nombre unico de hasta 60 caracteres, duracion de 1 a 127 meses y estado `ACTIVO` o `INACTIVO`.
- Los planes nuevos se crean `ACTIVO`.
- Cambiar el estado a `INACTIVO` es una baja logica. No se elimina fisicamente porque `membresia` conserva una clave foranea al plan y representa periodos historicos.
- La tabla actual no tiene precio ni descripcion; el backend conserva el modelo definido en `plan_membresia` (`nombre`, `duracion_meses`, `id_tipo_estado`). Si el producto requiere precio, hay que acordar e incorporar esa columna antes de conectar la interfaz.
- La tabla `membresia` es el historial de periodos asignados/pagados y almacena fechas concretas; cambiar la duracion del catalogo no alarga periodos ya registrados. Por esta razon, el backend no permite editar la duracion despues de crear el plan.
- Las membresias historicas apuntan al plan por clave foranea. Renombrar un plan cambia el nombre que se ve al consultar tambien sus periodos antiguos. Si se necesita conservar la etiqueta original, la tabla `membresia` debera guardar una copia historica del nombre.

### Rutas para el panel administrativo

React debe llamar a Django usando la sesion web. Django vuelve a comprobar el rol administrador y reenvia a Spring usando la clave interna. Nunca enviar la clave interna desde el navegador.

| Metodo | Ruta Django | Funcion |
|---|---|---|
| GET | `/api/web/admin/planes-membresia/` | Listar planes activos e inactivos. |
| POST | `/api/web/admin/planes-membresia/` | Crear un plan activo. |
| GET | `/api/web/admin/planes-membresia/{idPlan}/` | Consultar un plan. |
| PUT | `/api/web/admin/planes-membresia/{idPlan}/` | Editar solo el nombre; la duracion del plan no se cambia. |
| PATCH | `/api/web/admin/planes-membresia/{idPlan}/estado/` | Activar o desactivar con `{ "estado": "ACTIVO" }` o `{ "estado": "INACTIVO" }`. |

El cuerpo de alta usa `{ "nombre": "Plan mensual", "duracionMeses": 1 }`; el cuerpo de edicion usa `{ "nombre": "Plan mensual actualizado" }`. La duracion queda fija al crear el plan, para que futuras ediciones no cambien las condiciones compradas por clientes. Para ofrecer otra duracion se crea otro plan. La respuesta incluye `idPlanMembresia`, `nombre`, `duracionMeses` y `estado`. Las escrituras deben incluir el token CSRF de Django. Spring tambien comprueba la API key y el rol contra la tabla `administrador`.

Las rutas servidor-a-servidor de Spring son `GET/POST /api/admin/planes-membresia`, `GET/PUT /api/admin/planes-membresia/{idPlan}` y `PATCH /api/admin/planes-membresia/{idPlan}/estado`.

Para probar Spring directamente con Postman, usa `X-Internal-Api-Key` y `X-Admin-User-Id`; esa clave solo se comparte entre backends y nunca se incluye en React. Django toma el ID de usuario de la sesion, consulta su rol actual en Spring y pasa la identidad validada. Spring vuelve a comprobar la clave y que el ID exista en la tabla `administrador`.

### Respuestas y errores

- `201 Created`: plan creado correctamente y con estado `ACTIVO`.
- `200 OK`: consulta, edicion o cambio de estado completado.
- `400 Bad Request`: nombre o duracion invalidos, o estado distinto de `ACTIVO`/`INACTIVO`.
- `401 Unauthorized`: la sesion Django no existe o vencio.
- `403 Forbidden`: el usuario no es administrador o falta/es incorrecta la clave interna de Spring.
- `404 Not Found`: no existe el plan indicado.
- `409 Conflict`: ya existe un plan con ese nombre.
- `503 Service Unavailable`: Django no puede comunicarse con Spring.


### Interfaz web de planes de membresía

Spring implementa el catálogo con JPA, DTOs, validaciones y un servicio transaccional. Django valida sesión y rol, conserva el `201 Created` al registrar un plan y aplica CSRF a las escrituras. Los cambios en el catálogo conservan la relación con los períodos de membresía existentes.

Accede con una cuenta administradora desde **http://localhost:5173/login** y selecciona **Membresías** en el menú. La pantalla utiliza la ruta `/admin/membresias`. Mantén MySQL, Spring Boot, Django y React ejecutándose; utiliza la misma cuenta administradora preparada en la sección de aprobación de usuarios.

Funciones disponibles:

- Listar los planes y consultar los totales de activos e inactivos.
- Buscar por nombre o número de plan, filtrar por estado y recorrer páginas de ocho resultados.
- Crear un plan indicando nombre y duración en meses; comienza con estado ACTIVO.
- Consultar el detalle y editar únicamente el nombre.
- Desactivar y reactivar planes mediante una confirmación explícita.
- Actualizar el catálogo y mostrar estados vacíos, errores recuperables y vencimiento de sesión.

El nombre es obligatorio, único y admite hasta 60 caracteres. La duración debe ser un entero entre 1 y 127 meses y queda fija después del alta. Renombrar un plan también cambia el nombre visible en las membresías históricas vinculadas. Desactivar es una baja lógica: conserva el plan y sus periodos históricos.

Esta pantalla administra el catálogo de planes; no asigna membresías a clientes ni registra pagos. No incluye precio ni descripción porque el backend actual no dispone de esos campos. Esta etapa no requiere volver a importar el esquema ni eliminar la base existente que ya utiliza el backend de planes.

### Organización del frontend

Dentro de `Frontend-web/react`:

- `src/components/AdminLayout.jsx`: navegación y estructura compartidas por Usuarios y Membresías.
- `src/pages/MembershipPlans.jsx` y su CSS: listado, filtros, paginación y resumen de planes.
- `src/components/PlanDialog.jsx`: detalle, formularios y confirmación del cambio de estado.
- `src/services/memberships.js`: operaciones de planes a través de Django.
- `src/services/auth.js`: sesión y protección CSRF compartidas, incluidos POST, PUT y PATCH.
- `tests/auth.test.js`: pruebas del helper HTTP, ejecutables con `npm test` sin instalar dependencias adicionales.

La identidad del administrador y la autorización se comprueban en los servidores. React no envía claves internas ni permite escoger permisos desde los formularios.

### Prueba del flujo de planes

1. Inicia sesión como administrador y abre Membresías.
2. Crea un plan de prueba con un nombre único y una duración de 3 meses. Debe aparecer ACTIVO.
3. Consulta su detalle y cambia el nombre. La duración debe conservarse.
4. Intenta crear otro plan con el mismo nombre: debe mostrarse el conflicto sin duplicarlo.
5. Abre Desactivar y pulsa Cancelar: el estado debe mantenerse. Después confirma la desactivación y comprueba que aparece INACTIVO.
6. Filtra por Inactivos, reactiva el plan y verifica que vuelve a ACTIVO.
7. Recarga la página para comprobar los datos persistidos y vuelve a Usuarios para verificar la navegación.

Verificación realizada: compilación y análisis del frontend sin errores, cuatro pruebas del helper HTTP y pruebas en navegador con datos simulados para validaciones, creación, edición, activación/desactivación, cancelación, filtros, paginación, rutas, permisos y errores. También se volvió a comprobar el flujo de aprobación de usuarios. Las pruebas con datos simulados no modifican MySQL; el flujo anterior permite validar la instalación local de cada integrante.

### API web de Django

| Método | Ruta | Función |
|---|---|---|
| GET | `/api/web/csrf/` | Obtener el token CSRF del formulario. |
| POST | `/api/web/registro/` | Registrar la cuenta mediante Spring. |
| POST | `/api/web/login/` | Validar las credenciales y crear la sesión web. |
| GET | `/api/web/perfil/` | Consultar el perfil de la sesión actual. |
| POST | `/api/web/logout/` | Cerrar la sesión. |
| GET | `/api/web/admin/clientes/pendientes/` | Listar clientes pendientes; requiere administrador. |
| GET | `/api/web/admin/clientes/pendientes/{idCliente}/` | Consultar el detalle de un cliente pendiente; requiere administrador. |
| POST | `/api/web/admin/clientes/{idCliente}/aprobar/` | Aprobar un cliente pendiente; requiere administrador y CSRF. |
| GET | `/api/web/admin/clientes/{idCliente}/membresias/` | Consultar sus períodos; requiere administrador. |
| POST | `/api/web/admin/clientes/{idCliente}/membresias/` | Registrar una renovación; requiere administrador y CSRF. |
| GET | `/api/web/admin/clientes/activos/` | Listar clientes aprobados y estado de su membresía; requiere administrador. |
| GET | `/api/web/admin/clientes/inactivos/` | Listar clientes inactivos para renovarlos; requiere administrador. |

Las operaciones de escritura requieren CSRF. Las contraseñas y los identificadores de sesión no se guardan en `localStorage`.

### Verificación

Desde `Frontend-web/react`:

```powershell
npm run build
npm run lint
npm test
```

Desde `Backend-django`:

```powershell
.\.venv\Scripts\python.exe manage.py test cuentas
```

Desde `Backend-spring`, con Java 21:

```powershell
.\mvnw.cmd test
```


## Acceso según rol y estado

Todos utilizan el mismo login: **http://localhost:5173/login**.

| Cuenta | Pantalla mostrada |
|---|---|
| Administrador | Panel de usuarios en `/admin/usuarios`. |
| Cliente PENDIENTE | Pantalla de espera en `/pendiente` con el diseño del login y registro, y opciones para consultar el estado y cerrar sesión. |
| Cliente ACTIVO con membresía vigente | Inicio del cliente en `/`, con acceso a Mi perfil y Mi membresía. |
| Cliente INACTIVO o sin acceso habilitado | Mensaje para consultar con la administración. |

El registro público siempre crea una cuenta cliente PENDIENTE. El login permite comprobar las credenciales y consultar ese estado, pero no activa la cuenta. El cliente deja de ver la pantalla de espera después de que un administrador lo aprueba y vuelve a consultar su estado o inicia sesión de nuevo.

Entrar directamente a `/admin/usuarios` no concede permisos. Django obtiene el ID del usuario desde su sesión y comprueba el rol con Spring; Spring también valida al administrador antes de listar, consultar o aprobar. React no envía la clave interna ni decide quién es administrador.

## Preparar el primer administrador

Las cuentas y sus roles pertenecen a la base MySQL de cada computadora: descargar el repositorio no copia los usuarios de otro integrante.

1. Crea una cuenta de prueba desde el registro web y conserva su contraseña.
2. En SQLyog o MySQL Workbench, asigna a esa cuenta el rol administrador. Sustituye `CORREO_ADMIN_LOCAL@tecsup.edu.pe` por el correo exacto de la cuenta que administrará esta instalación local:

```sql
INSERT INTO yourpeak_db.administrador (id_usuario)
SELECT u.id_usuario
FROM yourpeak_db.usuario u
WHERE u.correo = 'CORREO_ADMIN_LOCAL@tecsup.edu.pe'
  AND NOT EXISTS (
    SELECT 1
    FROM yourpeak_db.administrador a
    WHERE a.id_usuario = u.id_usuario
  );
```

3. Comprueba la asignación:

```sql
SELECT u.id_usuario, u.nombre, u.correo
FROM yourpeak_db.administrador a
JOIN yourpeak_db.usuario u ON u.id_usuario = a.id_usuario;
```

4. Cierra cualquier sesión abierta e inicia sesión con esa cuenta en el login de React. Se abrirá el panel administrativo.

Ejecuta este procedimiento con una cuenta de prueba de la instalación que estés preparando. El formulario público no permite elegir el rol administrador. Aunque la cuenta conserve el perfil de cliente creado durante el registro, el rol administrador tiene prioridad: queda excluida de la lista de pendientes y el backend rechaza aprobarla como cliente.

## Prueba completa del flujo

1. Mantén MySQL, Spring Boot, Django y React ejecutándose.
2. Registra un cliente distinto de la cuenta administradora.
3. Inicia sesión como cliente: debe aparecer PENDIENTE de aprobación.
4. Cierra sesión y entra como administrador.
5. En Usuarios, busca al cliente, pulsa Revisar y confirma Aprobar usuario.
6. Cierra la sesión administrativa y entra de nuevo como cliente: debe mostrarse su cuenta activa.

Para confirmar el estado guardado, sustituye el correo en esta consulta:

```sql
SELECT u.nombre, u.apellido, u.correo, e.nombre AS estado
FROM yourpeak_db.usuario u
JOIN yourpeak_db.cliente c ON c.id_usuario = u.id_usuario
JOIN yourpeak_db.tipo_estado e ON e.id_tipo_estado = c.id_tipo_estado
WHERE u.correo = 'CORREO_CLIENTE_LOCAL@tecsup.edu.pe';
```

El resultado debe mostrar ACTIVO. No es necesario borrar la base ni volver a importar el esquema para esta etapa: las tablas de roles y estados ya existen.

### Verificaciones registradas durante la implementación

- Compilación y análisis del frontend mediante `npm run build` y `npm run lint`.
- La implementación de la aprobación registró 16 pruebas de Django y 12 de Spring. Cubrieron sesión, rol, CSRF y exclusión de cuentas administradoras.
- Las pruebas de navegador con datos simulados cubrieron búsqueda, paginación, detalle, cancelación, aprobación y conflictos.
- La comprobación manual con MySQL local recorrió registro, espera, aprobación y acceso como cliente activo.
- `PlanMembresiaServiceTests` y `PlanMembresiaApiTests` cubren el CRUD de planes y sus validaciones, incluidos el rol, nombres duplicados y cambios de estado.

Las pruebas automáticas de Spring usan H2 y las de Django usan una base de pruebas.

## Pruebas de la app

Desde `Mobile`:

```powershell
.\gradlew.bat testDebugUnitTest
```

Comprueban las validaciones (mismas reglas que Spring) y cómo la app interpreta las respuestas de Spring (login correcto, 401, 400 con errores por campo y servidor apagado).

## Generación de rutinas con IA

En **Mi rutina**, el botón **Generar con IA** propone una rutina semanal según el perfil del cliente (objetivo, nivel, actividad, sexo, peso y talla), sus días disponibles y los ejercicios activos de su nivel. La propuesta solo se muestra en el editor: no se guarda hasta pulsar **Guardar rutina**, y los ejercicios generados quedan con origen `IA`.

El generador es híbrido:

- **Gemini:** si Spring tiene una clave, pide la rutina a la API de Gemini. El prompt no incluye nombre, correo ni fecha de nacimiento, y Spring descarta ejercicios fuera del catálogo, días no disponibles y valores fuera de rango.
- **Reglas:** si no hay clave, Gemini falla, responde algo inválido o se alcanza el límite diario, Spring arma la rutina con reglas (cuerpo completo, empuje/tirón/pierna o torso/pierna según los días) y ajusta los ejercicios a la duración de cada día.

La respuesta indica en `fuente` si se usó `GEMINI` o `REGLAS`. Para activar Gemini, crea una clave gratuita en Google AI Studio y define estas variables antes de arrancar Spring (nunca escribas la clave en el repositorio):

```powershell
$env:GEMINI_API_KEY = "tu_clave"
$env:GEMINI_MODEL = "gemini-2.5-flash"   # opcional
$env:IA_LIMITE_DIARIO = "5"              # opcional, generaciones con Gemini por cliente y día
```

Antes de usarlo, comprueba en la documentación de Google el nombre del modelo, la cuota gratuita y sus condiciones de uso de datos.

Rutas: React llama a `POST /api/web/cliente/rutina/generar/` (Django, con sesión y CSRF) y Django llama a `POST /api/cliente/rutina/generar` en Spring con la clave interna.

[Volver al README](../README.md)
