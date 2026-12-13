# Diseno visual y navegacion

## Criterios generales

- Pantalla de inicio sin barra lateral, con fotografia institucional, logotipo y seis
  tarjetas de modulo en una grilla ordenada de tres columnas.
- Dentro de cada modulo, barra lateral azul oscuro con una marca compacta: logo VEN
  pequeno y el texto "Sistema de Respuesta Inmediata". El menu aparece inmediatamente
  debajo de la marca; no queda centrado ni con un espacio vertical excesivo.
- La barra lateral muestra Inicio y solo las opciones del modulo activo. No se muestra el
  menu completo de todos los modulos al mismo tiempo.
- Cabecera superior con titulo, subtitulo, boton Atras, rol activo, Actualizar y Contrasena.
- Area central clara, con tarjetas blancas de esquinas redondeadas y sombra suave.
- Tipografia sans serif, jerarquia por tamano y peso; no se usan mayusculas sostenidas en
  parrafos largos.
- Colores sobrios: azul institucional, gris claro de fondo, verde para disponible, ambar
  para mantenimiento, morado para prestamo, rojo para desincorporacion.
- Etiquetas de estado tipo pildora para lectura rapida.
- Formularios por secciones con etiquetas arriba del campo, no formularios gigantes.
- Fichas y tarjetas como elemento principal. Las tablas se reservan para auditoria y
  consultas tecnicas.
- Confirmaciones claras antes de acciones irreversibles.
- Navegacion con historial: el boton Atras vuelve a la pantalla anterior.

## 1. Inicio de sesion

- Objetivo: autenticar al usuario y mostrar su rol.
- Informacion: marca VEN 9-1-1, nombre del sistema, usuario, contrasena y mensajes de
  error.
- Acciones: iniciar sesion, registrarse y salir.
- Campos de acceso: identificador y contrasena.
- Registro: el enlace "¿No tiene cuenta? Regístrese" abre una ventana modal sobre el mismo
  fondo institucional con nombre completo, usuario, rol, contrasena y confirmacion.
  Los roles disponibles son Administrador, Jefe de Bienes y Asistente.
- Validaciones: usuario existente, contrasena correcta, cuenta activa, bloqueo temporal;
  en el registro se valida identificador unico, nombre obligatorio y politica de contrasena.
- El usuario creado desde el registro inicia sesion sin cambio obligatorio de contrasena.
  El administrador inicial de una base nueva conserva el cambio obligatorio de seguridad.
- Permisos: publico.
- Visual: fondo institucional del centro de monitoreo, panel central semitransparente con
  logotipo VEN 9-1-1, nombre del sistema, barra tricolor, campos con iconos, boton para
  mostrar u ocultar la contrasena, enlace de registro y pie de acceso autorizado. La
  ventana de registro reutiliza el mismo fondo; la imagen se escala conservando
  proporciones al redimensionar o maximizar.

## 2. Inicio y navegacion por modulos

- Objetivo: dar acceso ordenado a los seis grupos de trabajo sin saturar la pantalla.
- Informacion: fotografia del centro de operaciones, logotipo VEN 9-1-1, nombre del
  sistema, coordinacion regional, barra tricolor, rol activo y seis tarjetas con titulo y
  descripcion.
- Acciones: abrir un modulo, cerrar sesion.
- Campos: ninguno.
- Validaciones: no aplica.
- Permisos: cualquier sesion autenticada.
- Visual: fondo institucional semitransparente, marca centrada, grilla de seis tarjetas
  medianas con icono, titulo, descripcion y flecha; efectos de hover discretos.
- Modulos representados en las tarjetas:
  1. Bienes: inventario, registro y catalogo.
  2. Asignaciones y movimientos: entregas, responsables, traslados, prestamos y devoluciones.
  3. Mantenimiento e inspecciones: control fisico y conservacion.
  4. Documentacion: documentos, expedientes y archivos.
  5. Reportes: inventarios, operaciones, control y exportacion.
  6. Administracion: usuarios, roles, permisos, personas, sedes, ubicaciones, alertas,
     configuracion, respaldos y auditoria.
- El resumen de indicadores anterior (dashboard) ya no se muestra: fue reemplazado por esta
  pantalla de inicio. Las consultas siguen disponibles en los modulos y reportes.
- Cada modulo abre una barra lateral propia:
  - Bienes: Inventario, Registrar bien, Catalogo.
  - Asignaciones y movimientos: Asignaciones, Movimientos, Prestamos, Desincorporaciones.
  - Mantenimiento e inspecciones: Mantenimiento, Inspecciones.
  - Documentacion: Documentos, Expedientes.
  - Reportes: Inventario, Operaciones, Control, Exportacion e impresion.
  - Administracion: Usuarios, Personas, Sedes y ubicaciones, Alertas, Configuracion, Auditoria.
- La opcion Inicio vuelve a la pantalla de tarjetas. El boton Atras conserva el historial
  de navegacion sin perder los filtros de la pantalla anterior.

## 3. Inventario de bienes

- Objetivo: buscar, filtrar y abrir la ficha de cada bien.
- Informacion: total encontrado, tarjetas con fotografia o marcador, codigo, nombre,
  categoria, estado, ubicacion, responsable y valor.
- Acciones: buscar por texto, filtrar por categoria, estado y ubicacion, limpiar filtros,
  exportar PDF, registrar bien, abrir ficha.
- Campos: texto, categoria, estado, ubicacion.
- Validaciones: filtros opcionales; la busqueda no falla si no hay resultados.
- Permisos: `BIENES_VER`.
- Visual: tres tarjetas por fila, con altura fija y desplazamiento vertical; cada tarjeta
  es clicable. El estado se muestra con etiqueta de color.

## 4. Registro y edicion de un bien

- Objetivo: incorporar o actualizar un bien inventariable.
- Informacion: formulario por secciones con identificacion, clasificacion, adquisicion y
  titularidad, ubicacion y responsables, observaciones.
- Acciones: guardar, cancelar, generar codigo sugerido.
- Campos: codigo patrimonial, nombre, descripcion, marca, modelo, serial, color, material,
  dimensiones, categoria, estado, condicion fisica, fecha de ingreso, valor, moneda, forma
  de adquisicion, documento, proveedor, titularidad, ubicacion y tres responsables.
- Validaciones: las reglas de la seccion 6 de la arquitectura.
- Permisos: `BIENES_CREAR` o `BIENES_EDITAR`.
- Visual: una sola pagina con secciones separadas por titulo y linea de acento. El aviso de
  codigo pendiente de confirmacion aparece en la cabecera.

## 5. Ficha individual de un bien

- Objetivo: concentrar toda la informacion y el historial de un bien.
- Informacion: fotografia, codigo, estado, categoria, nombre, descripcion, ubicacion, valor,
  fecha de ingreso, responsables y acciones.
- Acciones: editar, asignar, trasladar, mantenimiento, inspeccionar, prestar, adjuntar,
  cargar foto y desincorporar segun permisos.
- Campos: no es un formulario de captura; es una ficha de consulta.
- Validaciones: solo se habilitan acciones permitidas por rol y estado del bien.
- Permisos: `BIENES_VER` y los permisos de cada accion.
- Visual: cabecera con foto y datos clave; botones de accion a la derecha; pestanas:
  General, Asignaciones, Movimientos, Mantenimiento, Inspecciones, Prestamos, Documentos,
  Expedientes, Desincorporacion e Historial. Los historiales se muestran como linea de
  tiempo.

## 6. Personas y responsables

- Objetivo: mantener el directorio de personas y su tipo de responsabilidad.
- Informacion: avatar con iniciales, nombre, cedula, cargo, contacto, tipo y estado.
- Acciones: buscar, nueva persona, editar, desactivar.
- Campos: cedula, nombres, apellidos, cargo, telefono, correo y tipo de responsable.
- Validaciones: cedula obligatoria y con formato, correo valido, telefono valido.
- Permisos: `PERSONAS_VER`; gestionar requiere `PERSONAS_GESTIONAR`.
- Visual: tarjetas horizontales con avatar; no tabla.

## 7. Ubicaciones

- Objetivo: administrar sedes, departamentos y ubicaciones fisicas.
- Informacion: jerarquia sede / departamento / ubicacion, codigo, piso, referencia y estado.
- Acciones: nueva sede, nuevo departamento, nueva ubicacion, editar, desactivar.
- Campos: codigo, nombre, direccion, telefono, sede, piso y referencia.
- Validaciones: codigos unicos por nivel, sede y departamento existentes.
- Permisos: `UBICACIONES_VER`; gestionar requiere `UBICACIONES_GESTIONAR`.
- Visual: tarjetas agrupadas por sede y departamento, con jerarquia visible.

## 8. Asignaciones

- Objetivo: entregar bienes a personas y conservar actas e historial.
- Informacion: bien, persona, tipo, fecha de entrega, acta, estado y observaciones.
- Acciones: preparar asignacion, aprobar, cerrar, anular.
- Campos: bien, persona, tipo, fecha, acta y observaciones.
- Validaciones: bien asignable, persona activa, sin duplicado vigente del mismo tipo, fecha
  no futura, devolucion no anterior a la entrega.
- Permisos: ver `ASIGNACIONES_VER`; preparar `ASIGNACIONES_CREAR`; aprobar
  `ASIGNACIONES_APROBAR`; cerrar `ASIGNACIONES_CERRAR`.
- Visual: tarjetas con etiqueta de estado y linea de tiempo de la asignacion.

## 9. Movimientos y traslados

- Objetivo: registrar y consultar la trazabilidad de ubicacion y responsables.
- Informacion: tipo, fecha, bien, ubicacion origen y destino, persona, motivo, referencia y
  usuario.
- Acciones: buscar, filtrar por tipo y fechas, registrar movimiento.
- Campos: bien, tipo, fecha, ubicacion destino, persona destino, motivo y referencia.
- Validaciones: tipo permitido, fecha no futura ni anterior al ingreso, destino distinto,
  bien no desincorporado.
- Permisos: ver `MOVIMIENTOS_VER`; registrar `MOVIMIENTOS_REGISTRAR`.
- Visual: lista cronologica de tarjetas con flechas de origen a destino; no una tabla.

## 10. Mantenimiento

- Objetivo: programar y cerrar mantenimientos preventivos y correctivos.
- Informacion: bien, tipo, descripcion, proveedor, costo, fecha programada, estado y
  resultado.
- Acciones: programar, iniciar, finalizar, cancelar.
- Campos: bien, tipo, descripcion, proveedor, costo y fecha.
- Validaciones: sin mantenimiento activo duplicado, fechas coherentes, costo no negativo.
- Permisos: ver `MANTENIMIENTO_VER`; gestionar `MANTENIMIENTO_GESTIONAR`.
- Visual: tarjetas con estado y avance; el bien cambia a "En mantenimiento".

## 11. Inspecciones

- Objetivo: fiscalizar la condicion fisica de los bienes.
- Informacion: bien, fecha, inspector, condicion encontrada, hallazgos, resultado y proxima
  fecha.
- Acciones: registrar inspeccion, consultar historial.
- Campos: bien, fecha, inspector, condicion, hallazgos, resultado y proxima fecha.
- Validaciones: fecha no futura, proxima posterior, condicion y resultado obligatorios.
- Permisos: ver `INSPECCIONES_VER`; gestionar `INSPECCIONES_GESTIONAR`.
- Visual: tarjetas con resultado y proxima fecha; la ficha muestra la linea de tiempo.

## 12. Expedientes y documentos

- Objetivo: conservar soportes documentales de bienes y procesos.
- Informacion: codigo, asunto, tipo, estado, fecha de apertura, documentos adjuntos.
- Acciones: abrir expediente, adjuntar documento, abrir archivo, eliminar documento.
- Campos: codigo, tipo, asunto, descripcion, archivo y tipo de documento.
- Validaciones: archivo existente, tamano permitido, tipo de documento, pertenencia a bien
  o expediente.
- Permisos: `EXPEDIENTES_VER`, `EXPEDIENTES_GESTIONAR`, `DOCUMENTOS_GESTIONAR`; eliminar
  documentos no esta permitido al asistente.
- Visual: tarjetas de expediente y panel de documentos con nombre, tipo, tamano y fecha.

## 13. Reportes

- Objetivo: exportar informacion institucional en PDF o Excel.
- Informacion: inventario general, inventario trimestral, movimientos, asignaciones,
  mantenimiento e inspecciones. La pestana de exportacion lista los archivos generados.
- Acciones: elegir formato, generar reporte, abrir carpeta de salida, abrir un archivo
  generado, imprimirlo o eliminarlo con confirmacion.
- Campos: formato, ano y trimestre para el reporte trimestral.
- Validaciones: ano de cuatro digitos, trimestre entre 1 y 4; no se elimina sin confirmacion.
- Permisos: `REPORTES_VER`, `REPORTES_EXPORTAR`.
- Visual: tarjetas de reporte en dos columnas con altura controlada, selector de formato y
  boton de accion; la pestana de archivos usa tarjetas horizontales, no una tabla.

## 14. Administracion de usuarios

- Objetivo: crear y mantener usuarios y roles.
- Informacion: avatar, nombre, usuario, rol, estado, ultimo acceso y cambio obligatorio.
- Acciones: nuevo usuario, editar, activar o desactivar.
- Campos: usuario, nombre completo, rol, contrasena y confirmacion.
- Validaciones: usuario unico, rol valido, contrasena fuerte, al menos un administrador
  activo.
- Permisos: `USUARIOS_ADMINISTRAR`.
- Visual: tarjetas de usuario con etiqueta de rol; no tabla.

## 15. Configuracion y respaldos

- Objetivo: ajustar parametros y proteger la informacion.
- Informacion: nombre institucional, RIF, categoria general del codigo, rutas, intentos y
  bloqueo, alertas de mantenimiento e inspeccion.
- Acciones: guardar parametros, crear respaldo, restaurar respaldo y abrir la carpeta de respaldos.
- Campos: valores de configuracion. Las rutas se muestran como informativas y se cambian
  con `-Dsigep.home`; no se editan desde la interfaz para no dejar servicios apuntando a
  carpetas distintas.
- Validaciones: claves editables, categoria general de 1 a 3 digitos, valores numericos.
- Permisos: consultar `CONFIGURACION_VER`; modificar `CONFIGURACION_ADMINISTRAR`; respaldos
  `RESPALDOS_GESTIONAR`.
- Visual: pestanas de configuracion y respaldos, con tarjetas y formularios cortos.

## 16. Auditoria, catalogo y alertas

- Auditoria: consulta tecnica con tabla de fecha, usuario, rol, accion, entidad y detalle.
  Es una de las pocas pantallas donde la tabla es apropiada.
- Alertas: lista de pendientes operativos (inspecciones, mantenimientos, prestamos y
  desincorporaciones) con severidad y detalle; no reproduce el antiguo resumen de
  indicadores. Disponible en Administracion para los tres roles.
- Catalogo: tarjetas de categorias con codigo, descripcion, vida util, cantidad de bienes y
  estado; permite crear, desactivar y exportar el catalogo en PDF o Excel.
- Documentos: listado general de documentos con buscador, filtro por tipo, referencia al
  bien o expediente, apertura del archivo y salto a la ficha del bien.

## Componentes reutilizables

- `Tarjeta`: panel redondeado con sombra.
- `Etiqueta`: pildora de estado con color.
- `LineaTiempo`: eventos cronologicos.
- `Seccion`: bloque de formulario con titulo y acento.
- `Formulario`: grilla de campos por seccion.
- `Campos`: textos, selectores, areas y busqueda.
- `Botones`: primario, secundario, pequeno y peligro.
- `Dialogo`: confirmaciones y formularios breves.
- `PanelInicio`: pantalla de tarjetas de modulo.
- `PanelDocumentos`: listado general de documentos con filtros.
- `Scroll`: scroll vertical uniforme.
- `Avatar`: iniciales para personas y usuarios.
- `VisorFoto`: fotografia del bien o marcador.
