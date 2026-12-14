# Actas resumen de destrucción — backend Ley 20.000

Parche incremental revisado el 14/12/2026 contra el proyecto actual `famaciaqf 4.zip` (rama develop, HEAD 804081290ce79719bac1cdc7303af2f719aeb6ae; Spring Boot 3.5.7 / Java 17). Se verificó que no existe ninguno de los 11 archivos del paquete en el respaldo actual. Solo archivos nuevos: no reemplaza configuración, credenciales, clases existentes, frontend ni datos. Las siete clases Java de producción se compilaron con `javac --release 17 -parameters`, contra las dependencias y clases del JAR incluido por el usuario (14 clases resultantes contando records y clases anidadas). Las entidades nuevas usan accesores explícitos para no depender de Lombok. Se ejecutaron siete comprobaciones de lógica del servicio con repositorios simulados, todas exitosas. No se ejecutó Maven, JUnit/Mockito ni integración Spring/MySQL: requieren validación en Mac y PRE. No se produjo un JAR de despliegue ni se modificó ningún servidor.

## Modelo y decisiones a validar con Luis

- Nuevos ID propios `Long`; relaciones a `users`, `methods_destructions`, `destructions_headers` mediante `Integer`. Las entidades guardan los identificadores como campos escalares; la integridad de las relaciones se mantiene mediante las cuatro FK del SQL, sin cascadas de borrado. No se modifican las entidades existentes.
- El resumen guarda `sourceActNumber` al incorporar un acta. Se conserva al editar un borrador si esa acta sigue incluida. No se copian muestras ni detalles.
- Propuesta funcional **pendiente de validación**: `BORRADOR`, `EMITIDA`, `ANULADA`; creación en borrador; modificación (incluye agregar/quitar actas) y eliminación lógica solo de borradores; emisión con método obligatorio; anulación de emitida solo por ADMIN. El usuario de creación se toma del JWT (email), no del cuerpo. Ambos roles existentes pueden listar, crear, editar y emitir.
- Propuesta conservadora **pendiente de validación**: una misma acta individual solo en un resumen vigente (borrador o emitido); se permite reutilizar si el anterior es anulado o eliminado lógicamente. Los bloqueos de filas de actas individuales y transacciones READ_COMMITTED coordinan peticiones concurrentes de este servicio. La restricción SQL impide duplicidad dentro de un resumen, no entre resúmenes; escrituras externas directas no están protegidas por la regla de aplicación.
- Máximo inicial 200 actas por resumen; números de hasta 100 caracteres. Actas con número vacío, demasiado largo, inexistentes o eliminadas lógicamente no son seleccionables. El número de resumen no se reutiliza, incluso tras anulación/borrado.
- No se conocen los estados individuales que habilitan la destrucción ni las reglas de coincidencia de métodos, fechas o de consolidación de pesos/unidades. El código no los presume ni cambia estados, existencias o pesos de origen; el listado de candidatos es técnico, no una validación de elegibilidad jurídica/funcional. La emisión es solo un cambio de estado del resumen, no firma, destrucción de muestras ni emisión de un documento oficial. Confirmar reglas antes de publicar producción.
- El número original se conserva; el resto de la trazabilidad consulta las tablas existentes en vivo, incluso los registros eliminados lógicamente, indicando las banderas correspondientes. Si los datos de origen se editan posteriormente, no es una fotografía inmutable del contenido. El esquema no incluye historial de cambios de miembros en borrador, usuario de modificación/anulación ni fecha de emisión separada. No afirmar auditoría integral o documento inmutable hasta definir e implementar esas exigencias. No se agregaron campos/tablas fuera de la solicitud. No hay PDF, firma, ni frontend en este paquete.

## API para Luis

Base PRE: `https://farmaciaqf-pre-api.dssm.cl/api/v1/destruction_summaries`

Usar `Authorization: Bearer <JWT de PRE>` obtenido de `POST /auth/login` (respuesta `token`), y `Content-Type: application/json`. No usar credenciales de producción. Roles ADMIN y ADMINISTRATIVO, salvo anulación (ADMIN).

| Método | Ruta relativa | Respuesta |
|---|---|---|
| GET | `?page=0&size=20&actNumber=RES&state=BORRADOR` | Página de cabeceras; filtros opcionales |
| GET | `/getAllPaginated` | Alias del listado |
| GET | `/eligible-headers?page=0&size=20` | Página de actas candidatas (sin muestras); `summaryId` opcional para editar un resumen |
| POST | `/` (usar URL base sin barra final) | 201; crea borrador y relaciones |
| GET | `/{id}` | 200; cabecera y relaciones |
| PUT | `/{id}` | 200; reemplaza datos y selección de un borrador |
| GET | `/{id}/traceability?page=0&size=50` | Página con referencias a actas, detalles y muestras originales |
| POST | `/{id}/emit` | 200; pasa a EMITIDA (sin body) |
| POST | `/{id}/annul` | 200; pasa a ANULADA (sin body, ADMIN) |
| DELETE | `/{id}` | 204; eliminación lógica de BORRADOR |

Paginación base cero, tamaño 1–200. Listado y candidatos ordenados por id descendente; trazabilidad por id de relación y detalle ascendentes. El JSON de las páginas tiene `content`, `totalElements`, `totalPages`, `number`, `size` según Spring Data. El cuerpo de creación/edición:

```json
{
  "actNumber": "PRE-RES-2026-001",
  "dateDestruction": "2026-12-03",
  "observation": "Prueba de integración PRE",
  "methodDestructionId": 1,
  "destructionHeaderIds": [1, 2]
}
```

IDs solo ilustrativos: seleccionar los existentes y datos exclusivamente de prueba. Se aceptan también alias `act_number`, `date_destruction`, `method_destruction_id`, `destruction_header_ids` en entrada. `methodDestructionId` puede ser nulo en borrador. No enviar `userId`, `state` ni números individuales: el backend los controla. La respuesta del detalle usa `summary` (cabecera camelCase: id, actNumber, dateDestruction, observation, state, methodDestructionId, userId, createdAt, updatedAt, deletedAt) e `items` (id, destructionSummaryId, destructionHeaderId, sourceActNumber, createdAt).

La trazabilidad devuelve una fila por detalle, incluso eliminados; para un acta sin detalles devuelve una fila con `destructionDetailId` nulo. Contiene `itemId`, `destructionHeaderId`, `sourceActNumber`, `currentActNumber`, `headerState`, `originalDateDestruction`, `headerDeleted`, `destructionDetailId`, `detailDeleted`, `substanceId`, `nue`, `nsubstance`, `substanceDeleted`, `storageId`, `detailState`, `weight`, `measurementType`, `unitQuantity`. No sumar automáticamente filas eliminadas ni agregar pesos/unidades incompatibles; tampoco asumir que NUE es único.

Errores: 400 (validación), 404 (registro inexistente), 409 (conflicto/duplicidad/estado), 403 (permisos según Spring Security). Sin token se aplica la política de seguridad vigente. Los errores funcionales de este controlador incluyen `status` y `message`; el formato de errores de validación y seguridad es el estándar del backend.

## Integración en Mac

1. En el repositorio local, confirmar `git status --short` vacío; `git switch develop` y `git pull --ff-only origin develop`.
2. Inspeccionar el ZIP con `unzip -l`. Desde la raíz del repo, ejecutar `unzip -n ~/Downloads/farmaciaqf_actas_resumen_backend_20261214.zip` (no reemplaza archivos ya existentes). Si algún archivo ya existía, reconciliarlo manualmente; no sobrescribir trabajo de terceros.
3. `java -version` (Java 17); `mvn -Dtest=DestructionSummaryServiceTest test` y `mvn -DskipTests clean package`. La prueba original `V1ApplicationTests` carga el contexto y necesita configuración/BD; no ejecutar contra PROD. Estas pruebas específicas no conectan a MySQL.
4. `git status --short`; revisar los archivos nuevos. `git add` solo los archivos del paquete y `git diff --cached --stat`. No agregar credenciales, `config/pre-secrets.properties` ni cambios de configuración. Crear commit aislado `git commit -m "Backend actas resumen de destruccion"`; `git push origin develop`.

## Desplegar en PRE (solo después de compilar)

En el servidor, confirmar rama y árbol limpio. Las tablas ya fueron creadas y verificadas el 03/12/2026. No es necesario ejecutar nuevamente SQL. El script `sql/crear_tablas_actas_resumen_destruccion.sql` se conserva para ambientes futuros; `IF NOT EXISTS` no valida tablas divergentes.

```bash
cd /var/www/html/farmaciaqf-pre
git status --short
git branch --show-current
git pull --ff-only origin develop
```

Construir fuera del directorio activo para no reemplazar el JAR durante compilación ni ejecutar pruebas de contexto. Usar una ruta nueva de build:

```bash
BUILD=$(mktemp -d "$HOME/qf-pre-build.XXXXXX")
git archive HEAD | tar -x -C "$BUILD"
(cd "$BUILD" && mvn -Dtest=DestructionSummaryServiceTest test && mvn -DskipTests package)
```

Si la compilación falla, **no continuar**. Confirmar `test -s "$BUILD/target/v1-0.0.1-SNAPSHOT.jar"`. En ventana de pruebas, copiar el jar en forma atómica, respaldando el anterior; conservar `memory.conf`, permisos, secretos y uploads. Ejecutar desde la raíz PRE:

```bash
JAR=/var/www/html/farmaciaqf-pre/target/v1-0.0.1-SNAPSHOT.jar
BACKUP="$JAR.bak-$(date +%Y%m%d-%H%M%S)"
sudo cp -a "$JAR" "$BACKUP" && \
  sudo install -m 644 "$BUILD/target/v1-0.0.1-SNAPSHOT.jar" "$JAR.new" && \
  sudo mv -f "$JAR.new" "$JAR" && \
  sudo systemctl restart farmaciaqf-pre
sudo systemctl status farmaciaqf-pre --no-pager -l
sudo journalctl -u farmaciaqf-pre -n 80 --no-pager
```

Comprobar `Started V1Application`, Swagger `/docs`, endpoints, login y roles. Si el nuevo JAR falla, restaurar el respaldo con copia a `.rollback` y `mv` al JAR, y reiniciar únicamente PRE. No intervenir MySQL ni PROD. Verificar también que PROD sigue activo. Los DDL de MySQL se confirman implícitamente y no se revierten mediante rollback de la aplicación.

## Pruebas funcionales en PRE — pendientes de ejecutar

Usar actas y muestras de prueba, nunca reales. Postman: definir `baseUrl`, `token`, `summaryId`, `headerId1`, `headerId2`, `methodId`. La colección adjunta no contiene credenciales. Verificar:

1. Login PRE y lista/candidatos con token de roles habilitados; solicitud sin token debe ser rechazada.
2. POST con dos actas válidas: 201, estado BORRADOR y `sourceActNumber` igual al original. Verificar `userId` del usuario autenticado.
3. GET detalle/trazabilidad: mismos IDs de acta, detalle y sustancia; mismos números, NUE y nsubstance. Confirmar que las consultas no alteran datos.
4. POST repetido con el mismo `actNumber`: 409. Otro número con acta ya asociada a resumen vigente: 409. Enviar [id,id]: 400. ID inexistente: 404. Acta borrada o número inválido: rechazo.
5. PUT borrador con selección modificada: conserva snapshot de número en vínculos retenidos; modifica solo las relaciones nuevas. Sin método es borrador válido; emisión sin método debe fallar.
6. Emitir con método válido; confirmar que el cambio de estado no cambia datos de origen. PUT/DELETE de emitida: 409. Anular como ADMINISTRATIVO: 403; como ADMIN: 200 y trazabilidad conservada. DELETE borrador: 204 y desaparece del listado; verificar `deleted_at` en SQL y relaciones retenidas.
7. Hacer dos creaciones simultáneas con diferente número e igual acta de prueba: solo una debe tener éxito; la otra 409 (si hay bloqueo/deadlock revisar log y reintentar). Verificar que no queden resúmenes parciales.
8. Probar volumen de datos y memoria PRE, y confirmar reglas de emisión con el requirente antes de producción.

Consultas SQL de solo lectura, antes y después de la prueba:

```sql
SELECT COUNT(*) FROM destructions_headers;
SELECT COUNT(*) FROM destructions_details;
SELECT COUNT(*) FROM substances;
SELECT COUNT(*) FROM destructions_items;
SELECT s.id, s.act_number, s.state, i.destruction_header_id, i.source_act_number,
       h.act_number AS current_act_number, h.deleted_at
FROM destruction_summaries s JOIN destruction_summary_items i ON i.destruction_summary_id=s.id
JOIN destructions_headers h ON h.id=i.destruction_header_id
ORDER BY s.id,i.id;
```

Ejecutar en un período sin operaciones de terceros si se comparan recuentos. Revisar además los registros originales concretos; recuentos por sí solos no demuestran que no hubo cambios en los datos.

## Producción — solo después de conformidad funcional y autorización

No mezclar directamente `develop` completo en `main`: el respaldo PRE tiene `application.properties` y configuración propia. Revisar diferencias y trasladar exclusivamente el commit aislado de este módulo mediante PR/cherry-pick desde una rama basada en `main`. Validar compatibilidad de las tres PK existentes en PROD (INT firmado), comprobar si tablas nuevas ya existen, hacer respaldo verificable y crear las tablas con el SQL versionado en `farmaciaqf` dentro de la ventana autorizada. Verificar los cuatro FK y los tipos. Compilar el código de main con Java 17 y pruebas; el JAR de PROD es `/var/www/html/famaciaqf-api/app.jar` y su servicio `farmaciaqf-api` (puerto 8889). Nunca utilizar el JAR/configuración de PRE para PROD. Respaldar el JAR productivo, desplegar atómicamente y reiniciar solo el servicio productivo durante la ventana. Confirmar login, datos previos, endpoints y estabilidad. Si se revierte el JAR, conservar las nuevas tablas y cualquier acta generada; no borrarlas ni restaurar la BD completa sin un plan de recuperación aprobado.
