# TechZone - Sistema de gestión de ventas e inventario

Aplicación de escritorio para administrar el catálogo, las ventas, las compras y
el inventario de TechZone. Está desarrollada en Java con JavaFX y PostgreSQL.

## Funcionalidades

- Inicio de sesión y acceso a módulos según el rol del usuario.
- Gestión y consulta del catálogo de productos, categorías y clientes.
- Punto de venta con selección de cliente, productos, cantidades y método de
  pago; calcula subtotal, IVA y total.
- Cotizaciones con búsqueda de clientes y productos, descuento, observaciones
  y generación de documento PDF.
- Registro e historial de ventas y compras.
- Control de inventario mediante movimientos de entrada, salida y ajustes.
- Consulta de movimientos y reportes de inventario, ventas, rotación y
  rentabilidad.
- Alertas de stock bajo y cálculo de reposición sugerida a partir de las ventas
  recientes.
- Presentación de montos en pesos con separador de miles.

Los comprobantes generados por el sistema son de uso interno; no constituyen
facturación electrónica ante la DIAN.

## Tecnologías

- Java 21 (versión objetivo de compilación configurada en Maven).
- JavaFX 23.0.2.
- Maven.
- PostgreSQL y controlador JDBC 42.7.4.
- HikariCP 5.1.0 para el pool de conexiones.
- JUnit Jupiter 5.10.2 para pruebas.
- Apache PDFBox 2.0.30 para documentos PDF.
- jBCrypt para el manejo de contraseñas.

## Arquitectura

La aplicación organiza sus responsabilidades en capas:

```text
View -> Controller -> Services -> DAO -> PostgreSQL
```

## Estructura del proyecto

```text
proyecto-integrador-pii/
├── src/
│   ├── main/
│   │   ├── java/Proyecto/
│   │   │   ├── Model/       Modelos del dominio
│   │   │   ├── Controller/  Controladores
│   │   │   ├── services/    Lógica de negocio
│   │   │   ├── dao/         Consultas y acceso a PostgreSQL
│   │   │   ├── View/        Interfaz JavaFX
│   │   │   ├── util/        Conexión y utilidades
│   │   │   └── MainGUI.java Punto de entrada
│   │   └── resources/       Recursos de la aplicación
│   └── test/                Pruebas automatizadas
├── assets/                  Imágenes y recursos locales
├── Techzone.sql             Esquema y datos iniciales de PostgreSQL
├── MER.png                  Diagrama entidad-relación
├── config.properties        Configuración local (no versionar)
└── pom.xml                  Dependencias y tareas Maven
```

## Requisitos previos

- JDK 21 o superior.
- Maven 3.9 o superior.
- Una base de datos PostgreSQL accesible desde la aplicación (por ejemplo,
  Neon).
- Credenciales de conexión configuradas en `config.properties`.

## Configuración de la base de datos

La aplicación carga `config.properties` desde el directorio de trabajo. Crea el
archivo en la raíz del proyecto usando valores de tu propia instancia:

```properties
db.motor=postgresql
db.host=tu-host-pooler.neon.tech
db.puerto=5432
db.nombre=neondb
db.usuario=tu_usuario
db.contrasena=tu_contrasena
db.schema=techzone
db.ssl=true
db.timeout_conexion=30
db.conexiones_max=10
db.conexiones_min=1
```

También se admite una URL JDBC completa mediante la propiedad `db.url`. No
incluyas credenciales reales en el repositorio ni las compartas públicamente.
El archivo `config.properties` está excluido por `.gitignore`.

El script `Techzone.sql` crea el esquema en minúsculas `techzone` y sus tablas,
índices, triggers y datos iniciales. **Advertencia:** el script elimina y vuelve
a crear el esquema, por lo que ejecutar el script sobre una base existente puede
borrar todos sus datos. Úsalo solo en una base nueva o después de hacer una
copia de seguridad.

## Compilar, probar y ejecutar

Desde la raíz del repositorio:

```powershell
# Compilar
mvn clean compile

# Ejecutar las pruebas
mvn test

# Iniciar la aplicación JavaFX
mvn javafx:run

# Crear el JAR
mvn package
```

JavaFX selecciona el clasificador nativo según el perfil del sistema operativo
configurado en `pom.xml`.

## Solución de problemas

- **No se encuentra `config.properties`:** créalo en el directorio desde el que
  se ejecuta Maven y comprueba que contiene las propiedades requeridas.
- **Error de conexión:** verifica el host, puerto, base de datos, usuario,
  contraseña y que PostgreSQL permita conexiones desde tu red.
- **No se encuentran las tablas:** confirma que `Techzone.sql` se ejecutó en la
  base de datos configurada y que `db.schema=techzone`.
- **La primera conexión tarda:** Neon puede tardar en reactivar una instancia
  inactiva; las conexiones posteriores usan el pool HikariCP.

## Diagrama entidad-relación

![Diagrama entidad-relación de TechZone](MER.png)

## Autoría

Proyecto Integrador - Programación II.
Allan Caicedo
