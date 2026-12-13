-- SIGEP-911 :: Catalogos iniciales y configuracion (version 2)
-- El catalogo de categorias es generico y editable por el area de Bienes.

INSERT INTO categoria (codigo, nombre, descripcion, vida_util_meses, creado_en) VALUES
 ('CAT-001', 'Equipos de computacion', 'Computadoras, portatiles, servidores y perifericos', 60, datetime('now','localtime')),
 ('CAT-002', 'Equipos de comunicacion', 'Radios, telefonos, equipos de red', 60, datetime('now','localtime')),
 ('CAT-003', 'Mobiliario y enseres', 'Escritorios, sillas, estantes, archivadores', 120, datetime('now','localtime')),
 ('CAT-004', 'Vehiculos y transporte', 'Vehiculos, motocicletas y remolques', 120, datetime('now','localtime')),
 ('CAT-005', 'Maquinaria y herramientas', 'Equipos de taller, herramientas y maquinaria', 120, datetime('now','localtime')),
 ('CAT-006', 'Equipos audiovisuales', 'Proyectores, camaras, pantallas', 60, datetime('now','localtime')),
 ('CAT-007', 'Electrodomesticos', 'Aires acondicionados, refrigeradores, microondas', 96, datetime('now','localtime')),
 ('CAT-008', 'Equipos de seguridad', 'Camaras de vigilancia, detectores, control de acceso', 60, datetime('now','localtime'));

INSERT INTO configuracion (clave, valor, descripcion, actualizado_en) VALUES
 ('institucion.nombre', 'Coordinacion Regional de Bienes - VEN 9-1-1 Lara', 'Nombre institucional mostrado en la aplicacion', datetime('now','localtime')),
 ('institucion.rif', '', 'RIF de la institucion (pendiente de confirmacion)', datetime('now','localtime')),
 ('patrimonio.prefijo', '911', 'Prefijo usado para sugerir codigos patrimoniales de nueve digitos (pendiente de confirmacion)', datetime('now','localtime')),
 ('patrimonio.longitud', '9', 'Longitud del codigo patrimonial (estructura pendiente de confirmacion)', datetime('now','localtime')),
 ('rutas.documentos', 'datos/documentos', 'Carpeta donde se almacenan los archivos adjuntos', datetime('now','localtime')),
 ('rutas.respaldos', 'datos/respaldos', 'Carpeta donde se almacenan los respaldos', datetime('now','localtime')),
 ('reportes.carpeta', 'datos/reportes', 'Carpeta de salida de los reportes generados', datetime('now','localtime')),
 ('seguridad.max_intentos', '5', 'Intentos fallidos antes de bloquear temporalmente un usuario', datetime('now','localtime')),
 ('seguridad.minutos_bloqueo', '15', 'Minutos de bloqueo tras agotar los intentos', datetime('now','localtime')),
 ('inspeccion.dias_alerta', '30', 'Dias de anticipacion para alertar inspecciones proximas', datetime('now','localtime')),
 ('mantenimiento.dias_alerta', '15', 'Dias de anticipacion para alertar mantenimientos programados', datetime('now','localtime')),
 ('inventario.trimestre_actual', '', 'Ultimo trimestre cerrado (formato AAAA-QN)', datetime('now','localtime'));
