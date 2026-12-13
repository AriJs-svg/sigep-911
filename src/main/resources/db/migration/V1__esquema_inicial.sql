-- SIGEP-911 :: Esquema inicial (version 1)
-- Motor: SQLite 3. Fechas ISO-8601 en TEXT. Booleanos en INTEGER (0/1).

CREATE TABLE usuario (
    id                   INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario              TEXT    NOT NULL COLLATE NOCASE UNIQUE,
    nombre_completo      TEXT    NOT NULL,
    rol                  TEXT    NOT NULL CHECK (rol IN ('ADMINISTRADOR','JEFE_BIENES','ASISTENTE')),
    password_hash        TEXT    NOT NULL,
    password_salt        TEXT    NOT NULL,
    debe_cambiar_password INTEGER NOT NULL DEFAULT 0 CHECK (debe_cambiar_password IN (0,1)),
    activo               INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0,1)),
    intentos_fallidos    INTEGER NOT NULL DEFAULT 0,
    bloqueado_hasta      TEXT,
    ultimo_acceso        TEXT,
    creado_en            TEXT    NOT NULL,
    actualizado_en       TEXT
);

CREATE TABLE persona (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    cedula            TEXT    NOT NULL UNIQUE,
    nombres           TEXT    NOT NULL,
    apellidos         TEXT    NOT NULL,
    cargo             TEXT,
    telefono          TEXT,
    correo            TEXT,
    tipo_responsable  TEXT CHECK (tipo_responsable IN ('USO','ADMINISTRATIVO','PATRIMONIAL','MIXTO')),
    activo            INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0,1)),
    creado_en         TEXT    NOT NULL,
    actualizado_en    TEXT
);

CREATE TABLE sede (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo       TEXT    NOT NULL UNIQUE,
    nombre       TEXT    NOT NULL,
    direccion    TEXT,
    telefono     TEXT,
    activo       INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0,1)),
    creado_en    TEXT    NOT NULL,
    actualizado_en TEXT
);

CREATE TABLE departamento (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    sede_id      INTEGER NOT NULL REFERENCES sede(id) ON DELETE RESTRICT,
    codigo       TEXT    NOT NULL,
    nombre       TEXT    NOT NULL,
    descripcion  TEXT,
    activo       INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0,1)),
    creado_en    TEXT    NOT NULL,
    actualizado_en TEXT,
    UNIQUE (sede_id, codigo)
);

CREATE TABLE ubicacion (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    departamento_id  INTEGER NOT NULL REFERENCES departamento(id) ON DELETE RESTRICT,
    codigo           TEXT    NOT NULL,
    nombre           TEXT    NOT NULL,
    piso             TEXT,
    referencia       TEXT,
    activo           INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0,1)),
    creado_en        TEXT    NOT NULL,
    actualizado_en   TEXT,
    UNIQUE (departamento_id, codigo)
);

CREATE TABLE categoria (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo           TEXT    NOT NULL UNIQUE,
    nombre           TEXT    NOT NULL,
    padre_id         INTEGER REFERENCES categoria(id) ON DELETE RESTRICT,
    vida_util_meses  INTEGER CHECK (vida_util_meses IS NULL OR vida_util_meses > 0),
    descripcion      TEXT,
    activo           INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0,1)),
    creado_en        TEXT    NOT NULL
);

CREATE TABLE bien (
    id                             INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_patrimonial             TEXT    NOT NULL UNIQUE CHECK (length(codigo_patrimonial) = 9),
    codigo_anterior                TEXT,
    nombre                         TEXT    NOT NULL,
    descripcion                    TEXT,
    categoria_id                   INTEGER NOT NULL REFERENCES categoria(id) ON DELETE RESTRICT,
    marca                          TEXT,
    modelo                         TEXT,
    serial                         TEXT,
    color                          TEXT,
    material                       TEXT,
    dimensiones                    TEXT,
    fecha_ingreso                  TEXT    NOT NULL,
    valor_adquisicion              REAL    NOT NULL DEFAULT 0 CHECK (valor_adquisicion >= 0),
    moneda                         TEXT    NOT NULL DEFAULT 'VES',
    forma_adquisicion              TEXT    NOT NULL CHECK (forma_adquisicion IN
                                     ('COMPRA','DONACION','TRANSFERENCIA','COMODATO','ASIGNACION','CONFISCACION','OTRA')),
    numero_documento_adquisicion   TEXT,
    proveedor                      TEXT,
    titularidad                    TEXT    NOT NULL CHECK (titularidad IN
                                     ('PROPIO','NACIONAL','ADSCRITO','COMODATO','OTRO')),
    estado                         TEXT    NOT NULL DEFAULT 'ACTIVO' CHECK (estado IN
                                     ('ACTIVO','ASIGNADO','EN_MANTENIMIENTO','PENDIENTE_INSPECCION',
                                      'EN_PRESTAMO','DESINCORPORADO','EXTRAVIADO')),
    condicion_fisica               TEXT    NOT NULL DEFAULT 'BUENO' CHECK (condicion_fisica IN
                                     ('BUENO','REGULAR','MALO','INOPERATIVO')),
    ubicacion_id                   INTEGER REFERENCES ubicacion(id) ON DELETE RESTRICT,
    responsable_uso_id             INTEGER REFERENCES persona(id) ON DELETE RESTRICT,
    responsable_admin_id           INTEGER REFERENCES persona(id) ON DELETE RESTRICT,
    responsable_patrimonial_id     INTEGER REFERENCES persona(id) ON DELETE RESTRICT,
    observaciones                  TEXT,
    foto_principal                 TEXT,
    activo                         INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0,1)),
    creado_por                     INTEGER NOT NULL REFERENCES usuario(id) ON DELETE RESTRICT,
    creado_en                      TEXT    NOT NULL,
    actualizado_por                INTEGER REFERENCES usuario(id) ON DELETE RESTRICT,
    actualizado_en                 TEXT
);

CREATE TABLE bien_codigo_historial (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    bien_id     INTEGER NOT NULL REFERENCES bien(id) ON DELETE CASCADE,
    codigo      TEXT    NOT NULL,
    motivo      TEXT,
    usuario_id  INTEGER NOT NULL REFERENCES usuario(id) ON DELETE RESTRICT,
    fecha       TEXT    NOT NULL
);

CREATE TABLE expediente (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo            TEXT    NOT NULL UNIQUE,
    bien_id           INTEGER REFERENCES bien(id) ON DELETE RESTRICT,
    tipo              TEXT    NOT NULL CHECK (tipo IN
                        ('INCORPORACION','ASIGNACION','MOVIMIENTO','MANTENIMIENTO','INSPECCION',
                         'PRESTAMO','DESINCORPORACION','GENERAL')),
    asunto            TEXT    NOT NULL,
    descripcion       TEXT,
    estado            TEXT    NOT NULL DEFAULT 'ABIERTO' CHECK (estado IN
                        ('ABIERTO','EN_REVISION','CERRADO','ARCHIVADO')),
    fecha_apertura    TEXT    NOT NULL,
    fecha_cierre      TEXT,
    usuario_id        INTEGER NOT NULL REFERENCES usuario(id) ON DELETE RESTRICT
);

CREATE TABLE asignacion (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    bien_id           INTEGER NOT NULL REFERENCES bien(id) ON DELETE RESTRICT,
    persona_id        INTEGER NOT NULL REFERENCES persona(id) ON DELETE RESTRICT,
    tipo              TEXT    NOT NULL CHECK (tipo IN ('USO','ADMINISTRATIVO','PATRIMONIAL')),
    fecha_entrega     TEXT    NOT NULL,
    fecha_devolucion  TEXT,
    acta_numero       TEXT,
    estado            TEXT    NOT NULL DEFAULT 'VIGENTE' CHECK (estado IN ('PENDIENTE','VIGENTE','DEVUELTA','ANULADA')),
    observaciones     TEXT,
    usuario_id        INTEGER NOT NULL REFERENCES usuario(id) ON DELETE RESTRICT,
    creado_en         TEXT    NOT NULL
);

CREATE TABLE movimiento (
    id                   INTEGER PRIMARY KEY AUTOINCREMENT,
    bien_id              INTEGER NOT NULL REFERENCES bien(id) ON DELETE RESTRICT,
    tipo                 TEXT    NOT NULL CHECK (tipo IN
                           ('TRASLADO','ASIGNACION','DEVOLUCION','MANTENIMIENTO','INSPECCION',
                            'PRESTAMO','DEVOLUCION_PRESTAMO','DESINCORPORACION','CAMBIO_CODIGO','OTRO')),
    fecha                TEXT    NOT NULL,
    ubicacion_origen_id  INTEGER REFERENCES ubicacion(id) ON DELETE RESTRICT,
    ubicacion_destino_id INTEGER REFERENCES ubicacion(id) ON DELETE RESTRICT,
    persona_origen_id    INTEGER REFERENCES persona(id) ON DELETE RESTRICT,
    persona_destino_id   INTEGER REFERENCES persona(id) ON DELETE RESTRICT,
    motivo               TEXT    NOT NULL,
    referencia           TEXT,
    usuario_id           INTEGER NOT NULL REFERENCES usuario(id) ON DELETE RESTRICT,
    creado_en            TEXT    NOT NULL
);

CREATE TABLE mantenimiento (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    bien_id           INTEGER NOT NULL REFERENCES bien(id) ON DELETE RESTRICT,
    tipo              TEXT    NOT NULL CHECK (tipo IN ('PREVENTIVO','CORRECTIVO')),
    descripcion       TEXT    NOT NULL,
    proveedor         TEXT,
    costo             REAL    NOT NULL DEFAULT 0 CHECK (costo >= 0),
    fecha_programada  TEXT,
    fecha_ejecucion   TEXT,
    estado            TEXT    NOT NULL DEFAULT 'PROGRAMADO' CHECK (estado IN
                        ('PROGRAMADO','EN_PROCESO','FINALIZADO','CANCELADO')),
    resultado         TEXT,
    usuario_id        INTEGER NOT NULL REFERENCES usuario(id) ON DELETE RESTRICT,
    creado_en         TEXT    NOT NULL
);

CREATE TABLE inspeccion (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    bien_id           INTEGER NOT NULL REFERENCES bien(id) ON DELETE RESTRICT,
    fecha             TEXT    NOT NULL,
    inspector         TEXT    NOT NULL,
    condicion_encontrada TEXT NOT NULL CHECK (condicion_encontrada IN ('BUENO','REGULAR','MALO','INOPERATIVO')),
    hallazgos         TEXT,
    resultado         TEXT    NOT NULL CHECK (resultado IN ('CONFORME','CON_OBSERVACIONES','NO_CONFORME')),
    proxima_fecha     TEXT,
    usuario_id        INTEGER NOT NULL REFERENCES usuario(id) ON DELETE RESTRICT,
    creado_en         TEXT    NOT NULL
);

CREATE TABLE prestamo (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    bien_id             INTEGER NOT NULL REFERENCES bien(id) ON DELETE RESTRICT,
    persona_id          INTEGER NOT NULL REFERENCES persona(id) ON DELETE RESTRICT,
    tipo                TEXT    NOT NULL CHECK (tipo IN ('PRESTAMO','COMODATO')),
    fecha_inicio        TEXT    NOT NULL,
    fecha_fin_prevista  TEXT    NOT NULL,
    fecha_devolucion    TEXT,
    estado              TEXT    NOT NULL DEFAULT 'VIGENTE' CHECK (estado IN
                          ('VIGENTE','DEVUELTO','VENCIDO','CANCELADO')),
    condiciones         TEXT,
    observaciones       TEXT,
    usuario_id          INTEGER NOT NULL REFERENCES usuario(id) ON DELETE RESTRICT,
    creado_en           TEXT    NOT NULL
);

CREATE TABLE documento (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    bien_id        INTEGER REFERENCES bien(id) ON DELETE RESTRICT,
    expediente_id  INTEGER REFERENCES expediente(id) ON DELETE RESTRICT,
    asignacion_id  INTEGER REFERENCES asignacion(id) ON DELETE RESTRICT,
    nombre         TEXT    NOT NULL,
    tipo           TEXT    NOT NULL DEFAULT 'OTRO' CHECK (tipo IN
                     ('FOTO','ACTA','FACTURA','CERTIFICADO','INFORME','SOLICITUD','OTRO')),
    ruta           TEXT    NOT NULL,
    mime           TEXT,
    tamano_bytes   INTEGER NOT NULL DEFAULT 0,
    descripcion    TEXT,
    subido_por     INTEGER NOT NULL REFERENCES usuario(id) ON DELETE RESTRICT,
    subido_en      TEXT    NOT NULL,
    CHECK (bien_id IS NOT NULL OR expediente_id IS NOT NULL OR asignacion_id IS NOT NULL)
);

CREATE TABLE desincorporacion (
    id                 INTEGER PRIMARY KEY AUTOINCREMENT,
    bien_id            INTEGER NOT NULL REFERENCES bien(id) ON DELETE RESTRICT,
    expediente_id      INTEGER REFERENCES expediente(id) ON DELETE RESTRICT,
    motivo             TEXT    NOT NULL CHECK (motivo IN
                         ('OBSOLESCENCIA','DETERIORO','PERDIDA','ROBO','DONACION','TRANSFERENCIA','OTRO')),
    descripcion        TEXT    NOT NULL,
    fecha_solicitud    TEXT    NOT NULL,
    estado             TEXT    NOT NULL DEFAULT 'SOLICITADA' CHECK (estado IN
                         ('SOLICITADA','EN_REVISION','APROBADA','RECHAZADA','EJECUTADA')),
    dictamen           TEXT,
    autorizado_por     INTEGER REFERENCES usuario(id) ON DELETE RESTRICT,
    fecha_autorizacion TEXT,
    usuario_id         INTEGER NOT NULL REFERENCES usuario(id) ON DELETE RESTRICT,
    creado_en          TEXT    NOT NULL
);

CREATE TABLE auditoria (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id     INTEGER,
    usuario_nombre TEXT    NOT NULL,
    rol            TEXT,
    accion         TEXT    NOT NULL,
    entidad        TEXT    NOT NULL,
    entidad_id     INTEGER,
    detalle        TEXT,
    fecha          TEXT    NOT NULL,
    equipo         TEXT
);

CREATE TABLE configuracion (
    clave          TEXT PRIMARY KEY,
    valor          TEXT NOT NULL,
    descripcion    TEXT,
    actualizado_en TEXT,
    actualizado_por INTEGER REFERENCES usuario(id) ON DELETE SET NULL
);

CREATE INDEX idx_bien_estado        ON bien(estado);
CREATE INDEX idx_bien_categoria     ON bien(categoria_id);
CREATE INDEX idx_bien_ubicacion     ON bien(ubicacion_id);
CREATE INDEX idx_bien_nombre        ON bien(nombre);
CREATE INDEX idx_asignacion_bien    ON asignacion(bien_id, estado);
CREATE INDEX idx_asignacion_persona ON asignacion(persona_id);
CREATE INDEX idx_movimiento_bien    ON movimiento(bien_id, fecha);
CREATE INDEX idx_mant_bien          ON mantenimiento(bien_id, estado);
CREATE INDEX idx_inspeccion_bien    ON inspeccion(bien_id, fecha);
CREATE INDEX idx_prestamo_bien      ON prestamo(bien_id, estado);
CREATE INDEX idx_documento_bien     ON documento(bien_id);
CREATE INDEX idx_documento_exp      ON documento(expediente_id);
CREATE INDEX idx_desinc_bien        ON desincorporacion(bien_id, estado);
CREATE INDEX idx_auditoria_fecha    ON auditoria(fecha);
CREATE INDEX idx_ubicacion_depto    ON ubicacion(departamento_id);

CREATE VIEW vista_bien AS
SELECT b.id,
       b.codigo_patrimonial,
       b.codigo_anterior,
       b.nombre,
       b.descripcion,
       b.categoria_id,
       c.nombre  AS categoria_nombre,
       b.marca,
       b.modelo,
       b.serial,
       b.color,
       b.material,
       b.dimensiones,
       b.fecha_ingreso,
       b.valor_adquisicion,
       b.moneda,
       b.forma_adquisicion,
       b.numero_documento_adquisicion,
       b.proveedor,
       b.titularidad,
       b.estado,
       b.condicion_fisica,
       b.ubicacion_id,
       u.nombre  AS ubicacion_nombre,
       d.nombre  AS departamento_nombre,
       s.nombre  AS sede_nombre,
       b.responsable_uso_id,
       TRIM(COALESCE(ru.nombres,'') || ' ' || COALESCE(ru.apellidos,'')) AS responsable_uso_nombre,
       b.responsable_admin_id,
       TRIM(COALESCE(ra.nombres,'') || ' ' || COALESCE(ra.apellidos,'')) AS responsable_admin_nombre,
       b.responsable_patrimonial_id,
       TRIM(COALESCE(rp.nombres,'') || ' ' || COALESCE(rp.apellidos,'')) AS responsable_patrimonial_nombre,
       b.observaciones,
       b.foto_principal,
       b.activo,
       b.creado_por,
       b.creado_en,
       b.actualizado_por,
       b.actualizado_en
FROM bien b
JOIN categoria c            ON c.id = b.categoria_id
LEFT JOIN ubicacion u       ON u.id = b.ubicacion_id
LEFT JOIN departamento d    ON d.id = u.departamento_id
LEFT JOIN sede s            ON s.id = d.sede_id
LEFT JOIN persona ru        ON ru.id = b.responsable_uso_id
LEFT JOIN persona ra        ON ra.id = b.responsable_admin_id
LEFT JOIN persona rp        ON rp.id = b.responsable_patrimonial_id;

CREATE VIEW vista_bien_lista AS
SELECT v.id, v.codigo_patrimonial, v.nombre, v.categoria_nombre, v.estado,
       v.condicion_fisica, v.ubicacion_nombre, v.departamento_nombre, v.sede_nombre,
       v.responsable_uso_nombre, v.marca, v.modelo, v.serial, v.foto_principal,
       v.valor_adquisicion, v.moneda, v.fecha_ingreso, v.activo
FROM vista_bien v;
