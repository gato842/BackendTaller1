# Contratos de API para el frontend

Las rutas de esta guía usan la URL base configurada para el backend (por defecto `http://localhost:5430`). Salvo las rutas públicas de autenticación, lectura de imágenes y consulta/visualización digital, requieren `Authorization: Bearer <token>`. Las escrituras administrativas requieren el rol `ROLE_ADMIN`.

Los parámetros `estado` usan `1` para activo y `0` para baja lógica. La omisión de `estado` devuelve todos los estados disponibles. Ninguna de las rutas `DELETE` descritas elimina filas físicamente; solo marca el registro como inactivo.

## Textos y ejemplares

| Método y ruta | Uso |
|---|---|
| `GET /textos?estado=1` | Lista textos; sin `estado`, incluye activos e inactivos. |
| `GET /textos/buscar?titulo=...&estado=1` | Busca por título y, opcionalmente, estado. |
| `GET /textos/{codt}` | Consulta un texto. |
| `POST /textos` | Crea un texto; si se omite `estado`, se crea activo. |
| `PUT /textos/{codt}` | Actualiza los datos editables del texto. |
| `DELETE /textos/{codt}` | Da de baja lógicamente el texto. No permite hacerlo si tiene ejemplares prestados. |
| `PATCH /textos/{codt}/estado` | Cambia el estado con JSON `{"estado": 0}` o `{"estado": 1}`. |
| `GET /ejemplares/get?estado=1` | Lista ejemplares por estado. |
| `GET /ejemplares/texto/{codt}?estado=1` | Lista los ejemplares de un texto. |
| `GET /ejemplares/disponibles` | Lista ejemplares activos disponibles. |
| `GET /ejemplares/{codinv}` | Consulta un ejemplar. |
| `POST /ejemplares/post` | Crea un ejemplar; por defecto activo y disponible. |
| `PUT /ejemplares/{codinv}` | Actualiza los datos editables; la disponibilidad cambia mediante préstamos/devoluciones. |
| `DELETE /ejemplares/{codinv}` | Da de baja lógicamente un ejemplar disponible. |
| `PATCH /ejemplares/{codinv}/estado` | Da de baja o rehabilita con `{"estado": 0}` o `{"estado": 1}`. |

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
| `POST /menu` | Crea un menú con `{"codm":1,"nombre":"..."}`. |
| `PUT /menu/{codm}` | Actualiza el nombre del menú. |
| `DELETE /menu/{codm}` | Da de baja lógicamente un menú. |
| `PATCH /menu/{codm}/estado` | Da de baja o rehabilita un menú. |
| `GET /menu/{codm}/procesos` | Consulta procesos asignados al menú. |
| `PUT /menu/{codm}/procesos` | Reemplaza procesos asignados; cuerpo: `[1, 2]`. `[]` elimina las asignaciones. |
| `GET /proceso/` | Lista procesos disponibles. |
| `GET /proceso/{codp}` | Consulta un proceso. |

## Documentos digitales

Los documentos se almacenan como PDF, con nombre generado por el backend. La subida requiere `multipart/form-data` con el campo `archivo` y el parámetro `codtipo`; el tipo debe estar activo y marcado como digital (`sw=1`).

| Método y ruta | Uso |
|---|---|
| `POST /digitales/textos/{codt}?codtipo={codtipo}` | Sube un PDF y lo vincula al texto/tipo. |
| `GET /digitales/buscar?titulo=...&autor=...&area=...&editorial=...&tipo=...` | Busca textos digitales; todos los filtros son opcionales. |
| `GET /digitales/{codtx}` | Sirve el PDF asociado para visualización. |

## Errores y conectividad

Los errores de validación devuelven `400`, la falta de autenticación `401`, permisos insuficientes `403`, recursos inexistentes `404` y conflictos de estado (por ejemplo, intentar dar de baja un ejemplar prestado) `409`. Para probar desde otro equipo, el backend escucha en la red local; configura `CORS_ALLOWED_ORIGIN_PATTERNS` con el origen exacto del frontend según las instrucciones de [HELP.md](./HELP.md).
