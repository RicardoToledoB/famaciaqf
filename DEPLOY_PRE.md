# Farmacia QF / Ley 20.000 — Preproducción

Base: ZIP consolidado del 5 de octubre (historiales, documentos adjuntos y unit_quantity). Este paquete se aplica exclusivamente en `develop`. No incluye un clon de Git ni cambios de producción.

| Parámetro | PRE |
|---|---|
| Rama | develop |
| Directorio servidor | /var/www/html/farmaciaqf-pre |
| MySQL | farmaciaqf_pre |
| Cuenta MySQL | farmaciaqf_pre_user@localhost |
| Puerto | 8890 (verificar disponibilidad) |
| API propuesta | https://farmaciaqf-pre-api.dssm.cl |
| Frontend permitido | https://ley20000-pre.dssm.cl |
| Java | 17 |

## 1. Git desde el Mac

Descomprimir y copiar el contenido sobre el repositorio local, conservando su carpeta `.git`. Incluir archivos ocultos como `.gitignore`. Verificar `git branch --show-current` (debe ser develop) y `git status`. No subir credenciales, archivos de configuración local, uploads ni JARs. Si app.jar ya está versionado, usar `git rm --cached --ignore-unmatch app.jar` antes del commit. Revisar el diff y subir exclusivamente a develop.

## 2. Servidor Linux

En el clon PRE, ejecutar:

```bash
cd /var/www/html/farmaciaqf-pre
git switch develop
git pull --ff-only origin develop
sudo ss -ltnp | grep ':8890'
```

Si hay un proceso en el puerto, resolver el conflicto antes de iniciar. El siguiente script requiere MySQL local, openssl y acceso administrativo mediante `sudo mysql` (autenticación por socket). Ejecutarlo una vez y sin sudo externo:

```bash
bash scripts/preparar_pre.sh
mvn clean package -DskipTests
java -jar target/v1-0.0.1-SNAPSHOT.jar
```

El script crea exclusivamente la base y cuenta PRE, sin DROP, TRUNCATE ni importación de producción. Genera claves independientes para MySQL, JWT y los usuarios iniciales admin y operador. El archivo `config/pre-secrets.properties` queda fuera de Git con permisos 600; si no existe, Spring Boot no inicia. No copiar ese archivo a producción. Las claves de los usuarios iniciales se usan al crearlos; no cambian usuarios ya existentes. Consultar solo las claves de login con `grep '^app.seed.' config/pre-secrets.properties` y compartirlas por canal seguro. Si ya existe la cuenta o hay tablas PRE, el script se detiene; revisar manualmente antes de seguir.

En otra terminal, verificar:

```bash
curl -i http://127.0.0.1:8890/api-docs
sudo mysql -e "SHOW TABLES FROM farmaciaqf_pre; SHOW GRANTS FOR 'farmaciaqf_pre_user'@'localhost';"
```

Hibernate crea las tablas mediante update. `spring.sql.init.mode=never` evita carga automática del SQL. En una base PRE nueva y sin datos funcionales, se pueden cargar los catálogos iniciales (sin los policías de ejemplo) con:

```bash
mysql -u farmaciaqf_pre_user -p farmaciaqf_pre < sql/catalogos_pre.sql
```

La clave MySQL se obtiene del archivo privado. El SQL de catálogos presupone tablas vacías e IDs iniciales; no ejecutar sobre una base ya utilizada. Los scripts históricos de despliegue son referencia; no ejecutar sus comandos para producción en PRE.

## 3. Antes de publicar

No crear aún el VirtualHost público hasta verificar login, datos y CORS. El proceso PRE debe ejecutarse con directorio de trabajo `/var/www/html/farmaciaqf-pre`: los controladores usan rutas de adjuntos relativas a ese directorio. Para el servicio systemd utilizar un usuario Linux dedicado, con acceso a la configuración PRE y uploads PRE, sin permisos sobre archivos o configuración de PROD. Restringir también el acceso directo por Apache a los directorios de código y adjuntos bajo `/var/www/html`. El puerto está ligado a loopback; usar Apache como proxy. Restringir el acceso de PRE a usuarios autorizados, preferiblemente red institucional/VPN. No copiar registros, adjuntos ni credenciales de producción. Verificar que el frontend PRE consume únicamente la API PRE. Swagger apunta al mismo origen desde el que se abre.

## 4. Futuros pases a producción

No fusionar develop a main sin revisión: esta versión modifica la configuración por ambiente, CORS, Swagger y el inicializador de usuarios. Mantener los archivos de producción y sus credenciales locales, revisar las diferencias de configuración, y trasladar solamente cambios funcionales aprobados o adoptar perfiles separados para ambas ramas antes de fusionarlas. No utilizar los scripts de creación de PRE para PROD.

## Validación de entrega

Se revisaron archivos y se conservaron los cambios previos. El script se comprobó sintácticamente; no se ejecutó contra el servidor ni se verificó la disponibilidad de puerto/DNS. Compilar y validar en PRE antes de publicar.
