# Historial de cambios de análisis Ley 20.000

Se agregan tres tablas nuevas para trazabilidad:

- `macroanalysis_history`
- `microanalysis_history`
- `chemical_test_history`

Campos principales:

- `analysis_id`
- `microanalysis_id` cuando aplica
- `chemical_test_id` cuando aplica
- `old_data` JSON
- `new_data` JSON
- `changed_by_user_id`
- `change_reason`
- `changed_at`

## Endpoints agregados

### Macroanálisis

- `POST /api/v1/macroanalysis_history`
- `GET /api/v1/macroanalysis_history`
- `GET /api/v1/macroanalysis_history/{id}`
- `GET /api/v1/macroanalysis_history/by-analysis/{analysisId}`
- `GET /api/v1/macroanalysis_history/getAllPaginated?analysisId=1`
- `GET /api/v1/macroanalysis_history/getAllPaginated?userId=1`

### Microanálisis

- `POST /api/v1/microanalysis_history`
- `GET /api/v1/microanalysis_history`
- `GET /api/v1/microanalysis_history/{id}`
- `GET /api/v1/microanalysis_history/by-analysis/{analysisId}`
- `GET /api/v1/microanalysis_history/by-microanalysis/{microanalysisId}`
- `GET /api/v1/microanalysis_history/getAllPaginated?analysisId=1`
- `GET /api/v1/microanalysis_history/getAllPaginated?microanalysisId=1`
- `GET /api/v1/microanalysis_history/getAllPaginated?userId=1`

### Ensayo químico

- `POST /api/v1/chemical_test_history`
- `GET /api/v1/chemical_test_history`
- `GET /api/v1/chemical_test_history/{id}`
- `GET /api/v1/chemical_test_history/by-analysis/{analysisId}`
- `GET /api/v1/chemical_test_history/by-chemical-test/{chemicalTestId}`
- `GET /api/v1/chemical_test_history/getAllPaginated?analysisId=1`
- `GET /api/v1/chemical_test_history/getAllPaginated?chemicalTestId=1`
- `GET /api/v1/chemical_test_history/getAllPaginated?userId=1`

## Ejemplo POST macroanálisis

```json
{
  "analysis": { "id": 1 },
  "oldData": {
    "color": "verde",
    "smell": "característico"
  },
  "newData": {
    "color": "verde oscuro",
    "smell": "característico"
  },
  "changedByUser": { "id": 1 },
  "changeReason": "Corrección solicitada durante validación del informe"
}
```

## Ejemplo POST microanálisis

```json
{
  "microanalysis": { "id": 1 },
  "analysis": { "id": 1 },
  "oldData": {
    "ttgland": "N/A"
  },
  "newData": {
    "ttgland": "Presente"
  },
  "changedByUser": { "id": 1 },
  "changeReason": "Ajuste de estructuras observadas"
}
```

## Ejemplo POST ensayo químico

```json
{
  "chemicalTest": { "id": 1 },
  "analysis": { "id": 1 },
  "oldData": {
    "conclution": "Pendiente"
  },
  "newData": {
    "conclution": "Resultado informado según análisis realizado"
  },
  "changedByUser": { "id": 1 },
  "changeReason": "Corrección de conclusión"
}
```

## Despliegue en servidor

No ejecutar scripts de creación general de base de datos.

Como `spring.jpa.hibernate.ddl-auto=update`, Hibernate puede crear las tablas al reiniciar el backend. Si se prefiere crear manualmente antes, ejecutar solo este script incremental:

```bash
mysql -u farmaciaqf_user -p farmaciaqf < sql/crear_tablas_historial_analisis.sql
```

Luego compilar y reiniciar solo el servicio:

```bash
cd /var/www/html/famaciaqf-api
mvn clean package -DskipTests
ln -sf target/v1-0.0.1-SNAPSHOT.jar app.jar
sudo systemctl restart farmaciaqf-api
sudo systemctl status farmaciaqf-api
```

Esto no reinicia, no borra ni recrea la base de datos.
