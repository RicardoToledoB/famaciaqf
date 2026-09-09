# Despliegue - Documentos Adjuntos a Análisis Ley 20.000

## Objetivo

Se agrega una nueva tabla `analysis_documents` para poder adjuntar documentos a los análisis del sistema Ley 20.000.

## Campos principales

- `id`
- `user_id`
- `analysis_id`
- `description`
- `size`
- `path`
- `type`
- `name`
- `created_at`
- `updated_at`
- `deleted_at`

## Archivos agregados

- `src/main/java/com/farmacia/v1/entity/AnalysisDocumentEntity.java`
- `src/main/java/com/farmacia/v1/dto/AnalysisDocumentDTO.java`
- `src/main/java/com/farmacia/v1/repository/AnalysisDocumentRepository.java`
- `src/main/java/com/farmacia/v1/service/IAnalysisDocumentService.java`
- `src/main/java/com/farmacia/v1/service/impl/AnalysisDocumentServiceImpl.java`
- `src/main/java/com/farmacia/v1/controller/AnalysisDocumentController.java`
- `sql/crear_tabla_analysis_documents.sql`

## Endpoints disponibles

### Listar documentos activos

```http
GET /api/v1/analysis_documents
```

### Listar todos, incluyendo eliminados

```http
GET /api/v1/analysis_documents/all
```

### Obtener por ID

```http
GET /api/v1/analysis_documents/{id}
```

### Obtener documentos por análisis

```http
GET /api/v1/analysis_documents/by-analysis/{analysisId}
```

### Subir documento asociado a análisis

```http
POST /api/v1/analysis_documents/upload
Content-Type: multipart/form-data
```

Parámetros:

- `file`: archivo adjunto
- `analysis_id`: ID del análisis
- `user_id`: ID del usuario
- `description`: descripción opcional

### Descargar documento

```http
GET /api/v1/analysis_documents/download/{id}
```

### Eliminar documento

```http
DELETE /api/v1/analysis_documents/{id}
```

### Restaurar documento eliminado

```http
POST /api/v1/analysis_documents/{id}/restore
```

## Despliegue seguro

Este cambio no requiere reiniciar, borrar ni recrear la base de datos.

Como el proyecto mantiene `spring.jpa.hibernate.ddl-auto=update`, Hibernate debería crear la tabla automáticamente al levantar el servicio.

De todas formas, se incluye un script SQL seguro por si se desea crear la tabla manualmente:

```bash
mysql -u farmaciaqf_user -p farmaciaqf < sql/crear_tabla_analysis_documents.sql
```

Luego compilar y reiniciar solo el servicio:

```bash
cd /var/www/html/famaciaqf-api
mvn clean package -DskipTests
ln -sf target/v1-0.0.1-SNAPSHOT.jar app.jar
sudo systemctl restart farmaciaqf-api
sudo systemctl status farmaciaqf-api
```

## Pruebas rápidas

Subir documento:

```bash
curl -i -X POST "https://farmaciaqf-api.dssm.cl/api/v1/analysis_documents/upload" \
  -H "Authorization: Bearer TU_TOKEN" \
  -F "file=@/ruta/documento.pdf" \
  -F "analysis_id=1" \
  -F "user_id=1" \
  -F "description=Documento adjunto al análisis"
```

Listar documentos de un análisis:

```bash
curl -i "https://farmaciaqf-api.dssm.cl/api/v1/analysis_documents/by-analysis/1" \
  -H "Authorization: Bearer TU_TOKEN"
```

Descargar documento:

```bash
curl -L "https://farmaciaqf-api.dssm.cl/api/v1/analysis_documents/download/1" \
  -H "Authorization: Bearer TU_TOKEN" \
  -o documento_descargado.pdf
```
