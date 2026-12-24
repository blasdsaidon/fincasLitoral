# Fincas del Litoral | Guía para la IA y el equipo

Esta guía corresponde a la aplicación de la rama `development` presentada el
23/12/2026 (código `deca052`). Es la versión con MySQL, no la demo con H2.
Si te piden «levantar el programa», ejecutá la aplicación local sin cambiar
el código. No hagas migraciones ni importes respaldos por iniciativa propia.

## Preparar el equipo

1. Cloná la rama con `git clone --branch development https://github.com/blasdsaidon/fincasLitoral.git`
   y entrá con `cd fincasLitoral`. Si ya hay una copia, revisá `git status -sb`
   antes de cambiar de rama. Conservá los cambios locales.
2. Usá un JDK 21 y MySQL local. Comprobá `java -version` y `javac -version`.
   Aunque el POM indica Java 8, el código usa métodos posteriores. Hay un
   wrapper de Maven, por lo que no es obligatorio instalar Maven aparte.
3. El repositorio no incluye la base de trabajo. Para probar, creá una base
   **nueva y vacía** desde un cliente MySQL con permisos de administración.
   Reemplazá el marcador por una clave local única. Si la base o el usuario
   ya existen, detenete y comprobá a quién pertenecen; no los borres.

~~~sql
CREATE DATABASE fincas_local CHARACTER SET utf8mb4;
CREATE USER 'fincas_app'@'localhost' IDENTIFIED BY 'REEMPLAZAR_POR_CLAVE_LOCAL';
GRANT ALL PRIVILEGES ON fincas_local.* TO 'fincas_app'@'localhost';
~~~

## Configuración local

Creá `fincas-local.properties` **fuera del repositorio**, al lado de la
carpeta `fincasLitoral`, no dentro. El usuario debe completar la clave en
su equipo, sin enviarla por chat. No reutilices las credenciales de los
archivos versionados ni compartas el archivo local, el JAR o los registros.

~~~properties
server.address=127.0.0.1
server.port=8181
server.servlet.session.cookie.name=FINCASORIGINAL
spring.datasource.url=jdbc:mysql://localhost:3306/fincas_local?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=GMT&characterEncoding=UTF-8
spring.datasource.username=fincas_app
spring.datasource.password=REEMPLAZAR_POR_CLAVE_LOCAL
spring.datasource.hikari.read-only=false
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL5InnoDBDialect
spring.jpa.show-sql=false
spring.sql.init.mode=never
~~~

Usá `update` solo para crear las tablas en la base nueva. Después del primer
arranque, cambiá el valor a `none`. Para una base existente, usá `none`
desde el principio y confirmá el destino y el respaldo con el responsable.
No uses `create` ni `create-drop`. Comprobá que no haya variables de entorno
de Spring que apunten a otra base o anulen estos ajustes.

## Compilar y arrancar

Desde la raíz del proyecto, donde está `pom.xml`, elegí **una** opción:

- macOS o Linux: `sh ./mvnw -DskipTests package`
- Windows (PowerShell): `.\mvnw.cmd -DskipTests package`
- Con Maven instalado: `mvn -DskipTests package`

La primera compilación puede necesitar Internet. Luego, en esa misma
carpeta, ejecutá en una sola línea:

~~~text
java -Djava.awt.headless=true -jar target/fincasdellitoral-0.0.1-SNAPSHOT.jar --spring.config.location=file:../fincas-local.properties
~~~

No omitas `--spring.config.location`: reemplaza la configuración incluida
en el JAR y evita arrancar con la base equivocada si falta el archivo.
El modo headless desactiva el cartel de Swing, no la interfaz web.
En un IDE, abrí el POM como proyecto Maven, usá la raíz como directorio
de trabajo y pasá la misma opción de configuración a la aplicación.

1. Esperá `Started FincasdellitoralApplication`. Dejá la terminal abierta.
2. En una base nueva, abrí http://127.0.0.1:8181/registrar y creá un usuario
   de prueba con clave de al menos 6 caracteres. No es el usuario de MySQL.
3. Ingresá en http://127.0.0.1:8181/login y verificá que abran la pantalla
   de creación, la lista de contratos y Honorarios. Una lista vacía es normal.
4. Para detener el proceso, usá Ctrl+C en su terminal. Para volver a abrirlo
   sin cambios de código, repetí solo el comando de Java.

## Cómo funciona

- En `/`, cargá locador (propietario), locatario (inquilino), al menos un
  codeudor y el inmueble. Luego creá el contrato con sus fechas, seguro,
  índice, período de actualización, porcentaje de honorarios y adjuntos.
  Esta versión admite un locador y un locatario por contrato.
- Se generan dos series de cuotas: locaciones para el inquilino y honorarios
  para la liquidación del propietario. Desde `/contratos`, usá «Ver más»
  para consultar datos, cuotas, importes, documentos e historial.
  `/contratos/{id}` muestra el detalle y `/contrato/{id}` abre la edición.
- El navegador genera el PDF. Al guardarlo en `/api/pdf/guardar`, el sistema
  vincula el recibo a la cuota y la marca como pagada. No hagas esta prueba
  con datos reales. `/mostrar-datos` lista honorarios.
- Usá datos ficticios. Los recibos incluyen identidad y firma de la
  inmobiliaria original: no difundas comprobantes de prueba.

## Dónde revisar y cómo resolver problemas

El punto de entrada es `FincasdellitoralApplication` en
`src/main/java/com/blasdsaidon/fincasdellitoral/`. Revisá `SeguridadWeb`
para el login, `controladores/PortalControlador` para las rutas, `servicio/`
para contratos, pagos y recibos, y `entidades/` y `repositorios/` para datos.
Las vistas Thymeleaf están en `src/main/resources/templates/` y los scripts
y estilos en `src/main/resources/static/`.

- Si el puerto está ocupado, identificá el proceso; no lo cierres sin permiso.
  Elegí otro puerto local y ajustá las URLs.
- Si no conecta, revisá MySQL, puerto, base, permisos y archivo externo.
  No apuntes a otra base para sortear un error.
- Ante «error inesperado», revisá la causa en la terminal sin publicar
  datos personales ni credenciales. Volvé a iniciar sesión después de un
  reinicio. El modo de solo lectura puede fallar incluso al abrir un
  contrato: al ordenar las cuotas, Hibernate puede escribir relaciones.
- Si faltan estilos o no cargan provincias y localidades, comprobá la
  conexión a Internet, las dependencias web externas y el proxy `/georef`.
