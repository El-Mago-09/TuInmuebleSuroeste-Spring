# Tu Inmueble Suroeste – Módulos con Spring Boot

Plataforma inmobiliaria para publicar, consultar y gestionar inmuebles en venta y arriendo en el Suroeste Antioqueño.

**Evidencia:** GA7-220501096-AA3-EV01 – Codificación de módulos del software stand-alone, web y móvil
**Programa:** Análisis y Desarrollo de Software – SENA · Ficha 3336217
**Aprendiz:** Ometh Martinez Potes · **Instructor:** Edgar Camilo Figueroa Rivera

## Qué cambia frente a la evidencia anterior (AA2)

| AA2 (Servlets/JSP) | AA3 (esta evidencia) |
|---|---|
| Java "puro": Servlets, JSP, JDBC y DAO escritos a mano | **Framework Spring Boot 4** (Spring MVC, Spring Data JPA, Bean Validation) |
| Un solo módulo: CRUD de la tabla `inmuebles` | **5 módulos**: usuarios y autenticación, inmuebles, solicitudes, favoritos y administración |
| Solo páginas web | **API REST (JSON)** probada con Postman, **más** interfaz web que se adapta al celular |
| Pruebas manuales | **30 pruebas automáticas** (JUnit + MockMvc) y una colección de Postman con 43 peticiones |

## Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 4.1.3 (Spring MVC, Spring Data JPA / Hibernate, Bean Validation) |
| Vistas web | Thymeleaf + HTML5/CSS3 (diseño mobile first con la identidad del prototipo de Figma) |
| Base de datos | MySQL 8 (la misma base `tu_inmueble_suroeste` de las evidencias anteriores) |
| Seguridad | Contraseñas cifradas con BCrypt (`spring-security-crypto`), sesión HTTP, control por rol |
| Construcción | Maven Wrapper (`mvnw`): no hace falta instalar Maven |
| Pruebas | JUnit 5, MockMvc, H2 en memoria, Postman |
| Versionamiento | Git + GitHub |

## Arquitectura (MVC en capas)

```
Navegador / Postman / app móvil
        │  HTTP (HTML o JSON)
        ▼
controlador/  (Spring MVC, páginas Thymeleaf)      api/  (@RestController, JSON)
        │                                             │
        └──────────────► servicio/ ◄──────────────────┘   reglas de negocio (una sola vez)
                             │
                       repositorio/   Spring Data JPA (interfaces, sin SQL repetido)
                             │
                         modelo/      entidades JPA = tablas de MySQL
                             │
                     MySQL · tu_inmueble_suroeste
```

* **Una sola configuración de conexión**: `src/main/resources/application.properties` (URL) y `config/application.properties` (usuario y contraseña, fuera de Git). Ningún módulo repite la cadena de conexión.
* Los controladores web y la API usan **los mismos servicios**, así la regla de negocio se escribe una sola vez.
* `spring.jpa.hibernate.ddl-auto=validate`: Hibernate **comprueba** que las entidades coincidan con las tablas creadas por los scripts SQL, pero nunca cambia la base de datos.

## Estructura

```
TuInmuebleSuroeste-Spring/
├── pom.xml                         dependencias (Maven)
├── mvnw / mvnw.cmd                 Maven Wrapper
├── application-local.properties.example   plantilla de credenciales
├── sql/
│   ├── 00_crear_usuario_app.sql    usuario de MySQL para la app (no se usa root)
│   ├── 01_Tu_Inmueble_Suroeste.sql crea la base y las 6 tablas
│   ├── 02_datos_prueba.sql         datos de la evidencia anterior
│   └── 03_ajustes_spring.sql       foto del inmueble, cuentas y datos de prueba
├── postman/
│   └── TuInmuebleSuroeste.postman_collection.json
└── src/
    ├── main/java/com/tuinmueble/
    │   ├── TuinmuebleSpringApplication.java   arranque de Spring Boot
    │   ├── modelo/        Usuario, Inmueble, Solicitud, Favorito (entidades JPA)
    │   ├── repositorio/   interfaces Spring Data JPA
    │   ├── servicio/      reglas de negocio + excepciones
    │   ├── controlador/   páginas web (público, cuenta, publicar, admin/)
    │   ├── api/           servicios REST (auth, usuarios, inmuebles, solicitudes, favoritos)
    │   └── config/        sesión, interceptores de seguridad, configuración MVC
    ├── main/resources/
    │   ├── application.properties
    │   ├── messages.properties   mensajes de validación en español
    │   ├── templates/            vistas Thymeleaf
    │   └── static/               CSS y logotipo
    └── test/                     pruebas automáticas (H2 en memoria)
```

## Módulos y requisitos que cubren

| Módulo | Funcionalidad | Web | API |
|---|---|---|---|
| Usuarios y autenticación | Crear cuenta (siempre rol cliente), ingresar, salir, datos del usuario | `/registro`, `/ingresar` | `/api/auth/*` |
| Inmuebles | Catálogo con filtros (texto, municipio, tipo, operación, precio máximo, disponibles), detalle, publicar, editar, eliminar | `/`, `/catalogo`, `/inmuebles/{id}`, `/publicar` | `/api/inmuebles` |
| Solicitudes | Solicitar información o visita; el propietario aprueba o rechaza | detalle y `/mi-cuenta` | `/api/solicitudes` |
| Favoritos | Guardar y quitar inmuebles | `/favoritos` | `/api/favoritos` |
| Administración | Indicadores, gestión de usuarios y roles, estado de inmuebles, solicitudes | `/admin/*` | `/api/usuarios`, `/api/solicitudes` |

### Reglas de negocio implementadas

* El correo debe tener formato válido con dominio (ej. `@ejemplo.com`) y no se repite (sin importar mayúsculas). La contraseña tiene mínimo 8 caracteres con letras y números y se guarda cifrada (BCrypt); nunca sale en el JSON.
* El registro público siempre crea rol **cliente**, aunque se envíe otro rol.
* Solo el propietario o un administrador editan o eliminan un inmueble.
* No se solicita un inmueble propio, ni uno que no esté *disponible*, ni se duplica una solicitud pendiente.
* Una solicitud se responde una sola vez y solo la responde el propietario o un administrador.
* No se elimina un inmueble con solicitudes ni un usuario con inmuebles o solicitudes (respeta las restricciones `ON DELETE RESTRICT` de la base de datos).

## API REST

URL base: `http://localhost:8080/api`. Las respuestas y los errores son JSON:
`{"estado": 400, "error": "Hay datos no válidos.", "campos": {"precio": "El precio debe ser mayor que cero."}}`

| Método | Ruta | Acceso | Respuesta |
|---|---|---|---|
| POST | `/auth/registro` | público | 201 usuario creado |
| POST | `/auth/ingresar` | público | 200 (cookie de sesión) / 401 |
| GET | `/auth/yo` | sesión | 200 / 401 |
| POST | `/auth/salir` | público | 200 |
| GET | `/inmuebles?texto=&municipio=&tipo=&operacion=&precioMaximo=&soloDisponibles=` | público | 200 lista |
| GET | `/inmuebles/{id}` | público | 200 / 404 |
| GET | `/inmuebles/municipios` | público | 200 lista |
| POST | `/inmuebles` | sesión | 201 / 400 / 401 |
| PUT | `/inmuebles/{id}` | propietario o admin | 200 / 400 / 409 |
| DELETE | `/inmuebles/{id}` | propietario o admin | 204 / 409 |
| GET | `/solicitudes` | admin | 200 / 403 |
| GET | `/solicitudes/enviadas` · `/solicitudes/recibidas` | sesión | 200 |
| POST | `/solicitudes` `{"idInmueble":3,"mensaje":"..."}` | sesión | 201 / 409 |
| PATCH | `/solicitudes/{id}/estado` `{"estado":"aprobada"}` | propietario o admin | 200 / 409 |
| DELETE | `/solicitudes/{id}` | admin | 204 |
| GET | `/favoritos` | sesión | 200 |
| POST | `/favoritos/{idInmueble}` (agrega o quita) | sesión | 200 |
| GET | `/usuarios` · `/usuarios/{id}` | admin (o el mismo usuario) | 200 / 403 |
| POST · PUT · DELETE | `/usuarios[/{id}]` | admin (PUT también el mismo usuario) | 201 / 200 / 204 / 409 |

Códigos: **400** datos inválidos · **401** no ha ingresado o credenciales incorrectas · **403** sin permiso · **404** no existe · **409** regla de negocio.

## Cómo ejecutarlo en otro equipo

### Requisitos

* **JDK 21** (por ejemplo Eclipse Temurin 21).
* **MySQL 8** (Server + Workbench).
* Maven no hace falta: el proyecto trae `mvnw`.

### Pasos

1. **Base de datos.** En MySQL Workbench, con la conexión de `root`, ejecute en este orden:
   1. `sql/01_Tu_Inmueble_Suroeste.sql`
   2. `sql/00_crear_usuario_app.sql`. Antes cambie `CAMBIE_ESTA_CONTRASENA` por una contraseña suya.
   3. `sql/02_datos_prueba.sql`
   4. `sql/03_ajustes_spring.sql`
2. **Credenciales.** Copie `application-local.properties.example` como `config/application.properties` y escriba la contraseña del paso 1. Esa carpeta está en `.gitignore`, así que la contraseña nunca se sube a GitHub. También puede usar las variables de entorno `DB_USER` y `DB_PASSWORD`.
3. **Ejecutar** desde la carpeta del proyecto:
   ```
   mvnw.cmd spring-boot:run        (Windows)
   ./mvnw spring-boot:run          (Linux / macOS)
   ```
4. Abra **http://localhost:8080** para la web o **http://localhost:8080/api/inmuebles** para la API.

### Cuentas de prueba

Las crea `sql/03_ajustes_spring.sql`. Son solo para pruebas.

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@tuinmueble.test | Admin2026 |
| Cliente (propietaria) | propietario.prueba@ejemplo.com | Cliente2026 |
| Cliente (interesado) | carlos.rios@ejemplo.com | Cliente2026 |

## Pruebas

* **Automáticas:** `mvnw.cmd test` corre 30 pruebas sobre una base H2 en memoria, sin tocar MySQL:
  * `ValidacionesTest`: validaciones de campos: obligatorios, correo, textos, números, longitudes y caracteres especiales (12 pruebas).
  * `ServiciosTest`: reglas de negocio (11 pruebas).
  * `ApiTest`: códigos HTTP, validaciones y permisos (6 pruebas).
  * Arranque del contexto (1 prueba).
* **Postman:** importe `postman/TuInmuebleSuroeste.postman_collection.json` y ejecútela completa con *Run collection*. Son 43 peticiones en 5 carpetas, cada una con su prueba de código HTTP. Antes de ejecutarla, recargue los scripts `01`, `02` y `03`, porque la colección crea y aprueba solicitudes.

## Estándar de codificación

| Elemento | Convención | Ejemplo |
|---|---|---|
| Paquetes | minúsculas, por capa | `com.tuinmueble.servicio` |
| Clases | PascalCase, sustantivos; sufijo según la capa | `InmuebleServicio`, `InmuebleRepositorio`, `InmuebleApi` |
| Métodos y variables | camelCase, verbos en los métodos | `buscarPorId`, `idPropietario` |
| Constantes | MAYÚSCULAS_CON_GUION | `REGLA_CONTRASENA`, `ESTADOS` |
| Tablas y columnas | snake_case (base de datos) mapeadas con `@Column` | `fecha_publicacion` → `fechaPublicacion` |
| Comentarios | Javadoc en clases y métodos públicos, en español | `/** Busca un inmueble por id ... */` |
| Formato | 4 espacios, llaves en la misma línea, máximo ~120 caracteres por línea | |
| Inyección | por constructor, campos `private final` | |

## Repositorio

https://github.com/El-Mago-09/TuInmuebleSuroeste-Spring
