# Proyecto final · Semana 3 · GitHub Copilot

**Alumno:** `Oscar Alejandro Altamirano Mariles` · **Usuario de GitHub:** `OscarMariles`

## 1. Qué construí

| | Feature | Especificación |
|---|---|---|
| [] | `GET /tasks/search?q=` — buscar tareas por título | [`specs/search.md`](../specs/search.md) |
| [] | `PATCH /tasks/{id}/assignee` — cambiar el responsable | [`specs/assignee.md`](../specs/assignee.md) |
| [x] | `GET /reports/progress` — avance por proyecto | [`specs/progress.md`](../specs/progress.md) |

## 2. El pull request

- **URL del PR (mergeado):** `https://github.com/OscarMariles/taskflow-copilot-oscarmariles/pull/5`
- **Commit del merge en `main`:** `a4800ef (HEAD -> main, origin/main, origin/HEAD) Merge pull request #5 from OscarMariles/feature/progress`

- **Comentarios de Copilot code review:** `0`

## 3. Cómo lo hice

| Paso | Qué hice | Evidencia |
|---|---|---|
| Rama y spec | `git switch -c feature/progress` y copié la spec a `specs/` | `git log --oneline main..feature/progress` (antes del merge) |
| Implementación | `copilot -p "/crear-endpoint-taskflow …"` con `gpt-6-luna` | `semana3/sesion-implementacion.md` (tiene la línea `Skill "crear-endpoint-taskflow" loaded successfully`) |
| Revisión | agente `revisor` sobre `semana3/proyecto-final.diff` | `semana3/revision.md` (termina con `Veredicto:`) |
| Tests | `mvn test` en verde | `run: 79, Failures: 0, Errors: 0, Skipped: 0` |
| Comprobación REST | `verificar.ps1` con `casos-progress.ps1` | sección 5 de este documento |
| Code review | Copilot en el PR | la pestaña *Files changed* del PR |

## 4. Qué hizo el agente y qué corregí yo

| # | Qué hizo mal el agente (archivo) | Quién lo detectó | Cómo quedó corregido |
|---|---|---|---|
| 1 | `Al momento de hacer un git status imprimio varios archivos con M segui las indicacione, incluso lance el prompt nuevamente y no soluciono nada, tuve que hacerlo a mano y resetear todo` | `yo` | `cambio a mano y despues el commit` |

**Lo que el agente hizo bien a la primera** (una o dos líneas): `No toque codigo y No toque archivos.mk`

## 5. Comprobaciones REST

```text
Repositorio: /home/gordolap/taskflow-copilot-oscarmariles
URL de la app: http://127.0.0.1:8080
Empaquetando con Maven (mvn -q package -DskipTests), tarda unos segundos...
App arrancando (PID 194070). Esperando a que /info responda...
App lista en 4 s.
[OK]    GET /tasks/overdue devuelve solo la tarea 7
[OK]    GET /tasks/unassigned devuelve las tareas 4 y 6
[OK]    GET /projects/1/summary
[OK]    GET /projects/2/summary
[OK]    GET /projects/3/summary
[OK]    GET /projects/99/summary responde 404
[OK]    GET /projects/1/summary sin token responde 401
[OK]    GET /reports/progress devuelve los 3 proyectos con la semilla
[OK]    El proyecto 1 se llama «Plataforma TaskFlow»
[OK]    Tras pasar la tarea 1 a DONE, el proyecto 1 queda en 2/5 = 40
[OK]    GET /reports/progress sin token responde 401
App detenida (PID 194070).
[OK]    App apagada: el puerto 8080 ya no responde
RESULTADO: 12/12 OK

```

## 6. Créditos de la semana

| Qué | AI credits |
|---|---|
| Usados en diciembre según github.com (incluye semanas anteriores si usaste Copilot antes) | `232.11` |
| Implementación con la skill (`AI Credits` del PF-2) | `1.26` |
| Revisión del `revisor` (`AI Credits` del PF-3) | `4.88` |
| Correcciones del PF-4 y del PF-6, si hubo (`AI Credits`) | `225.97` |
