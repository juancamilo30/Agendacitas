# AgendaCitas — Documento del Proyecto

**Proyecto:** Sistema de agenda de citas
**Autor:** Camilo Castilla
**Tipo:** Aplicación de escritorio
**Repositorio:** https://github.com/juancamilo30/Agendacitas

---

## 1. Descripción general

AgendaCitas es un programa de escritorio que permite a un negocio pequeño (un consultorio, una peluquería, un taller, etc.) llevar el control de sus **clientes** y de las **citas** que tiene con ellos.

En lugar de anotar las citas en un cuaderno o en hojas sueltas, el encargado puede registrar a sus clientes, agendarles citas, ver cuáles están pendientes y sacar un reporte en PDF, todo desde un mismo lugar.

## 2. Problema que resuelve

Cuando las citas se manejan a mano es común que:

- se agenden **dos citas a la misma hora** por error,
- se pierdan los datos de contacto de los clientes,
- no se sepa qué citas ya se atendieron y cuáles se cancelaron,
- sea difícil tener un resumen para imprimir o compartir.

AgendaCitas resuelve estos problemas guardando la información de forma ordenada y avisando cuando hay un cruce de horario.

## 3. Objetivos

**Objetivo general**
Desarrollar una aplicación de escritorio que permita gestionar clientes y citas de forma sencilla, segura y organizada.

**Objetivos específicos**
- Permitir el acceso solo a usuarios registrados mediante usuario y contraseña.
- Registrar, consultar, modificar y eliminar clientes.
- Agendar citas para cada cliente, evitando que dos citas queden a la misma fecha y hora.
- Manejar el estado de cada cita (pendiente, confirmada, completada o cancelada).
- Generar reportes de las citas en formato PDF.

## 4. ¿Quién lo usa?

El programa está pensado para la persona que administra la agenda del negocio (dueño, recepcionista o secretaria). Esa persona entra con su usuario y contraseña y desde ahí maneja toda la información.

## 5. Características principales

| Función | Qué permite hacer |
|---|---|
| **Inicio de sesión** | Solo entra quien tenga usuario y contraseña. Si la clave es incorrecta, el programa no deja entrar y la ventana se sacude como aviso. |
| **Menú principal** | Pantalla de inicio con una barra lateral para ir a Personas, Citas o Salir, y un fondo animado que reacciona al mouse. |
| **Gestión de personas (clientes)** | Registrar clientes con nombre, correo y teléfono; verlos en una tabla; corregir sus datos o eliminarlos. |
| **Gestión de citas** | Agendar una cita escogiendo el cliente, la fecha, la hora y el motivo; modificarla o eliminarla. |
| **Control de cruces** | Si ya hay una cita para ese día y hora, el programa avisa y no permite guardar otra. Las citas canceladas no ocupan el horario. |
| **Estados de la cita** | Cada cita puede estar *Pendiente*, *Confirmada*, *Completada* o *Cancelada*, y en la tabla se distinguen por color. |
| **Reporte en PDF** | Exporta las citas a un PDF, ya sea todas o solo las de un estado. El reporte incluye fecha de generación, tabla de citas y un resumen por estado. |
| **Cerrar sesión** | El botón *Salir* muestra un mensaje de despedida y cierra el programa. |

## 6. Reglas y validaciones

- Para guardar un cliente se deben llenar nombre, correo y teléfono.
- La fecha de la cita debe tener el formato **AAAA-MM-DD** (por ejemplo, 2026-12-10).
- La hora debe tener el formato **HH:mm** (por ejemplo, 14:30).
- Toda cita debe tener un motivo.
- No se puede agendar una cita si no hay clientes registrados.
- No pueden existir dos citas activas a la misma fecha y hora.
- Antes de eliminar un cliente o una cita, el programa pide confirmación.
- Si se elimina un cliente, también se eliminan sus citas, para no dejar citas "huérfanas".

## 7. Herramientas utilizadas

| Herramienta | Para qué se usó |
|---|---|
| **Java** | Lenguaje de programación del proyecto. |
| **Java Swing** | Creación de las ventanas, botones y tablas. |
| **NetBeans** | Entorno donde se desarrolló el proyecto. |
| **SQLite** | Base de datos donde se guardan clientes, citas y usuarios. Es un solo archivo, no necesita instalar un servidor ni internet. |
| **sqlite-jdbc** | Librería que conecta Java con la base de datos SQLite. |
| **OpenPDF** | Librería para generar los reportes en PDF. |
| **Git y GitHub** | Control de versiones y publicación del código. |

## 8. Organización del proyecto

El código está dividido en carpetas (paquetes), cada una con una tarea:

| Carpeta | Qué contiene |
|---|---|
| `modelo` | La forma de los datos: qué información tiene un cliente y una cita. |
| `dao` | Todo lo que guarda, consulta, modifica y elimina información en la base de datos. |
| `vista` | Las ventanas que ve el usuario: inicio de sesión, menú, clientes y citas. |
| `conexion` | La conexión con la base de datos. Además crea las tablas automáticamente la primera vez. |
| `reporte` | La generación del reporte en PDF. |
| `principal` | El punto de arranque del programa. |

Separarlo así hace que el programa sea más ordenado y fácil de corregir: si hay un problema con las ventanas se revisa `vista`, si es con los datos se revisa `dao`.

## 9. Base de datos

La información se guarda en el archivo `bd_personas.db`, que **se crea solo** la primera vez que se abre el programa. El script con la estructura está en [`script_bd.sql`](script_bd.sql).

Tiene tres tablas:

| Tabla | Qué guarda |
|---|---|
| **Persona** | Los clientes: id, nombres, correo y teléfono. |
| **Cita** | Las citas: id, cliente al que pertenece, fecha, hora, motivo y estado. |
| **Usuario** | Quienes pueden entrar al programa: nombre, contraseña y rol. |

**Relación:** un cliente puede tener muchas citas, y cada cita pertenece a un solo cliente.

```mermaid
erDiagram
    Persona ||--o{ Cita : "tiene"
    Persona {
        int id
        text nombres
        text correo
        text telefono
    }
    Cita {
        int id
        int persona_id
        text fecha
        text hora
        text motivo
        text estado
    }
    Usuario {
        int id
        text nombre
        text clave
        text rol
    }
```

## 10. Cómo instalar y ejecutar

**Requisitos:** tener instalado Java (JDK 25) y NetBeans.

1. Descargar el proyecto desde GitHub (botón **Code → Download ZIP**) y descomprimirlo.
2. En NetBeans: **File → Open Project** y seleccionar la carpeta `Agendacitas`.
3. Ejecutar con **Run Project** (F6).
4. Iniciar sesión con:
   - **Usuario:** `admin`
   - **Contraseña:** `admin123`

Las librerías necesarias ya vienen incluidas en la carpeta `lib`, no hay que descargar nada más.

## 11. Guía rápida de uso

1. **Entrar:** escribir usuario y contraseña y pulsar *Entrar* (o Enter).
2. **Registrar un cliente:** en el menú, *Personas* → llenar nombre, correo y teléfono → *Guardar*.
3. **Editar o eliminar un cliente:** hacer clic sobre él en la tabla → cambiar los datos → *Actualizar*, o pulsar *Eliminar*.
4. **Agendar una cita:** en el menú, *Citas* → escoger el cliente, la fecha, la hora, el motivo y el estado → *Guardar*.
5. **Cambiar el estado de una cita:** hacer clic sobre ella en la tabla → elegir el nuevo estado → *Actualizar*.
6. **Sacar un reporte:** en *Citas* → *Exportar PDF* → elegir qué citas incluir → escoger dónde guardarlo. Al final el programa ofrece abrirlo.
7. **Salir:** botón *Salir* del menú.

## 12. Limitaciones y mejoras futuras

Como toda primera versión, el programa tiene aspectos que se pueden mejorar:

- **Cambiar la contraseña desde el programa.** Hoy se cambia directamente en la base de datos.
- **Permisos por tipo de usuario.** Todos los usuarios pueden hacer lo mismo; se podría limitar lo que hace, por ejemplo, una recepcionista.
- **Contraseñas cifradas** para mayor seguridad.
- **Duración de las citas.** Hoy se valida el cruce por hora exacta; se podría indicar cuánto dura cada cita.
- **Recordatorios** por correo a los clientes antes de su cita.
- **Calendario visual** para escoger la fecha en lugar de escribirla.

## 13. Conclusión

AgendaCitas cumple con el objetivo de organizar los clientes y las citas de un negocio pequeño de forma sencilla. Permite registrar y consultar la información, evita errores comunes como agendar dos citas a la misma hora y genera reportes listos para imprimir o compartir. Además, al usar una base de datos en un solo archivo, funciona en cualquier computador sin instalar programas adicionales ni depender de internet.
