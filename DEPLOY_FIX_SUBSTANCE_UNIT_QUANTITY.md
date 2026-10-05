# Fix update Substance unit_quantity

## Problema

Al actualizar una sustancia mediante el endpoint de `substances`, el campo `unit_quantity` no se estaba persistiendo.

## Causa

En `SubstanceServiceImpl.update(...)` el DTO recibía el campo, y tanto la entidad como el mapper general ya lo soportaban, pero el método de actualización no copiaba estos campos hacia la entidad antes de guardar.

## Corrección aplicada

Archivo modificado:

```text
src/main/java/com/farmacia/v1/service/impl/SubstanceServiceImpl.java
```

Se agregaron en el método `update`:

```java
entity.setMeasurement_type(dto.getMeasurement_type());
entity.setUnit_quantity(dto.getUnit_quantity());
```

## Despliegue

```bash
cd /var/www/html/famaciaqf-api
mvn clean package -DskipTests
ln -sf target/v1-0.0.1-SNAPSHOT.jar app.jar
sudo systemctl restart farmaciaqf-api
sudo systemctl status farmaciaqf-api
```

## Base de datos

No requiere ejecutar SQL.
No reinicia, borra ni recrea la base de datos.
