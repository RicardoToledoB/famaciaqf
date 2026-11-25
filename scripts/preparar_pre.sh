#!/usr/bin/env bash
# Instalacion inicial PRE. Ejecutar como usuario de despliegue, no como root.
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."
if [[ "$(id -u)" == 0 ]]; then
  echo 'Ejecute sin sudo; el script solicita sudo solo para MySQL.' >&2
  exit 1
fi
if [[ -e config/pre-secrets.properties ]]; then
  echo 'Ya existe config/pre-secrets.properties. No se modifico nada.' >&2
  exit 1
fi
command -v openssl >/dev/null
command -v mysql >/dev/null
umask 077
mkdir -p config
chmod 700 config
# Evitar cambiar o reutilizar una cuenta preexistente con privilegios desconocidos.
existing=$(sudo mysql --protocol=socket --batch --skip-column-names -e "SELECT COUNT(*) FROM mysql.user WHERE User='farmaciaqf_pre_user' AND Host='localhost';")
if [[ "$existing" != 0 ]]; then
  echo 'La cuenta farmaciaqf_pre_user@localhost ya existe. Verifique sus permisos y configure las credenciales existentes manualmente.' >&2
  exit 1
fi
# No reutilizar una base poblada sin una decision expresa del administrador.
tables=$(sudo mysql --protocol=socket --batch --skip-column-names -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='farmaciaqf_pre';")
if [[ "$tables" != 0 ]]; then
  echo 'farmaciaqf_pre ya contiene tablas. Revise antes de continuar; no se modifico la base.' >&2
  exit 1
fi
db_pass=$(openssl rand -hex 24)
jwt_secret=$(openssl rand -hex 48)
admin_pass=$(openssl rand -hex 18)
operator_pass=$(openssl rand -hex 18)
# Los valores aleatorios son hexadecimales, sin caracteres especiales SQL.
sudo mysql --protocol=socket <<SQL
CREATE DATABASE IF NOT EXISTS farmaciaqf_pre CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'farmaciaqf_pre_user'@'localhost' IDENTIFIED BY '$db_pass';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON farmaciaqf_pre.* TO 'farmaciaqf_pre_user'@'localhost';
SQL
# Crear sin sobrescribir un archivo existente.
(set -o noclobber; cat > config/pre-secrets.properties <<PROPS
spring.datasource.password=$db_pass
app.jwt.secret=$jwt_secret
app.seed.admin-password=$admin_pass
app.seed.operator-password=$operator_pass
PROPS
)
chmod 600 config/pre-secrets.properties
mkdir -p uploads/files uploads/analysis-documents
printf '%s\n' 'PRE preparada. Credenciales guardadas en config/pre-secrets.properties (600).' 'No se ha iniciado el backend ni se ha accedido a las tablas de produccion.'
