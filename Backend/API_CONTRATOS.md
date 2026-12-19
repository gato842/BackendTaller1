# Contratos de API para el frontend

Las rutas de esta guía usan la URL base configurada para el backend (por defecto `http://localhost:5430`). Las búsquedas de catálogo y sus listas de filtros, autenticación y lectura de imágenes son públicas. Ver un PDF digital y las demás operaciones requieren `Authorization: Bearer <token>`. Las escrituras administrativas requieren el rol `ROLE_ADMIN`.

Los parámetros `estado` usan `1` para activo y `0` para baja lógica. La omisión de `estado` devuelve todos los estados disponibles. Ninguna de las rutas `DELETE` descritas elimina filas físicamente; solo marca el registro como inactivo.

## Textos y ejemplares

| Método y ruta | Uso |
|---|---|
| `GET /textos?estado=1` | Lista textos; sin `estado`, incluye activos e inactivos. Requiere autenticación. |
| `GET /textos/buscar?titulo=...&estado=1` | Busca por título y, opcionalmente, estado. Público para invitados. |
| `GET /textos/{codt}` | Consulta un texto. Requiere autenticación. |
| `POST /textos` | Crea un texto; si se omite `estado`, se crea activo. |
| `PUT /textos/{codt}` | Actualiza los datos editables del texto. |
| `DELETE /textos/{codt}` | Da de baja lógicamente el texto. No permite hacerlo si tiene ejemplares prestados. |
| `PATCH /textos/{codt}/estado` | Cambia el estado con JSON `{"estado": 0}` o `{"estado": 1}`. |
| `GET /textos/{codt}/tipos` | Lista tipos asociados, con código, nombre, `sw` y disponibilidad de documento digital. Requiere autenticación. |
| `POST /textos/{codt}/tipos` | Asocia un tipo activo; cuerpo: `{"codtipo": 2}`. Requiere texto activo; asociación duplicada devuelve `409`. |
| `PUT /textos/{codt}/tipos` | Reemplaza la lista de tipos activos; cuerpo: `[1, 2]`. `[]` elimina asociaciones sin documento. No permite quitar una asociación que tenga PDF adjunto (`409`). |
| `GET /ejemplares/get?estado=1` | Lista ejemplares por estado. |
| `GET /ejemplares/texto/{codt}?estado=1` | Lista los ejemplares de un texto. |
| `GET /ejemplares/disponibles` | Lista ejemplares activos disponibles. |
| `GET /ejemplares/{codinv}` | Consulta un ejemplar. |
| `POST /ejemplares/post` | Crea un ejemplar; por defecto activo y disponible. |
| `PUT /ejemplares/{codinv}` | Actualiza los datos editables; la disponibilidad cambia mediante préstamos/devoluciones. |
| `DELETE /ejemplares/{codinv}` | Da de baja lógicamente un ejemplar disponible. |
| `PATCH /ejemplares/{codinv}/estado` | Da de baja o rehabilita con `{"estado": 0}` o `{"estado": 1}`. |

Las respuestas de textos (`GET`, `POST`, `PUT` y `PATCH`) incluyen `tipoTexes`, una lista con `codtipo`, `nombre`, `sw` y `documentoDisponible`, para presentar en la tabla los tipos asociados. En el formulario, guarda el texto y luego usa `POST /textos/{codt}/tipos` para agregar tipos o `PUT /textos/{codt}/tipos` para reemplazar la selección.

Para los filtros de búsqueda pública también están disponibles `GET /api/areas`, `GET /autores/autores`, `GET /editorial/editoriales` y `GET /tipos/tipos`.

## Préstamos y devoluciones

`POST /mprestamos` recibe, por ejemplo:

```json
{
  "ci": 12345,
  "codigosInventario": [10, 11],
  "fecha": "2026-11-25T00:00:00.000Z",
  "fini": "2026-11-25T00:00:00.000Z",
  "ffin": "2026-12-02T00:00:00.000Z",
  "tipopres": 1
}
```

El backend toma el `login` responsable del token; no acepta un `login` del cuerpo como identidad del operador. `GET /mprestamos/get` y `GET /mprestamos/{codp}` solo muestran préstamos de ese login.

Las respuestas de préstamos y devoluciones usan DTOs finitos: incluyen los códigos, estados, fechas, prestatario y ejemplares asociados, pero no serializan entidades de seguridad, contraseñas ni relaciones JPA inversas.

| Método y ruta | Uso |
|---|---|
| `POST /mdevol` | Registra una devolución parcial o total usando `codp` y `codigosInventario`; el préstamo debe pertenecer al operador autenticado. |
| `GET /mdevol/get?estado=1` | Lista devoluciones del operador autenticado, opcionalmente por estado. |
| `GET /mdevol/{codd}` | Consulta una devolución del operador autenticado. |
| `PATCH /mdevol/{codd}/anular` | Anula lógicamente la devolución y vuelve a marcar sus ejemplares como pendientes de devolución. |
| `PATCH /mprestamos/{codp}/anular` | Anula lógicamente un préstamo propio y libera solo los ejemplares aún pendientes. |

Ejemplo de cuerpo para `POST /mdevol`:

```json
{
  "codp": 25,
  "codigosInventario": [10],
  "fecha": "2026-11-25T00:00:00.000Z"
}
```

## Roles, menús y procesos

En bases de datos existentes, ejecuta una vez [`src/main/resources/db/manual/V1__menu_codm_identity.sql`](./src/main/resources/db/manual/V1__menu_codm_identity.sql) para conservar los códigos actuales y habilitar la generación automática. No es necesario cambiar `ddl-auto` a `create`.

| Método y ruta | Uso |
|---|---|
| `GET /roles?estado=1` | Lista roles. |
| `POST /roles` | Crea un rol con `{"nombre":"..."}`. |
| `PUT /roles/{codr}` | Actualiza `nombre`. |
| `DELETE /roles/{codr}` | Da de baja lógicamente un rol. |
| `PATCH /roles/{codr}/estado` | Da de baja o rehabilita un rol. |
| `GET /roles/{codr}/menus` | Consulta menús y procesos asignados al rol. |
| `PUT /roles/{codr}/menus` | Reemplaza la asignación de menús; cuerpo: `[1, 2]`. `[]` elimina las asignaciones. |
| `GET /roles/usuario/{username}` | Consulta roles activos de un usuario. |
| `PUT /roles/usuario/{username}` | Reemplaza sus roles; cuerpo: `[1, 2]`. |
| `GET /menu?estado=1` | Lista menús y procesos activos. |
| `POST /menu` | Crea un menú con `{"nombre":"..."}`; el backend genera `codm`. |
| `PUT /menu/{codm}` | Actualiza el nombre del menú. |
| `DELETE /menu/{codm}` | Da de baja lógicamente un menú. |
| `PATCH /menu/{codm}/estado` | Da de baja o rehabilita un menú. |
| `GET /menu/{codm}/procesos` | Consulta procesos asignados al menú. |
| `PUT /menu/{codm}/procesos` | Reemplaza procesos asignados; cuerpo: `[1, 2]`. `[]` elimina las asignaciones. |
| `GET /proceso/` | Lista procesos disponibles. |
| `GET /proceso/{codp}` | Consulta un proceso. |

## Documentos digitales

Los documentos se almacenan como PDF, con nombre generado por el backend. La subida requiere `multipart/form-data` con el campo `archivo` y el parámetro `codtipo`; el tipo debe estar activo y marcado como digital (`sw=1`).

Los invitados pueden buscar textos digitales y consultar las listas de áreas, autores, editoriales y tipos para completar los filtros. La respuesta de búsqueda incluye `contenidoUrl`; abrir esa URL requiere iniciar sesión.

| Método y ruta | Uso |
|---|---|
| `POST /digitales/textos/{codt}?codtipo={codtipo}` | Sube un PDF y lo vincula al texto/tipo. |
| `GET /digitales/buscar?titulo=...&autor=...&area=...&editorial=...&tipo=...` | Busca textos digitales; todos los filtros son opcionales. Público para invitados. |
| `GET /digitales/{codtx}` | Sirve el PDF asociado para visualización. Requiere autenticación. |

## Errores y conectividad

Los errores de validación devuelven `400`, la falta de autenticación `401`, permisos insuficientes `403`, recursos inexistentes `404` y conflictos de estado (por ejemplo, intentar dar de baja un ejemplar prestado) `409`.

### Acceso desde Ionic en la misma red Wi-Fi

El backend escucha en `0.0.0.0:5430` por defecto. Conecta el teléfono y el equipo del backend a la misma Wi-Fi; en Windows, ejecuta `ipconfig` y usa la IPv4 del adaptador Wi-Fi como host de API en Ionic, por ejemplo `http://10.110.16.29:5430`. No uses `localhost` desde el teléfono. La base PostgreSQL no necesita exponerse a la red.

Si pruebas Ionic en el navegador de otro dispositivo con `ionic serve --external`, permite su origen exacto en CORS. Ajusta la IP y ejecuta en PowerShell antes de iniciar el backend:

```powershell
$env:CORS_ALLOWED_ORIGIN_PATTERNS = "http://localhost:[*],http://127.0.0.1:[*],https://localhost,https://localhost:[*],capacitor://localhost,http://10.110.16.29:[*]"
.\mvnw.cmd spring-boot:run
```

Los orígenes nativos `https://localhost` y `capacitor://localhost` ya están permitidos por defecto. Si Windows Firewall bloquea el acceso, crea una regla de entrada para TCP `5430` limitada a redes privadas; no abras el puerto PostgreSQL `5433`. Para una app Android de desarrollo que use HTTP, la configuración nativa de Ionic debe permitir tráfico no cifrado; en producción usa HTTPS.
