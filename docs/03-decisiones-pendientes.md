# Decisiones pendientes de confirmacion institucional

El Informe Consolidado de Requerimientos y Marco Legal fue incorporado al proyecto con
posterioridad a la primera version. El Informe de Continuidad no estaba disponible. Las
reglas legales generales del informe ya estan identificadas, pero los datos oficiales
(catalogo SUDEBIP, codigos de categoria, formatos y responsables) deben ser confirmados por
el area de Bienes antes de usar el sistema como registro institucional definitivo.

| # | Tema | Situacion actual en SIGEP-911 | Decision requerida |
|---|---|---|---|
| 1 | Estructura del codigo patrimonial | Se valida la estructura de 9 digitos 3+2+4. La categoria general es configurable (`911` por defecto) y la subcategoria inicial es `00`; la secuencia especifica ocupa 4 digitos. No se inventaron codigos oficiales de SUDEBIP | Confirmar el catalogo oficial de categoria general (3), subcategoria (2) y categoria especifica (4), y el uso de digito verificador |
| 2 | Datos institucionales | Nombre, RIF, direccion y telefono son parametros; el RIF esta vacio | Confirmar denominacion oficial, RIF, sedes y datos de contacto |
| 3 | Catalogo de bienes | Se cargaron ocho categorias genericas de ejemplo | Confirmar taxonomia oficial, subcategorias y vidas utiles |
| 4 | Codigos de actas y expedientes | El sistema genera codigos internos con ano y secuencia | Confirmar formato, numeracion y correlativo oficial |
| 5 | Formatos de actas y documentos | Son plantillas internas de la aplicacion | Confirmar modelos oficiales, campos obligatorios, firmas y anexos |
| 6 | Flujo de autorizacion | Administrador y Jefe de Bienes pueden autorizar; Asistente solo prepara | Confirmar que cargo autoriza cada operacion y si se requieren dos firmas |
| 7 | Desincorporaciones | Flujo solicitud, revision, aprobacion y ejecucion con expediente | Confirmar causales, soportes, avaluo, destino final y autoridad competente |
| 8 | Valoracion y depreciacion | Se guarda valor de adquisicion y moneda; no se calcula depreciacion contable | Confirmar si el sistema debe calcular depreciacion y con que metodo |
| 9 | Moneda y tipo de cambio | Se permiten VES, USD y EUR sin conversion automatica | Confirmar moneda oficial y tratamiento de diferencias cambiarias |
| 10 | Documentos y fotografias | Se guardan archivos con limite de tamano y metadatos | Confirmar formatos aceptados, resolucion, tamano maximo y obligatoriedad |
| 11 | Frecuencia de inspeccion | Se registra proxima fecha manual y alerta configurable | Confirmar periodicidad oficial por tipo de bien |
| 12 | Prestamos y comodatos | Flujo interno con aprobacion y devolucion | Confirmar condiciones legales, plazos, garantias y responsables |
| 13 | Integracion con SUDEBIP | No existe integracion | Confirmar si se requiere exportacion o interfaz y en que formato |
| 14 | Reportes trimestrales | Se genera un resumen interno por trimestre calendario | Confirmar corte, contenido y formato exigido por el ente rector |
| 15 | Respaldos | ZIP local con base, documentos y manifiesto; sin cifrado | Confirmar frecuencia, custodia, cifrado y politica de retencion |
| 16 | Auditoria | Se registran operaciones con usuario, rol, fecha y detalle | Confirmar plazo de conservacion y si se requiere inmutabilidad adicional |
| 17 | Migracion de inventario previo | No se implemento importador | Confirmar origen de datos, plantilla y responsable de la carga inicial |
| 18 | Eliminacion de documentos | Se permite a Administrador y Jefe, no a Asistente | Confirmar si la eliminacion debe ser logica y con autorizacion |
| 19 | Datos personales | Se almacena cedula, telefono y correo de responsables | Confirmar base legal, consentimiento y politica de tratamiento |
| 20 | Uso multiusuario | La aplicacion es local y mono usuario | Confirmar si se requiere servidor, concurrencia o acceso remoto |

## Como se reflejan en el sistema

- Las decisiones 1, 2, 3 y 11 tienen parametros en `configuracion` y valores iniciales
  marcados como propuestos.
- Las decisiones 4, 5, 6 y 7 se aplican con flujos internos, pero los documentos generados
  no se declaran oficialmente aprobados.
- Las decisiones 8, 9, 13 y 17 no se implementaron para no inventar reglas contables o
  legales.
- Las decisiones 10, 15 y 16 tienen valores tecnicos razonables y ajustables.
- La interfaz y la documentacion usan la expresion "pendiente de confirmacion" cuando
  corresponde.

## Recomendacion antes de la puesta en produccion

1. Revisar este listado con el area de Bienes y la asesoria legal.
2. Ajustar los parametros y, si cambia la estructura del codigo, crear una migracion nueva
   sin borrar el historial existente.
3. Validar los formatos de acta, expediente y reporte con un caso real.
4. Ejecutar una carga piloto en una base separada antes de registrar el inventario definitivo.
5. Definir un responsable de respaldos y probar la restauracion al menos una vez.
