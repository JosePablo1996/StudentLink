🔗 StudentLink: Sistema de Gestión de Estudiantes
<!-- Breve descripción del proyecto. -->
StudentLink es una aplicación móvil de gestión integral de estudiantes desarrollada bajo el paradigma Android y siguiendo una Arquitectura Limpia (MVVM). El objetivo es ofrecer operaciones CRUD completas y eficientes, garantizando una sincronización robusta con un backend en la nube.
✨ Características Clave
Icono
Funcionalidad
Descripción
🎯
CRUD Completo
Permite la Creación, Lectura, Actualización y Eliminación de registros de estudiantes.
🖼️
Gestión de Perfiles
Funcionalidad para la subida y correcta visualización de fotos de perfil.
⚡
Validación en Tiempo Real
Asegura la calidad e integridad de los datos antes de su persistencia en el backend.
🎨
UI Moderna
Interfaz de usuario intuitiva y atractiva implementada con Material Design 3.
☁️
Sincronización en la Nube
Persistencia de datos en una base de datos PostgreSQL remota.
🔄
Manejo de Estados
Gestión eficiente de los estados de carga, error y éxito para una experiencia fluida (UX).

✨ Características Clave
Icono

Funcionalidad

Descripción

🎯

CRUD Completo

Permite la Creación, Lectura, Actualización y Eliminación de registros de estudiantes.

🖼️

Gestión de Perfiles

Funcionalidad para la subida y correcta visualización de fotos de perfil.

⚡

Validación en Tiempo Real

Asegura la calidad e integridad de los datos antes de su persistencia en el backend.

🎨

UI Moderna

Interfaz de usuario intuitiva y atractiva implementada con Material Design 3.

☁️

Sincronización en la Nube

Persistencia de datos en una base de datos PostgreSQL remota.

🔄

Manejo de Estados

Gestión eficiente de los estados de carga, error y éxito para una experiencia fluida (UX).

🏗️ Arquitectura del Proyecto
El proyecto está diseñado sobre el patrón MVVM (Model-View-ViewModel), lo que garantiza la separación de responsabilidades, facilita las pruebas unitarias y simplifica el mantenimiento a largo plazo.

Estructura de Capas
El proyecto se divide en las siguientes capas lógicas:

UI Layer (Jetpack Compose): Responsable de la vista y las interacciones del usuario. Es reactiva y declarativa.

ViewModel Layer: Contiene la lógica de presentación y el estado de la UI, orquestando la comunicación con la capa de Repositorio.

Repository Layer: Abstrae las fuentes de datos. Se encarga de decidir si acceder a la caché local o al servicio de red remoto, proveyendo una API limpia al ViewModel.

Data Layer: Contiene los modelos de datos (entidades) y la implementación de las fuentes de datos remotas (API) y locales.

🛠️ Stack Tecnológico
Componente

Herramienta/Librería

Propósito

Frontend

Kotlin, Android Jetpack Compose

Desarrollo de la interfaz de usuario.

Asincronía

Coroutines & Flow

Gestión de operaciones asíncronas y programación reactiva.

Gestión de Estado

ViewModel & LiveData

Manejo del estado de la UI y del ciclo de vida.

Backend

FastAPI (Python)

Creación del servidor de API RESTful.

Base de Datos

Supabase Postgres

Base de datos relacional para la persistencia en la nube.

Red

Retrofit2

Cliente HTTP seguro para la comunicación con el backend (FastAPI).

Imágenes

Coil

📂 Estructura de Directorios
.
└── app/src/main/kotlin/com/example/studentlink/
    ├── data/             # Modelos, API definitions, Repositorios (Lógica de acceso)
    │   ├── api/          
    │   ├── model/        
    │   └── repository/   
    ├── ui/               # Pantallas y Componentes de Compose
    │   ├── screens/      
    │   └── components/   
    └── viewmodel/        # Lógica de negocio (View Models)
        └── StudentViewModel 

➡️ Flujo de Datos (Ciclo CRUD Típico)
UI → ViewModel: El usuario inicia una acción (ej. presiona "Guardar").

ViewModel → Repository: El ViewModel delega la tarea de persistencia al Repositorio.

Repository → FastAPI: El Repositorio realiza la llamada HTTP al servidor de API.

FastAPI → Supabase: El servidor de Python interactúa con la base de datos PostgreSQL.

Respuesta de Vuelta: Los datos o la confirmación viajan de regreso (Supabase → FastAPI → Repository).

ViewModel → UI: El ViewModel recibe la actualización y la propaga a la UI, la cual se refresca reactivamente.

👤 Autor
Desarrollado por Jose Pablo Miranda Quintanilla.
