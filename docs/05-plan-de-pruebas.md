# Plan y resultados de pruebas

## Estrategia

- Pruebas unitarias: hash, validadores y matriz de permisos.
- Pruebas de integracion: cada metodo crea una base SQLite temporal y ejecuta los servicios
  reales, sin mocks.
- Pruebas de flujo: alta de bien, asignacion, traslado, mantenimiento, inspeccion,
  desincorporacion, documentos, respaldos y reportes.
- Verificacion visual: captura de las 20 pantallas principales con Xvfb y FlatLaf.
- Verificacion del JAR: arranque real con `java -jar` y creacion de base y carpetas.

## Comando

```bash
mvn test
mvn clean package
java -jar target/SIGEP-911-1.0.0.jar
```

## Casos automatizados

| # | Caso | Clase | Resultado |
|---|---|---|---|
| 1 | Hash con salt distinto y verificacion correcta | `SeguridadTest` | Aprobado |
| 2 | Contrasena debil rechazada | `SeguridadTest` | Aprobado |
| 3 | Solo existen tres roles | `SeguridadTest` | Aprobado |
| 4 | Matriz de permisos de Administrador, Jefe y Asistente | `SeguridadTest` | Aprobado |
| 5 | El administrador inicial debe cambiar la clave | `SeguridadTest` | Aprobado |
| 6 | Credenciales invalidas y auditoria del intento | `SeguridadTest` | Aprobado |
| 7 | Cambio de contrasena y bloqueo de la clave anterior | `SeguridadTest` | Aprobado |
| 8 | Asistente sin acceso a usuarios, configuracion y respaldos | `SeguridadTest` | Aprobado |
| 9 | Jefe sin acceso a usuarios, configuracion y respaldos | `SeguridadTest` | Aprobado |
| 10 | Migraciones aplicadas y tablas esperadas | `PersistenciaTest` | Aprobado |
| 11 | Claves foraneas activas en cada conexion | `PersistenciaTest` | Aprobado |
| 12 | Codigo de nueve digitos y no duplicacion | `PersistenciaTest` | Aprobado |
| 13 | Historial de cambio de codigo y movimiento asociado | `PersistenciaTest` | Aprobado |
| 14 | No existe metodo de eliminacion fisica de bienes | `PersistenciaTest` | Aprobado |
| 15 | Auditoria de creacion y prohibicion de desincorporacion directa | `PersistenciaTest` | Aprobado |
| 16 | Asignacion, cierre e historial | `ControlPatrimonialTest` | Aprobado |
| 17 | Traslado y actualizacion de ubicacion | `ControlPatrimonialTest` | Aprobado |
| 18 | Mantenimiento programado, iniciado y finalizado | `ControlPatrimonialTest` | Aprobado |
| 19 | Inspeccion con proxima fecha | `ControlPatrimonialTest` | Aprobado |
| 20 | Desincorporacion con expediente sin borrar el bien ni reciclar codigo | `ControlPatrimonialTest` | Aprobado |
| 21 | Asistente puede solicitar pero no aprobar desincorporacion | `ControlPatrimonialTest` | Aprobado |
| 22 | Documento adjunto, metadatos y eliminacion del archivo | `ArchivosReportesTest` | Aprobado |
| 23 | Respaldo y restauracion de base y documentos | `ArchivosReportesTest` | Aprobado |
| 24 | Reportes PDF, XLSX y trimestral con datos reales | `ArchivosReportesTest` | Aprobado |
| 25 | El asistente no puede eliminar documentos adjuntos | `ArchivosReportesTest` | Aprobado |
| 26 | Editar un bien conserva su fotografia principal | `ControlPatrimonialTest` | Aprobado |
| 27 | El asistente no puede cerrar expedientes | `ControlPatrimonialTest` | Aprobado |
| 28 | Listado general de documentos y exportacion del catalogo | `ArchivosReportesTest` | Aprobado |
| 29 | Registro desde el inicio de sesion sin cambio obligatorio y auditoria | `SeguridadTest` | Aprobado |

Resultado de la ultima ejecucion: **26 metodos de prueba, 0 fallos, 0 errores** (los casos de la tabla se agrupan en esos metodos).

## Verificacion visual

Se capturaron las siguientes pantallas con la aplicacion real en Xvfb:

1. Inicio de sesion.
2. Inicio por tarjetas de modulo.
3. Inventario.
4. Registro de bien.
5. Catalogo.
6. Ubicaciones.
7. Personas.
8. Asignaciones.
9. Movimientos.
10. Mantenimiento.
11. Inspecciones.
12. Prestamos.
13. Expedientes.
14. Desincorporaciones.
15. Reportes.
16. Usuarios.
17. Configuracion.
18. Auditoria.
19. Ficha individual.
20. Registro de usuario desde el inicio de sesion.

Las capturas se conservan en `docs/capturas/`. Se corrigieron desbordes de componentes,
grillas que estiraban tarjetas y textos recortados antes de la captura final.

Verificacion manual de navegacion:

- Inicio de sesion como administrador.
- Apertura de cada una de las seis tarjetas.
- Recorrido de todas las rutas de los modulos sin excepciones.
- Verificacion de que cada modulo muestra solo su menu lateral y la opcion Inicio.
- Verificacion de los menus de Administrador, Jefe de Bienes y Asistente.
- Retorno con Atras y conservacion de filtros del inventario.
- Apertura de la ficha desde una tarjeta y retorno al inventario.

## Verificacion del ejecutable

- `mvn clean package` genera `target/SIGEP-911-1.0.0.jar` de aproximadamente 38 MB.
- El manifest contiene `Main-Class: com.ven911.sigep.ui.App`.
- El arranque con `java -Dsigep.home=/tmp/sigep-jar -jar ...` crea:
  - `datos/sigep911.db`
  - `datos/documentos`
  - `datos/respaldos`
  - `datos/reportes`
- No se observaron excepciones en el arranque.

## Pruebas manuales recomendadas antes de produccion

Las siguientes acciones requieren interaccion humana y no se automatizaron:

1. Iniciar sesion, cambiar la clave inicial y volver a entrar.
2. Crear una sede, departamento, ubicacion y persona desde la interfaz.
3. Registrar un bien con fotografia y dos documentos.
4. Asignar el bien, aprobar el acta y cerrarla.
5. Trasladar el bien y verificar la ficha y la linea de tiempo.
6. Programar, iniciar y finalizar un mantenimiento.
7. Registrar una inspeccion y una proxima fecha.
8. Solicitar una desincorporacion, aprobarla y ejecutarla.
9. Crear un respaldo, registrar otro bien y restaurar el respaldo.
10. Generar los seis reportes en PDF y Excel y abrirlos.
11. Probar los tres roles en una base nueva.
12. Verificar que un asistente no vea ni ejecute acciones restringidas.

## Limitaciones de la verificacion

- No se probo en Windows real; el lanzador `.bat` es una entrega para ese sistema.
- No se probo con una base de datos institucional existente.
- No se probo con volumen alto de bienes ni con documentos mayores a 25 MB.
- No se probo concurrencia porque el diseno es monousuario local.
