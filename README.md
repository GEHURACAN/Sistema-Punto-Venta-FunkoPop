# Sistema de Punto de Venta (POS) — Funko Pop

Aplicación de escritorio desarrollada en **Java (Swing)** con **Apache NetBeans** y **MySQL** para la gestión de inventario, ventas, control de acceso y calificaciones de productos Funko Pop.

## Estructura del Repositorio
- `src/`: Código fuente en Java (vistas JFrame, clases DAO y configuración de conexión JDBC).
- `nbproject/` y `build.xml`: Configuración del proyecto para abrir y compilar directamente en Apache NetBeans.
- `pop_funkos_respaldo.sql`: Respaldo completo de la base de datos `pop_funkos` (estructura e inserciones con imágenes `LONGBLOB` en formato hexadecimal) para las tablas `usuarios`, `productos`, `ventas`, `calificaciones` y `bitacora_acceso`.

## Cómo ejecutar el proyecto en local

1. **Restaurar la base de datos en MySQL / MariaDB:**
   Crea el esquema `pop_funkos` e importa el archivo `.sql` incluido en este repositorio:
   ```sql
   CREATE DATABASE pop_funkos;
   USE pop_funkos;
   SOURCE pop_funkos_respaldo.sql;
