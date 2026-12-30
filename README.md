# Foro Hub

API REST de un foro: los usuarios se registran, inician sesión y crean, consultan, editan y borran tópicos. Proyecto del challenge de Alura Latam.

**Tecnologías:** Java 17, Spring Boot 3, Spring Security con JWT, Spring Data JPA, Flyway, MySQL, JUnit 5.

## Cómo ejecutarlo

1. Crea en MySQL una base de datos vacía llamada `forohub`. Flyway crea las tablas al arrancar.
2. En PowerShell, desde la carpeta del proyecto:

```powershell
$env:DB_PASSWORD = "tu_contraseña_de_mysql"
$env:JWT_SECRET = "un_texto_largo_y_secreto"
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080`.

| Variable | Para qué sirve | Valor por defecto |
|---|---|---|
| `DB_PASSWORD` | Contraseña de MySQL | Ninguno, es obligatoria |
| `JWT_SECRET` | Firma los tokens. Usa un texto largo y al azar | Ninguno, es obligatoria |
| `DB_USERNAME` | Usuario de MySQL | `root` |
| `DB_URL` | Dirección de la base de datos | `jdbc:mysql://localhost:3306/forohub` |

## Endpoints

| Método | Ruta | Qué hace | ¿Necesita token? |
|---|---|---|---|
| POST | `/api/auth/registro` | Crea un usuario | No |
| POST | `/api/auth/login` | Devuelve un token válido por 2 horas | No |
| GET | `/api/topics` | Lista los tópicos | Sí |
| GET | `/api/topics/{id}` | Muestra un tópico | Sí |
| POST | `/api/topics` | Crea un tópico | Sí |
| PUT | `/api/topics/{id}` | Edita un tópico | Sí |
| DELETE | `/api/topics/{id}` | Borra un tópico | Sí |

Registro e inicio de sesión reciben el mismo formato:

```json
{ "login": "ana", "clave": "una-clave-larga" }
```

Para crear o editar un tópico:

```json
{ "title": "Duda con Spring", "content": "¿Cómo uso JPA?" }
```

En las rutas protegidas se envía la cabecera `Authorization: Bearer <token>`.

| Código | Cuándo aparece |
|---|---|
| 400 | Faltan datos o no son válidos |
| 401 | Falta el token, no es válido, o la clave es incorrecta |
| 404 | El tópico no existe |
| 409 | El tópico o el usuario ya existe |

## Pruebas

No necesitan MySQL, porque usan una base de datos en memoria:

```powershell
.\mvnw.cmd test
```
