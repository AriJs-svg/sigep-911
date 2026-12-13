# SIGEP-911 · VEN 9-1-1

Sistema de informacion para la gestion, registro y control de bienes institucionales de la
Coordinacion Regional de Bienes del VEN 9-1-1 Lara.

Aplicacion de escritorio local, sin dependencia de Internet, construida con Java 21, Swing,
FlatLaf, Maven y SQLite. La interfaz esta en espanol y usa tarjetas, fichas, secciones y
lineas de tiempo en lugar de tablas como elemento principal.

> Este sistema apoya la gestion interna del area de Bienes. No sustituye los sistemas
> oficiales de registro patrimonial ni genera documentos con aprobacion oficial automatica.
> Los datos marcados como pendientes deben ser confirmados por el area de Bienes.

## Requisitos

- JDK 21 (probado con OpenJDK 21).
- Apache Maven 3.9 o superior.
- Windows, Linux o macOS con entorno grafico.
- No requiere conexion a Internet despues de descargar las dependencias de Maven.

## Ejecucion rapida

```bash
mvn clean package
java -jar target/SIGEP-911-1.0.0.jar
```

En Windows tambien se puede usar el lanzador incluido:

```bat
iniciar.bat
```

La primera ejecucion crea la base de datos y las carpetas de trabajo. El usuario inicial es:

- Usuario: `admin`
- Contrasena: `Admin911*`

El sistema obliga a cambiar esa contrasena en el primer acceso.

## Interfaz de acceso

La pantalla de inicio de sesion usa el fondo institucional del centro de monitoreo, el
logotipo VEN 9-1-1, la barra tricolor y un panel de acceso semitransparente. Incluye control
para mostrar u ocultar la contrasena. El enlace "¿No tiene cuenta? Regístrese" abre el
registro sobre el mismo fondo e incluye nombre completo, usuario, rol y contrasena. Los
usuarios registrados no tienen cambio obligatorio de contrasena; el administrador inicial
si lo conserva. La pantalla se adapta al redimensionar la ventana.

![Inicio de sesion](docs/capturas/01-login.png)

## Pantalla de inicio

Despues de autenticarse se muestra la pantalla principal con la fotografia del centro de
operaciones, el logotipo VEN 9-1-1 y seis accesos: Bienes, Asignaciones y movimientos,
Mantenimiento e inspecciones, Documentacion, Reportes y Administracion. Cada acceso abre
solo el menu lateral del modulo seleccionado; el dashboard anterior ya no forma parte de la
navegacion. La barra lateral usa un logo VEN pequeno, el texto "Sistema de Respuesta
Inmediata" y el menu queda inmediatamente debajo de la marca.

![Pantalla de inicio](docs/capturas/02-inicio.png)

## Datos y carpetas

Por defecto la aplicacion trabaja en el directorio actual:

```text
datos/
  sigep911.db        Base SQLite
  documentos/        Archivos adjuntos y fotografias
  respaldos/         Respaldos ZIP
  reportes/          Reportes PDF y XLSX
```

La carpeta base se puede cambiar sin recompilar:

```bash
java -Dsigep.home=/ruta/de/trabajo -jar target/SIGEP-911-1.0.0.jar
```

En Windows:

```bat
java -Dsigep.home="C:\SIGEP-911" -jar SIGEP-911-1.0.0.jar
```

La base de datos tambien se puede ubicar en otra ruta con `-Dsigep.db=/ruta/sigep911.db`.

## Roles

El sistema tiene exactamente tres roles:

- Administrador: acceso total, usuarios, configuracion y respaldos.
- Jefe de Bienes: operacion completa de Bienes, autorizaciones y desincorporaciones; no
  administra usuarios ni configuracion tecnica.
- Asistente: registra y consulta bienes, prepara asignaciones, movimientos y solicitudes;
  no autoriza operaciones restringidas ni desincorpora bienes.

Los permisos se aplican en la capa de servicio. Ocultar un boton no es la unica proteccion:
una operacion no autorizada lanza `PermisoDenegadoException` aunque se invoque fuera de la
interfaz.

## Modulos

- Inicio con seis modulos y menús laterales independientes.
- Bienes: inventario, registro y catalogo con exportacion.
- Asignaciones y movimientos: entregas, responsables, traslados, prestamos y devoluciones.
- Mantenimiento e inspecciones: control fisico y conservacion.
- Documentacion: documentos generales y expedientes.
- Reportes: inventario, operaciones, control y exportacion/impresion PDF o Excel.
- Administracion: usuarios, personas, sedes, departamentos, ubicaciones, alertas,
  configuracion, respaldos y auditoria.
- La ficha del bien conserva sus pestanas y concentra asignaciones, movimientos,
  mantenimiento, inspecciones, prestamos, documentos, expedientes, desincorporacion e
  historial.

## Pruebas

```bash
mvn test
```

Las pruebas crean una base SQLite temporal por cada metodo. Cubren:

- Hash PBKDF2 con salt y politica de contrasenas.
- Existencia de los tres roles y su matriz de permisos.
- Inicio de sesion, bloqueo por intentos y cambio de contrasena.
- Migraciones, claves foraneas e indices.
- Validacion del codigo patrimonial y no reutilizacion.
- Historial de cambios de codigo y movimientos.
- Prohibicion de eliminacion fisica de bienes y de desincorporacion directa.
- Asignaciones, cierres, traslados, mantenimiento e inspecciones.
- Desincorporacion completa sin borrado del bien.
- Adjuntos como archivos, respaldos y restauracion.
- Generacion de reportes PDF y XLSX.

## Abrir en Visual Studio Code

1. Instalar la extension "Extension Pack for Java".
2. Abrir la carpeta raiz del proyecto (la que contiene `pom.xml`).
3. Verificar que VS Code use JDK 21 en `java.configuration.runtimes`.
4. En la vista Maven, ejecutar `clean`, `compile`, `test` y `package`.
5. Para ejecutar, abrir `src/main/java/com/ven911/sigep/ui/App.java` y usar "Run Java".
   El directorio de trabajo debe ser la raiz del proyecto para que `datos/` quede alli.

## Compilar el ejecutable

```bash
mvn clean package
```

El comando genera `target/SIGEP-911-1.0.0.jar`, un JAR con todas las dependencias y el
manifest configurado con la clase principal `com.ven911.sigep.ui.App`.

En Windows se puede usar `scripts\crear-ejecutable.bat`.

## Estructura

```text
src/main/java/com/ven911/sigep/
  config/       Configuracion, conexion JDBC y migrador
  domain/       Entidades y enums del dominio
  repository/   Persistencia JDBC y consultas
  service/      Reglas de negocio, validaciones y transacciones
  security/     Hash, sesion, permisos y autenticacion
  ui/           Ventanas, paginas, componentes y tema
  reports/      Formatos de reporte y apoyo de exportacion
  util/         Fechas, dinero, textos, validadores y archivos
  exception/    Excepciones propias
src/main/resources/
  app.properties
  db/migration/ Migraciones SQL versionadas
src/test/java/com/ven911/sigep/
  Pruebas JUnit 5
docs/           Arquitectura, pantallas, decisiones y auditoria
scripts/        Ayudas de compilacion y ejecucion
```

## Entregables

- Ejecutable: `SIGEP-911-1.0.0-EJECUTABLE.zip`. Incluye el JAR, los lanzadores y una base
  inicializada con migraciones, catálogos y administrador inicial, sin bienes ficticios.
- Fuente: `SIGEP-911-1.0.0-FUENTE.zip` y este proyecto Maven completo.
- Ejecutable sin empaquetar: `target/SIGEP-911-1.0.0.jar` y `dist/`.
- Guia de ejecucion: `dist/LEEME-EJECUCION.txt`.
- Capturas de las pantallas: `docs/capturas/`.

## Documentacion

- `docs/01-arquitectura.md`: alcance, capas, modelo de datos y decisiones tecnicas.
- `docs/02-pantallas.md`: inventario de pantallas y criterios visuales.
- `docs/03-decisiones-pendientes.md`: datos que debe confirmar el area de Bienes.
- `docs/04-informe-final.md`: estado real, pruebas y limitaciones.
- `docs/05-plan-de-pruebas.md`: casos y resultados.

## Limitaciones conocidas

- La estructura de 9 digitos 3+2+4 esta implementada; el catalogo oficial de segmentos y el
  valor inicial `911` son una propuesta configurable,
  no una codificacion oficial confirmada.
- Los reportes usan plantillas internas. El acta de entrega se registra por numero y
  soportes adjuntos; no se genera un PDF firmado. Ambos formatos deben adaptarse a lo que
  autorice la institucion.
- No hay integracion con SUDEBIP ni con sistemas externos.
- El sistema es monousuario local. No se implemento servidor ni acceso concurrente remoto.
