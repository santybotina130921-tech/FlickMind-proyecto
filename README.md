# FlickMind — Backend completo (Spring Boot + MySQL)

API REST de FlickMind con **12 controladores**, base de datos **MySQL (Workbench)**, login en 2 pasos (OTP + JWT),
contraseñas con **bcrypt** y estructura Controller → Service → Repository como en clase.

## 1. Base de datos (MySQL Workbench)
1. Abre MySQL Workbench y conéctate (por ejemplo `localhost:3307`).
2. File → Open SQL Script → `database/01_schema.sql` → ejecuta todo (rayo). Crea la base `flickmind` con **16 tablas**.
3. Ejecuta `database/02_datos_ejemplo.sql` (12 títulos, 5 locaciones y 6 insignias).
4. Para ver el diagrama: Database → Reverse Engineer… (EER). El diagrama en texto está en `docs/ER.md`.

## 2. Configuración
1. Copia `.env.example` como `.env` (en la raíz del proyecto) y completa los datos. **No subas el `.env` a Git** (ya está en `.gitignore`).
2. `JWT_SECRET` es obligatorio y debe tener 32 caracteres o más.
3. `ADMIN_EMAIL` y `ADMIN_PASSWORD`: al arrancar se crea el administrador (la clave se guarda con bcrypt).
4. Correo (OTP): si dejas `MAIL_HOST` vacío, el código OTP aparece en la consola de Spring (`[DESARROLLO] OTP para ...`).
   Para producción pon `OTP_LOG_EN_CONSOLA=false` y configura el SMTP.

## 3. Ejecutar
Eclipse: Import → Existing Maven Projects → Run As → Maven install → ejecutar `FlickMindApplication`.
También: `mvn spring-boot:run`. La API queda en `http://localhost:8081` y Swagger en `http://localhost:8081/swagger-ui.html`
(botón **Authorize** para pegar el JWT).

## 4. Controladores y requisitos
| Controlador | Ruta base | Requisito |
|---|---|---|
| AuthController | `/api/auth` (register, login, verify-otp) | RF1, RF2 |
| CookieController | `/api/cookies` | RF3 |
| PeliculaController | `/api/peliculas` (+ `/imdb/buscar`, `/{id}/reproduccion`) | RF4, RF5, RF6 |
| PerfilController | `/api/perfil` (modo Kids/Adulto, PIN, insignias) | RF5, RF12 |
| ResenaController | `/api/resenas` (+ audio) | RF7 |
| MoodMatchController | `/api/ia/moodmatch` | RF8 |
| SalaController + WebSocket | `/api/salas`, `ws://localhost:8081/ws/salas` | RF9 |
| MaratonController | `/api/maratones` (PUT, PATCH, items) | RF10 |
| LocacionController | `/api/locaciones` (+ reseñas, foto, audio) | RF11 |
| HistorialController | `/api/historial` | RF12 |
| EstadisticaController | `/api/estadisticas` | RF13 |
| UsuarioController | `/api/usuarios` (solo admin) | administración |

## 5. Seguridad (según los PDFs de encriptación y hashing)
- Contraseñas, PIN y OTP se guardan con **bcrypt costo 12** (`$2a$12$...`, 60 caracteres). Antes de bcrypt se aplica **pre-hash SHA-256 (Base64)** para evitar el límite de 72 bytes (`PasswordService`).
- Login: las credenciales incorrectas devuelven siempre `Credenciales invalidas` (no revela si el correo existe).
- **Login en 2 pasos:** `POST /api/auth/login` devuelve `challengeToken` (sin JWT) → `POST /api/auth/verify-otp` entrega el JWT (HS256, 2 horas). El OTP vence en 5 minutos, se usa una vez y permite 5 intentos.
- **Sin estado:** cada petición a `/api/**` envía `Authorization: Bearer <JWT>` (`AuthInterceptor`). El perfil activo (ADULTO o KIDS) viaja dentro del JWT.
- **Kids:** el catálogo, MoodMatch, fichas, maratones y salas filtran por clasificación (G y PG; PG-13 si el adulto lo permite). Volver a ADULTO exige el PIN.
- Secretos solo en `.env` (nada de claves en el código).

## 6. Pruebas con Postman / Insomnia
Importa `FlickMind_API.postman_collection.json` (68 peticiones con pruebas automáticas) y ejecútala en orden con *Run collection*:
1. Registra el usuario → login → copia el OTP de la consola de Spring en la variable `otp` → verifica el OTP (guarda el `token`).
2. Para las peticiones de administrador: login admin, copia el OTP en `adminOtp` y verifica.

## 7. Qué debes saber
- **IMDb:** `ImdbService` usa **OMDb** si pones `OMDB_KEY` (clave gratis en omdbapi.com/apikey.aspx, 1.000 consultas al día, uso no comercial) y, si no, RapidAPI con `RAPIDAPI_HOST`. Caché de 24 h. Endpoints: `/api/peliculas/imdb/buscar?q=` y `/api/peliculas/imdb/detalle?id=tt...`. La ruta y el parámetro de búsqueda (`RAPIDAPI_RUTA_BUSQUEDA`, `RAPIDAPI_PARAMETRO`) dependen de la API de RapidAPI que elijan: ajústalos en el `.env`.
- **MoodMatch** es un motor de reglas (palabras clave → géneros → afinidad). Se puede cambiar por un modelo de IA sin tocar el controlador.
- **Audio-reseñas:** el servidor guarda el audio (máx. 60 s, 5 MB) y la transcripción que envía el cliente; la transcripción automática la hace el navegador, el servidor no transcribe.
- **Video:** `video_url` de los datos de ejemplo es de relleno (`{calidad}` se reemplaza por 480p, 720p o 1080p).
- El proyecto reemplaza las clases JDBC antiguas (`DatabaseConfig`, `PeliculaJdbc*`, `Main*`); ahora todo va por JPA.
