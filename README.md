# YourPeak

YourPeak es una plataforma web y móvil de gestión de gimnasio. El personal administra clientes y membresías, mientras los clientes consultan su plan y hacen seguimiento de su entrenamiento, progreso y alimentación.

## Guías

| Quiero… | Dónde empezar |
|---|---|
| Ejecutar el proyecto en mi PC con Windows | [Desarrollo local en Windows](docs/desarrollo-windows.md) |
| Usar el inicio de sesión con Google en web o Android | [Acceso con Google de Tecsup](docs/desarrollo-windows.md#acceso-con-google-de-tecsup) |
| Instalar la aplicación en un servidor para una demostración | [Despliegue en Ubuntu Server](docs/despliegue.md) |
| Consultar rutas de la API, reglas y pruebas | [Referencia técnica](docs/referencia-tecnica.md) |

## Funcionalidades

- **Administración web.** Revisión de solicitudes de acceso, gestión de clientes, planes y periodos de membresía, y mantenimiento de los catálogos de ejercicios y alimentos.
- **Cliente web y Android.** Consulta de membresías, disponibilidad, rutinas, catálogo de ejercicios, seguimiento del entrenamiento, progreso y nutrición.
- **Integraciones.** Acceso con Google de Tecsup y herramientas de IA para rutinas, consultas de entrenamiento y sugerencias de comida.

## Arquitectura

La web usa React con Vite para el desarrollo. React consume la API web de Django, que gestiona las sesiones con SQLite y se comunica con Spring Boot. La app Android, desarrollada con Kotlin y Jetpack Compose, consume directamente la API REST de Spring Boot. Spring Boot aplica las reglas de negocio y usa MySQL para las cuentas, membresías y registros del cliente.

| Carpeta | Módulo |
|---|---|
| [Frontend-web/react](Frontend-web/react) | Interfaz web de clientes y administración |
| [Backend-django](Backend-django) | API web y sesiones |
| [Backend-spring](Backend-spring) | API REST, lógica de negocio y datos SQL |
| [Mobile](Mobile) | Aplicación Android |

![Pantalla de inicio web de YourPeak](docs/images/inicio-publico.jpg)
