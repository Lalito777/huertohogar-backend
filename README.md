# HuertoHogar – Backend (Spring Boot + Oracle Cloud)

API REST de la tienda HuertoHogar (DSY1104 – Desarrollo Fullstack II, EP3).
Expone el catálogo, usuarios, boletas (órdenes) y la autenticación JWT por roles que consume
el frontend **huertohogar-react**.

## Tecnologías
- Java 17, Spring Boot 3.5 (Web, Data JPA, Validation, Security)
- JWT (jjwt 0.12) con access token + refresh token
- Oracle Autonomous Database (Oracle Cloud) con wallet · H2 en memoria para desarrollo y pruebas
- Swagger / OpenAPI (springdoc)
- JUnit 5 + MockMvc

## Modelo de datos
```
USUARIO 1──* BOLETA 1──* DETALLE_BOLETA *──1 PRODUCTO *──1 CATEGORIA
```
| Tabla | Campos principales |
|---|---|
| CATEGORIA | ID_CATEGORIA, NOMBRE (único) |
| PRODUCTO | ID_PRODUCTO (código, ej. FR001), NOMBRE, DESCRIPCION, PRECIO, UNIDAD, STOCK, STOCK_CRITICO, IMAGEN, ID_CATEGORIA |
| USUARIO | ID_USUARIO, RUN (único), NOMBRE, APELLIDOS, CORREO (único), PASSWORD (BCrypt), TELEFONO, FECHA_NACIMIENTO, ROL, REGION, COMUNA, DIRECCION |
| BOLETA | ID_BOLETA, FECHA, TOTAL, ESTADO, ID_USUARIO |
| DETALLE_BOLETA | ID_DETALLE, ID_BOLETA, ID_PRODUCTO, CANTIDAD, PRECIO_UNITARIO, SUBTOTAL |

Las tablas las crea Hibernate (`ddl-auto=update`) y `CargaDatosIniciales` inserta las categorías,
los 8 productos y los usuarios de prueba si la base está vacía.

## Estructura
```
src/main/java/cl/duoc/huertohogar
├── model/        entidades JPA (Usuario, Producto, Categoria, Boleta, DetalleBoleta, Rol)
├── repository/   interfaces Spring Data JPA
├── service/      lógica de negocio (stock, totales, validaciones de RUN/correo, reglas de borrado)
├── controller/   controladores REST /api/v1 y /api/v2
├── dto/          objetos de entrada/salida (la contraseña nunca sale en las respuestas)
├── security/     JwtService, JwtFiltro, SecurityConfig (roles), UserDetailsService
├── config/       Swagger y carga de datos iniciales
└── exception/    manejo centralizado de errores en JSON
```

## Ejecutar
### Opción rápida (H2 en memoria, sin instalar nada)
```bash
mvn spring-boot:run
```
### Con Oracle Cloud
1. En Oracle Cloud abre la Autonomous Database → **Database connection** → **Download wallet**
   y descomprímelo (por ejemplo en `C:/oracle/Wallet_huertohogar`). **No subas el wallet a GitHub.**
2. Define las variables de entorno (o edita `application-oracle.properties`):
   ```
   SPRING_PROFILES_ACTIVE=oracle
   DB_TNS_NAME=huertohogar_high
   DB_WALLET_PATH=C:/oracle/Wallet_huertohogar
   DB_USUARIO=ADMIN
   DB_PASSWORD=<contraseña de la BD>
   ```
3. `mvn spring-boot:run` (o ejecutar `HuertoHogarApplication` desde IntelliJ con esas variables).

- API: `http://localhost:8080/api/v1/...`
- Swagger UI: `http://localhost:8080/swagger-ui.html` (botón **Authorize** → pegar el accessToken)

## Pruebas
```bash
mvn test
```
- `JwtServiceTest`: generación, firma, expiración y tipo de token.
- `BoletaServiceTest`: total calculado en el servidor, descuento y devolución de stock, productos sin precio.
- `SeguridadApiTest` (MockMvc): login, 401/403 por rol, refresh, CRUD de productos, registro.
- `ValidadorUsuarioTest`: RUN con dígito verificador, dominios de correo y largo de contraseña.

## Seguridad
| Recurso | Público | Cliente | Vendedor | Administrador |
|---|---|---|---|---|
| `GET /productos`, `GET /categorias` | ✔ | ✔ | ✔ | ✔ |
| `POST/PUT/DELETE /productos`, `/categorias` | | | | ✔ |
| `/usuarios/**` | | | | ✔ |
| `POST /boletas`, `/boletas/mis-boletas` | | ✔ | ✔ | ✔ |
| `GET /boletas`, `GET /boletas/{id}` | | | ✔ | ✔ |
| `PUT /boletas/{id}/estado`, `DELETE /boletas/{id}` | | | | ✔ |

- Contraseñas con **BCrypt**. API sin sesión de servidor (`STATELESS`).
- **Access token** (30 min) con el rol; **refresh token** (7 días) que solo sirve en `/auth/refresh`.
- `JwtFiltro` valida firma y expiración en cada petición y vuelve a cargar el usuario desde la BD,
  así un cambio de rol o un usuario eliminado se aplica de inmediato.
- El secreto JWT se puede reemplazar con la variable `JWT_SECRETO` (Base64, 512 bits) en producción.
- CORS permite solo el origen del frontend (`CORS_ORIGENES`, por defecto `http://localhost:5173`).

## Usuarios de prueba
| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@duoc.cl | admin123 |
| Vendedor | vendedor@duoc.cl | vend1234 |
| Cliente | cliente@gmail.com | cliente1 |
