# Informe final de auditoria y entrega

## 1. Estado general

SIGEP-911 se entrega como aplicacion de escritorio funcional, compilable y ejecutable con
Java 21, Swing, FlatLaf, Maven y SQLite. La base de datos se crea automaticamente en el
primer arranque, con migraciones versionadas, catalogos iniciales y un administrador que debe
cambiar su contrasena.

No se afirma que el sistema sustituya los sistemas oficiales ni que sus documentos tengan
aprobacion legal automatica. Las reglas que dependen de datos oficiales no confirmados
quedaron documentadas como decisiones pendientes en `03-decisiones-pendientes.md`.

## 2. Entregables

### Entrega 1: SIGEP-911 ejecutable

- `SIGEP-911-1.0.0-EJECUTABLE.zip`: paquete listo para distribuir.
- `target/SIGEP-911-1.0.0.jar`: JAR con todas las dependencias y `Main-Class` correcto.
- `iniciar.bat`: lanzador para Windows.
- `iniciar.sh`: lanzador para Linux/macOS.
- `datos/sigep911.db`: base de desarrollo con catalogos iniciales; la base institucional se crea al primer arranque.
- Instrucciones en `README.md`, `dist/LEEME.md` y en este informe.

Para generar la carpeta `dist/` en Windows ejecutar `scripts\crear-ejecutable.bat`. En Linux:

```bash
mvn clean package
mkdir -p dist
cp target/SIGEP-911-1.0.0.jar iniciar.bat iniciar.sh README.md dist/
```

### Entrega 2: SIGEP-911 codigo fuente

- `SIGEP-911-1.0.0-FUENTE.zip`: proyecto completo sin artefactos de compilación.
- Proyecto Maven completo con `pom.xml`.
- Codigo Java por paquetes (`config`, `domain`, `repository`, `service`, `security`, `ui`,
  `reports`, `util`, `exception`).
- Migraciones `V1__esquema_inicial.sql` y `V2__catalogos_iniciales.sql`.
- Recursos, pruebas JUnit 5 y documentacion.
- Instrucciones para abrir y compilar en Visual Studio Code.

## 3. Funcionalidades terminadas

- Inicio de sesion con hash PBKDF2, salt, bloqueo por intentos, registro de usuarios desde
  el acceso y cambio obligatorio de clave solo para el administrador inicial.
- Pantalla de acceso con fondo institucional, panel semitransparente, logotipo VEN 9-1-1, barra tricolor, campos con iconos, control para mostrar u ocultar la contrasena y enlace de registro con seleccion de rol. El fondo se conserva en la ventana de registro y se escala al redimensionar o maximizar.
- Tres roles con permisos aplicados en servicios y auditoria.
- Pantalla de inicio con fotografia institucional, logotipo y seis tarjetas de modulo.
- Navegacion lateral contextual: marca compacta con logo VEN y el texto "Sistema de Respuesta Inmediata"; menu inmediatamente debajo, cada modulo muestra solo sus opciones e Inicio.
- Inventario con busqueda, filtros, tarjetas y ficha individual.
- Alta y edicion de bienes con validaciones, codigo de 9 digitos (estructura 3+2+4) y responsables.
- Historial de codigos y movimientos de incorporacion, cambio de codigo, asignacion,
  devolucion, traslado, mantenimiento, inspeccion, prestamo y desincorporacion.
- Catalogo de categorias y subcategorias, con exportacion PDF/XLSX.
- Sedes, departamentos y ubicaciones.
- Personas con responsabilidad de uso, administrativa y patrimonial.
- Asignaciones con numero de acta, aprobacion, cierre y conservacion del historial.
- Movimientos y traslados con actualizacion de ubicacion.
- Mantenimiento preventivo y correctivo con estados.
- Inspecciones con condicion, resultado y proxima fecha.
- Prestamos y comodatos con aprobacion y devolucion.
- Expedientes y documentos adjuntos como archivos.
- Desincorporaciones con expediente, revision, aprobacion y ejecucion.
- Reportes PDF/XLSX, inventario trimestral, movimientos, asignaciones, mantenimiento e
  inspecciones, con listado, apertura, impresion y eliminacion de archivos generados.
- Documentos: listado general con buscador, filtro por tipo, referencia y apertura.
- Usuarios, configuracion y respaldos ZIP restaurables.
- Alertas operativas pendientes en Administracion, con severidad y detalle.
- Auditoria de operaciones y consulta tecnica.

## 4. Funcionalidades pendientes o condicionadas

| Tema | Estado | Motivo |
|---|---|---|
| Catalogo oficial de segmentos del codigo patrimonial | Condicionada | La estructura 3+2+4 esta implementada; faltan los codigos oficiales de SUDEBIP |
| RIF, direccion y datos oficiales | Parametros vacios | Falta confirmacion institucional |
| Catalogos oficiales y vidas utiles | Genericos | Falta confirmacion institucional |
| Formatos oficiales de actas y expedientes | Registro interno | Falta confirmacion legal |
| Acta de entrega imprimible y firmada | No implementada | Se guarda el numero de acta y los soportes adjuntos; falta formato oficial |
| Depreciacion contable | No implementada | No se inventaron reglas contables |
| Integracion con SUDEBIP | No implementada | No hay especificacion disponible |
| Importacion de inventario previo | No implementada | No hay archivo de origen |
| Multiusuario en red | No implementado | El alcance inicial es local |
| Firma electronica | No implementada | Requiere infraestructura externa |

## 5. Pruebas ejecutadas

```text
SeguridadTest              8 pruebas  0 fallos
PersistenciaTest           5 pruebas  0 fallos
ControlPatrimonialTest     8 pruebas  0 fallos
ArchivosReportesTest       5 pruebas  0 fallos
Total                     26 pruebas  0 fallos
```

Verificacion manual adicional: arranque del JAR empaquetado, captura de la pantalla de acceso
en 1280x720, 1366x768 y 900x620, registro de un usuario desde el acceso, inicio de sesion
sin cambio obligatorio, alternancia del control mostrar/ocultar contrasena, apertura de los
seis modulos, clic en las tarjetas de inicio, recorrido de las rutas y verificacion de los
menus laterales de los tres roles con Xvfb.

Cobertura funcional de las pruebas:

- Hash y politica de contrasenas.
- Roles y permisos.
- Autenticacion, bloqueo, registro desde el acceso y cambio de clave.
- Migraciones, claves foraneas e indices.
- Codigo patrimonial, historial y no reutilizacion.
- Prohibicion de borrado fisico y de desincorporacion directa.
- Asignaciones, traslados, mantenimiento e inspecciones.
- Desincorporacion completa.
- Documentos, listado general, respaldos, restauracion, catalogo y reportes.

Ver `05-plan-de-pruebas.md` para el detalle y las pruebas manuales recomendadas.

## 6. Verificacion de la lista de auditoria

| Punto | Resultado | Evidencia |
|---|---|---|
| Compila con Java 21 y Maven | Cumple | `mvn clean package` sin errores |
| `pom.xml` correcto | Cumple | Java 21, dependencias y shade configurados |
| El JAR inicia | Cumple | Arranque verificado con `java -jar` |
| SQLite se inicializa y persiste | Cumple | Base creada y pruebas de integracion |
| Relaciones y claves foraneas | Cumple | `PRAGMA foreign_keys = ON` y prueba de violacion |
| Inicio de sesion valida credenciales | Cumple | `SeguridadTest` |
| Existen solo tres roles | Cumple | `Rol` y `SeguridadTest` |
| Permisos por rol | Cumple | Matriz y pruebas de denegacion |
| Operaciones criticas auditadas | Cumple | Pruebas de auditoria y consulta |
| No se eliminan bienes libremente | Cumple | Sin metodo de eliminacion; prueba por reflexion |
| Historial de movimientos y asignaciones | Cumple | Pruebas de asignacion, cierre y traslado |
| Formularios validan | Cumple | Validadores y pruebas de error |
| Botones ejecutan acciones reales | Cumple en los flujos verificados | Paneles sin acciones vacias; servicios conectados |
| Sin pantallas vacias | Cumple en las 20 pantallas capturadas | Capturas en `docs/capturas/` |
| Adjuntos se guardan y recuperan | Cumple | `ArchivosReportesTest` |
| Respaldos restaurables | Cumple | `ArchivosReportesTest` |
| Interfaz no dominada por tablas | Cumple | Tarjetas, fichas, secciones y linea de tiempo |
| Pruebas automatizadas | Cumple | 26 pruebas, 0 fallos |

No se marca como "cumple" ninguna accion que solo exista como diseno. Las pruebas manuales de
interaccion quedan listadas en `05-plan-de-pruebas.md`.

## 7. Abrir el codigo en Visual Studio Code

1. Instalar JDK 21 y Maven.
2. Instalar la extension "Extension Pack for Java".
3. Abrir la carpeta raiz del proyecto.
4. Configurar el JDK 21 en la extension de Java.
5. En el panel Maven ejecutar `clean`, `compile`, `test` y `package`.
6. Ejecutar `com.ven911.sigep.ui.App` con el directorio de trabajo en la raiz.

## 8. Generar nuevamente el ejecutable

```bash
mvn clean package
java -jar target/SIGEP-911-1.0.0.jar
```

En Windows:

```bat
scripts\crear-ejecutable.bat
dist\iniciar.bat
```

## 9. Uso inicial

1. Ejecutar el JAR o `iniciar.bat`.
2. Entrar con `admin` / `Admin911*`.
3. Cambiar la contrasena cuando el sistema lo solicite.
4. Crear sedes, departamentos, ubicaciones y personas.
5. Revisar el catalogo y ajustar las categorias.
6. Registrar los bienes y adjuntar sus soportes.
7. Configurar respaldos y probar una restauracion.

## 10. Advertencia de alcance

Esta entrega es una base funcional y mantenible para la gestion interna. Antes de usarla como
registro institucional definitivo se deben resolver las decisiones pendientes, validar los
formatos documentales y ejecutar las pruebas manuales con el personal de Bienes.
