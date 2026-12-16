# SIGEP-911 · Arquitectura y diseno

## 1. Alcance

SIGEP-911 es una aplicacion de escritorio para la gestion interna de los bienes publicos
inventariables de la Coordinacion Regional de Bienes del VEN 9-1-1 Lara. Permite registrar,
clasificar, ubicar, asignar, trasladar, mantener, inspeccionar, prestar, documentar y
desincorporar bienes, con trazabilidad de las operaciones y control de acceso por roles.

Quedan fuera del alcance:

- Sustituir los sistemas oficiales de registro patrimonial o SUDEBIP.
- Emitir documentos con aprobacion legal automatica.
- Contabilidad patrimonial, depreciacion contable oficial o integracion fiscal.
- Operacion multiusuario en red, servidor central o aplicacion web.
- Firma electronica, tramitacion externa o interoperabilidad institucional.

El Informe Consolidado de Requerimientos y Marco Legal fue incorporado al proyecto despues
de la primera version. El Informe de Continuidad no estaba disponible. Las reglas que
dependen de datos oficiales no confirmados (catalogo SUDEBIP, formatos, responsables) quedan
documentadas como decisiones pendientes. Ver `03-decisiones-pendientes.md`.

## 2. Requerimientos funcionales

| Codigo | Requerimiento | Estado |
|---|---|---|
| RF-01 | Autenticación con usuario, contraseña, bloqueo por intentos y cambio obligatorio de contraseña para el administrador inicial. Las cuentas son creadas por el Administrador desde el módulo Usuarios | Implementado |
| RF-02 | Tres roles con permisos aplicados en la capa de servicio | Implementado |
| RF-03 | Inicio con seis tarjetas de modulo, navegacion lateral por modulo e historial | Implementado |
| RF-04 | Registro, edicion, consulta y busqueda de bienes inventariables | Implementado |
| RF-05 | Codigo patrimonial de 9 digitos con estructura 3+2+4, historial de cambios y no reutilizacion | Implementado; catalogo oficial SUDEBIP pendiente de confirmar |
| RF-06 | Catalogos de categorias y subcategorias | Implementado |
| RF-07 | Sedes, departamentos y ubicaciones jerarquicas | Implementado |
| RF-08 | Personas con los tres tipos de responsabilidad | Implementado |
| RF-09 | Asignaciones con acta, aprobacion, cierre e historial | Implementado |
| RF-10 | Movimientos y traslados con actualizacion de ubicacion | Implementado |
| RF-11 | Mantenimiento preventivo y correctivo con estados | Implementado |
| RF-12 | Inspecciones con condicion, resultado y proxima fecha | Implementado |
| RF-13 | Prestamos y comodatos con aprobacion y devolucion | Implementado |
| RF-14 | Expedientes y documentos adjuntos almacenados como archivos | Implementado |
| RF-15 | Desincorporaciones con expediente, revision, aprobacion y ejecucion | Implementado |
| RF-16 | Reportes PDF/XLSX e inventario trimestral | Implementado |
| RF-17 | Usuarios, configuracion y respaldos restaurables | Implementado |
| RF-18 | Auditoria de operaciones criticas | Implementado |

## 3. Requerimientos no funcionales

- Java 21, Swing, FlatLaf, Maven, SQLite y JDBC; sin servicios externos.
- Funcionamiento local y sin Internet.
- Interfaz en espanol, legible, con pantalla de inicio por tarjetas, navegacion lateral
  contextual por modulo y jerarquia visual.
- Separacion estricta entre interfaz, servicios, repositorios y base de datos.
- Contrasenas con PBKDF2-HMAC-SHA256, salt aleatorio y comparacion en tiempo constante.
- Claves foraneas activas en cada conexion y transacciones en operaciones multi-tabla.
- Migraciones versionadas y registradas en `esquema_version`.
- Documentos pesados fuera de SQLite; solo se guardan rutas y metadatos.
- Respaldos ZIP con base de datos, documentos y manifiesto.
- Pruebas automatizadas con JUnit 5 y base temporal por metodo.
- Mensajes de error claros sin exponer detalles sensibles.

## 4. Roles y matriz de permisos

La matriz se implementa en `security/PoliticaRoles.java`. Los servicios llaman a
`exigir(Permiso...)` antes de operar. La interfaz tambien oculta acciones no permitidas, pero
la proteccion real esta en la capa de servicio.

| Modulo / operacion | Administrador | Jefe de Bienes | Asistente |
|---|---|---|---|
| Inicio: consultar | Si | Si | Si |
| Bienes: consultar | Si | Si | Si |
| Bienes: registrar | Si | Si | Si |
| Bienes: editar | Si | Si | Si |
| Bienes: desincorporar | Si | Si | No |
| Catalogo: consultar | Si | Si | Si |
| Catalogo: gestionar | Si | Si | No |
| Ubicaciones: consultar | Si | Si | Si |
| Ubicaciones: gestionar | Si | Si | No |
| Personas: consultar | Si | Si | Si |
| Personas: gestionar | Si | Si | No |
| Asignaciones: consultar | Si | Si | Si |
| Asignaciones: preparar | Si | Si | Si |
| Asignaciones: cerrar | Si | Si | No |
| Asignaciones: autorizar | Si | Si | No |
| Movimientos: consultar | Si | Si | Si |
| Movimientos: registrar | Si | Si | Si |
| Mantenimiento: consultar | Si | Si | Si |
| Mantenimiento: gestionar | Si | Si | No |
| Inspecciones: consultar | Si | Si | Si |
| Inspecciones: gestionar | Si | Si | No |
| Prestamos: consultar | Si | Si | Si |
| Prestamos: preparar | Si | Si | Si |
| Prestamos: cerrar / autorizar | Si | Si | No |
| Expedientes: consultar | Si | Si | Si |
| Expedientes: gestionar | Si | Si | Si |
| Expedientes: cerrar o archivar | Si | Si | No |
| Documentos: adjuntar | Si | Si | Si |
| Documentos: eliminar | Si | Si | No |
| Desincorporaciones: consultar | Si | Si | Si |
| Desincorporaciones: solicitar | Si | Si | Si |
| Desincorporaciones: autorizar / ejecutar | Si | Si | No |
| Reportes: consultar y exportar | Si | Si | Si |
| Usuarios: administrar | Si | No | No |
| Configuracion: consultar | Si | Si | Si |
| Configuracion: modificar | Si | No | No |
| Respaldos: gestionar y restaurar | Si | No | No |
| Auditoria: consultar | Si | Si | No |

## 5. Modulos y flujos principales

### 5.1 Registro de un bien

1. El usuario abre "Registrar bien".
2. Completa identificacion, clasificacion, adquisicion, ubicacion y responsables.
3. El servicio valida codigo, nombre, categoria, fechas, valores y personas.
4. En una transaccion inserta el bien, registra el codigo inicial y crea el movimiento de
   incorporacion.
5. La auditoria registra `CREAR_BIEN`.
6. El bien aparece en el inventario y en la ficha individual.

### 5.2 Asignacion y acta

1. El usuario prepara una asignacion con persona, tipo, fecha y acta.
2. Si su rol puede autorizar, la asignacion queda vigente y el bien pasa a `ASIGNADO`.
3. Si no puede autorizar, queda `PENDIENTE`.
4. El responsable autorizado la aprueba; se actualiza el responsable del bien y se crea el
   movimiento de asignacion.
5. El cierre registra devolucion, libera al responsable y conserva la asignacion en el
   historial.

### 5.3 Movimiento o traslado

1. Se selecciona bien, tipo, fecha, destino y motivo.
2. El servicio impide fechas futuras, movimientos de bienes desincorporados y traslados a
   la misma ubicacion.
3. La transaccion inserta el movimiento y actualiza la ubicacion del bien.
4. La ficha del bien muestra el evento en la linea de tiempo.

### 5.4 Desincorporacion

1. El usuario con permiso registra la solicitud con motivo y soportes.
2. El sistema abre un expediente de desincorporacion.
3. El responsable revisa y aprueba o rechaza.
4. La ejecucion cambia el estado del bien a `DESINCORPORADO`, cierra el expediente y crea
   el movimiento correspondiente.
5. El bien y su codigo permanecen en la base; el codigo no puede reutilizarse.

## 6. Reglas de validacion

- El codigo patrimonial debe tener 9 digitos: 3 de categoria general, 2 de subcategoria y 4 de categoria especifica. El catalogo oficial de esos segmentos esta pendiente.
- No se permite duplicar un codigo actual ni reutilizar un codigo del historial.
- El nombre del bien es obligatorio.
- La categoria debe existir y estar activa.
- La ubicacion y los responsables, si se indican, deben existir.
- La fecha de ingreso no puede ser futura.
- El valor de adquisicion no puede ser negativo.
- Un bien nuevo no puede nacer desincorporado.
- El estado `DESINCORPORADO` solo se alcanza por el flujo de desincorporacion.
- No se puede modificar un bien ya desincorporado.
- No se puede asignar un bien desincorporado o extraviado.
- No se puede asignar dos veces el mismo tipo de responsabilidad vigente.
- La fecha de entrega o movimiento no puede ser futura.
- La devolucion no puede ser anterior a la entrega.
- No se puede programar mantenimiento a un bien desincorporado ni duplicar uno activo.
- La proxima inspeccion debe ser posterior a la inspeccion actual.
- No se puede eliminar un documento de un bien como asistente.
- La restauracion exige un ZIP valido con base de datos íntegra.
- Las contrasenas deben tener al menos 10 caracteres, mayuscula, minuscula, numero y simbolo.

## 7. Modelo de datos

El esquema se crea con `V1__esquema_inicial.sql` y los catalogos con
`V2__catalogos_iniciales.sql`. Todas las relaciones usan claves foraneas con
`ON DELETE RESTRICT` salvo el historial de codigos, que usa `ON DELETE CASCADE` porque
pertenece al bien.

### 7.1 Diagrama entidad-relacion

```mermaid
erDiagram
    USUARIO ||--o{ AUDITORIA : registra
    USUARIO ||--o{ BIEN : crea
    USUARIO ||--o{ ASIGNACION : prepara
    USUARIO ||--o{ MOVIMIENTO : registra
    SEDE ||--o{ DEPARTAMENTO : contiene
    DEPARTAMENTO ||--o{ UBICACION : contiene
    CATEGORIA ||--o{ CATEGORIA : agrupa
    CATEGORIA ||--o{ BIEN : clasifica
    UBICACION ||--o{ BIEN : ubica
    PERSONA ||--o{ BIEN : responde_uso
    PERSONA ||--o{ BIEN : responde_admin
    PERSONA ||--o{ BIEN : responde_patrimonial
    BIEN ||--o{ BIEN_CODIGO_HISTORIAL : conserva
    BIEN ||--o{ ASIGNACION : recibe
    BIEN ||--o{ MOVIMIENTO : registra
    BIEN ||--o{ MANTENIMIENTO : recibe
    BIEN ||--o{ INSPECCION : recibe
    BIEN ||--o{ PRESTAMO : recibe
    BIEN ||--o{ DOCUMENTO : adjunta
    BIEN ||--o{ DESINCORPORACION : solicita
    EXPEDIENTE ||--o{ DOCUMENTO : adjunta
    EXPEDIENTE ||--o{ DESINCORPORACION : soporta

    USUARIO {
        int id PK
        string usuario UK
        string nombre_completo
        string rol
        string password_hash
        string password_salt
        int debe_cambiar_password
        int activo
    }
    BIEN {
        int id PK
        string codigo_patrimonial UK
        string codigo_anterior
        string nombre
        int categoria_id FK
        int ubicacion_id FK
        int responsable_uso_id FK
        int responsable_admin_id FK
        int responsable_patrimonial_id FK
        string estado
        string condicion_fisica
        real valor_adquisicion
    }
    ASIGNACION {
        int id PK
        int bien_id FK
        int persona_id FK
        string tipo
        string estado
        string acta_numero
    }
    MOVIMIENTO {
        int id PK
        int bien_id FK
        string tipo
        int ubicacion_origen_id FK
        int ubicacion_destino_id FK
    }
    DOCUMENTO {
        int id PK
        int bien_id FK
        int expediente_id FK
        string nombre
        string ruta
        string mime
        long tamano_bytes
    }
```

### 7.2 Tablas principales

- `usuario`: credenciales, rol, bloqueo y cambio obligatorio de clave.
- `persona`: cedula, nombres, cargo, contacto y tipo de responsabilidad.
- `sede`, `departamento`, `ubicacion`: jerarquia fisica.
- `categoria`: catalogo jerarquico con vida util referencial.
- `bien`: ficha patrimonial, adquisicion, ubicacion y responsables.
- `bien_codigo_historial`: codigos anteriores y motivo del cambio.
- `asignacion`: actas y responsables vigentes o historicos.
- `movimiento`: trazabilidad de ubicacion, persona y motivo.
- `mantenimiento`, `inspeccion`, `prestamo`: procesos complementarios.
- `expediente`, `documento`, `desincorporacion`: soporte documental y baja.
- `auditoria`: usuario, rol, accion, entidad, detalle, fecha y equipo.
- `configuracion`: parametros institucionales y operativos.
- `esquema_version`: control de migraciones aplicadas.

### 7.3 Indices

El esquema incluye indices para busqueda por codigo, nombre, categoria, estado, ubicacion,
fechas y entidades relacionadas. Se crean en la migracion inicial junto con las tablas.

## 8. Arquitectura por capas

```text
ui  ->  service  ->  repository  ->  config/BaseDatos  ->  SQLite
 ^          |
 |          +-> security (sesion, permisos, hash)
 |          +-> reports (PDF/XLSX)
 +---------- util / domain / exception
```

- `ui`: ventanas, paneles, componentes, tema y navegacion. No contiene SQL.
- `service`: reglas de negocio, validaciones, permisos, transacciones y auditoria.
- `repository`: JDBC, mapeo de filas y consultas. No decide permisos.
- `config`: rutas, conexion, migraciones y composicion de dependencias.
- `security`: hash, sesion, permisos y autenticacion.
- `domain`: records y enums sin dependencias de Swing ni JDBC.
- `reports`: generacion de PDF con OpenPDF y XLSX con Apache POI.
- `util`: fechas, dinero, textos, validadores y archivos.
- `exception`: excepciones propias de validacion, persistencia, autenticacion y permisos.

## 9. Estructura de carpetas

```text
.
├── pom.xml
├── README.md
├── iniciar.bat
├── iniciar.sh
├── scripts/
│   └── crear-ejecutable.bat
├── docs/
│   ├── 01-arquitectura.md
│   ├── 02-pantallas.md
│   ├── 03-decisiones-pendientes.md
│   ├── 04-informe-final.md
│   ├── 05-plan-de-pruebas.md
│   └── capturas/
├── src/main/java/com/ven911/sigep/
│   ├── config/
│   ├── domain/
│   ├── exception/
│   ├── reports/
│   ├── repository/
│   ├── security/
│   ├── service/
│   ├── ui/
│   │   ├── components/
│   │   ├── dialogs/
│   │   ├── pages/
│   │   └── theme/
│   └── util/
├── src/main/resources/
│   ├── app.properties
│   └── db/migration/
└── src/test/java/com/ven911/sigep/
```

## 10. Inventario de clases

| Paquete | Clases principales | Responsabilidad |
|---|---|---|
| `config` | `AppConfig`, `BaseDatos`, `Migrador`, `ContextoApp` | Rutas, conexiones, migraciones y composicion |
| `domain` | `Bien`, `Persona`, `Asignacion`, `Movimiento`, `Documento`, enums | Modelo inmutable del dominio |
| `repository` | `BienRepositorio`, `AsignacionRepositorio`, `AuditoriaRepositorio`, etc. | SQL y mapeo JDBC |
| `service` | `ServicioBienes`, `ServicioAsignaciones`, `ServicioReportes`, etc. | Reglas, permisos, transacciones y auditoria |
| `security` | `PasswordHasher`, `ServicioAutenticacion`, `Sesion`, `PoliticaRoles`, `Permiso` | Autenticacion y autorizacion |
| `ui` | `LoginFrame`, `PrincipalFrame`, `Navegador`, `Recargable` | Ventana principal y navegacion |
| `ui.pages` | `PanelInicio`, `PanelDocumentos`, `PanelAlertas`, `PanelInventario`, `PanelFichaBien`, `PanelBienForm`, etc. | Pantallas por modulo |
| `ui.components` | `Tarjeta`, `LineaTiempo`, `Etiqueta`, `Formulario`, `Seccion`, `Campos`, `ListaTarjetas` | Componentes reutilizables |
| `ui.theme` | `Tema` | Colores, fuentes y FlatLaf |
| `reports` | `ServicioReportes`, `FormatoReporte` | Exportacion PDF/XLSX |
| `util` | `Fechas`, `Dinero`, `Texto`, `Validadores`, `Archivos` | Apoyo transversal |
| `exception` | `ValidacionException`, `PersistenciaException`, `AutenticacionException`, `PermisoDenegadoException` | Errores controlados |

## 11. Navegacion

- Inicio de sesion.
- Pantalla de inicio con fotografia institucional, logotipo y seis tarjetas: Bienes,
  Asignaciones y movimientos, Mantenimiento e inspecciones, Documentacion, Reportes y
  Administracion.
- Dentro de cada modulo, barra lateral contextual con Inicio y las opciones del modulo;
  nunca se muestra el menu completo de todos los modulos a la vez.
- Cabecera y area central adaptable; el boton "Atras" conserva el historial de pantallas.
- La ficha de un bien se abre desde una tarjeta del inventario y conserva el contexto.
- Los formularios de alta y edicion se abren como pagina, no como ventanas emergentes.
- Los dialogos se reservan para confirmaciones, adjuntos y acciones breves.

## 12. Plan de pruebas

Ver `05-plan-de-pruebas.md`. La estrategia combina:

- Pruebas unitarias de hash, validadores y matriz de permisos.
- Pruebas de integracion sobre SQLite temporal (migraciones, FK, servicios).
- Pruebas de flujo completo (bien, asignacion, traslado, desincorporacion, respaldo).
- Verificacion visual con capturas de las 20 pantallas principales en Xvfb.

## 13. Decisiones tecnicas

- Se uso Swing con FlatLaf para mantener el requisito de escritorio y mejorar el aspecto.
- SQLite se eligio por funcionamiento local, sin instalacion de servidor y con JDBC simple.
- El hash PBKDF2 se implemento con la biblioteca estandar de Java, sin dependencias extra.
- Los documentos se guardan en disco y en SQLite solo se conserva ruta, MIME y tamano.
- El respaldo es un ZIP con base, documentos y manifiesto, validado antes de restaurar.
- Los reportes usan OpenPDF y Apache POI porque el requerimiento pide PDF y Excel.
- Las pantallas usan tarjetas, fichas y secciones; las tablas se reservan para auditoria y
  consultas tecnicas.
