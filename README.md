# AgendaCitas

Sistema de escritorio para gestionar las citas de clientes, hecho en **Java (Swing)** con una base de datos **SQLite**.

📄 **[Documento del proyecto: características generales, objetivos, base de datos y guía de uso](Documento_Proyecto.md)**
🗄️ **[Script de la base de datos](script_bd.sql)**

## Funcionalidades

- **Inicio de sesión** con usuario y contraseña.
- **Menú principal** con barra lateral y fondo animado de partículas interactivo.
- **Personas (clientes):** crear, ver, editar y eliminar. Al eliminar una persona también se borran sus citas.
- **Citas:** agendar citas para cada persona, con:
  - validación de fecha (`AAAA-MM-DD`) y hora (`HH:mm`),
  - control de cruces de horario (no permite dos citas activas a la misma fecha y hora),
  - estados: Pendiente, Confirmada, Completada y Cancelada,
  - exportación a **PDF**, con filtro por estado.
- **Salir** con mensaje de cierre de sesión.

## Requisitos

- JDK 25 (el proyecto está configurado con `javac.source=25`)
- NetBeans (proyecto Ant). También se puede compilar desde la consola.

Librerías incluidas en la carpeta `lib/`:

| Librería | Uso |
|---|---|
| `sqlite-jdbc-3.51.0.0.jar` | Driver JDBC de SQLite |
| `openpdf-3.0.3.jar` | Generación del reporte PDF |

## Cómo ejecutarlo

### Desde NetBeans
1. `File > Open Project` y seleccionar la carpeta `Agendacitas`.
2. Ejecutar con **Run Project** (F6). La clase principal es `principal.Main`.

### Desde la consola (PowerShell, en la carpeta del proyecto)
```powershell
javac -encoding UTF-8 -d build/classes -cp "lib/*" (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "build/classes;lib/*" principal.Main
```

### Acceso
| Usuario | Contraseña |
|---|---|
| `admin` | `admin123` |

## Base de datos

La primera vez que se ejecuta, la aplicación crea el archivo `bd_personas.db` con las tablas `Persona`, `Cita` y `Usuario`, y el usuario administrador. El script equivalente está en [`script_bd.sql`](script_bd.sql).

## Estructura del proyecto

```
src/
├── conexion/   Conexion.java          → conexión a SQLite y creación de tablas
├── modelo/     Persona.java, Cita.java → clases modelo
├── dao/        PersonaDAO.java, CitaDAO.java, UsuarioDAO.java → acceso a datos (CRUD)
├── vista/      LoginForm, MenuPrincipal, PersonaForm, CitaForm,
│               Estilo (estilos comunes), FondoAnimado (animación del menú)
├── reporte/    ReporteCitasPDF.java   → exportación de citas a PDF
└── principal/  Main.java (punto de entrada), PruebaCitas.java (prueba por consola)
```
