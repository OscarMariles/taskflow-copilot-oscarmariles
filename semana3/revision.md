# Copilot CLI Session

> [!NOTE]
> - **Session ID:** `8a497e3b-a540-4439-b4a0-7fbccda546ed`  
> - **Started:** 8/12/2026, 12:04:55 p.m.  
> - **Duration:** 33s  
> - **Exported:** 8/12/2026, 12:05:29 p.m.  

---

<sub>2s</sub>

### Warning

MCP servers: 1 still pending (taskflow). Open /mcp for details.

---

<sub>2s</sub>

### User

Revisa semana3/proyecto-final.diff contra la especificación specs/\<feature>.md.

---

<sub>5s</sub>

### `glob`

**semana3/proyecto-final.diff**

`"semana3/proyecto-final.diff"`

```
/home/gordolap/taskflow-copilot-oscarmariles/semana3/proyecto-final.diff

[cost: 0% used · $0.30 left]
```


---

<sub>5s</sub>

### `glob`

**specs/\*.md**

`"specs/*.md"`

<details>
<summary>5 matches</summary>

```
/home/gordolap/taskflow-copilot-oscarmariles/specs/unassigned.md
/home/gordolap/taskflow-copilot-oscarmariles/specs/progress.md
/home/gordolap/taskflow-copilot-oscarmariles/specs/overdue.md
/home/gordolap/taskflow-copilot-oscarmariles/specs/summary.md

[cost: 0% used · $0.30 left]
```

</details>


---

<sub>7s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/semana3/proyecto-final.diff.**

`/home/gordolap/taskflow-copilot-oscarmariles/semana3/proyecto-final.diff`

<details>
<summary>249 lines</summary>

```diff
diff --git c/src/main/java/com/taskflow/controller/ReportController.java w/src/main/java/com/taskflow/controller/ReportController.java
new file mode 100644
index 0000000..d22e2cc
--- /dev/null
+++ w/src/main/java/com/taskflow/controller/ReportController.java
@@ -0,0 +1,28 @@
+package com.taskflow.controller;
+
+import com.taskflow.dto.ProjectProgressResponse;
+import com.taskflow.service.ProjectService;
+import io.swagger.v3.oas.annotations.Operation;
+import io.swagger.v3.oas.annotations.tags.Tag;
+import org.springframework.web.bind.annotation.GetMapping;
+import org.springframework.web.bind.annotation.RestController;
+
+import java.util.List;
+
+@RestController
+@Tag(name = "Reports", description = "Reportes de avance de los proyectos.")
+public class ReportController {
+
+    private final ProjectService projectService;
+
+    public ReportController(ProjectService projectService) {
+        this.projectService = projectService;
+    }
+
+    @Operation(summary = "Consulta el avance de los proyectos",
+            description = "Devuelve las tareas totales y completadas, y su porcentaje, para cada proyecto.")
+    @GetMapping("/reports/progress")
+    public List<ProjectProgressResponse> getProgress() {
+        return projectService.progresoPorProyecto();
+    }
+}
diff --git c/src/main/java/com/taskflow/dto/ProjectProgressResponse.java w/src/main/java/com/taskflow/dto/ProjectProgressResponse.java
new file mode 100644
index 0000000..4c41d92
--- /dev/null
+++ w/src/main/java/com/taskflow/dto/ProjectProgressResponse.java
@@ -0,0 +1,15 @@
+package com.taskflow.dto;
+
+/**
+ * ProjectProgressResponse — contrato de salida de GET /reports/progress.
+ *
+ * Representa el avance de un proyecto según sus tareas completadas.
+ */
+public record ProjectProgressResponse(
+        Long projectId,
+        String projectName,
+        long totalTasks,
+        long doneTasks,
+        double percentDone
+) {
+}
diff --git c/src/main/java/com/taskflow/mapper/ProjectMapper.java w/src/main/java/com/taskflow/mapper/ProjectMapper.java
index e345517..d862e36 100644
--- c/src/main/java/com/taskflow/mapper/ProjectMapper.java
+++ w/src/main/java/com/taskflow/mapper/ProjectMapper.java
@@ -1,5 +1,6 @@
 package com.taskflow.mapper;
 
+import com.taskflow.dto.ProjectProgressResponse;
 import com.taskflow.dto.ProjectResponse;
 import com.taskflow.dto.ProjectSummaryResponse;
 import com.taskflow.model.Project;
@@ -31,4 +32,10 @@ public final class ProjectMapper {
                                                   long overdue) {
         return new ProjectSummaryResponse(p.getId(), p.getName(), totalTasks, byStatus, overdue);
     }
+
+    /** Proyecto + conteos ya calculados por el service -> DTO de salida de GET /reports/progress. */
+    public static ProjectProgressResponse aProgreso(Project proyecto, long totalTasks, long doneTasks,
+                                                    double percentDone) {
+        return new ProjectProgressResponse(proyecto.getId(), proyecto.getName(), totalTasks, doneTasks, percentDone);
+    }
 }
diff --git c/src/main/java/com/taskflow/service/ProjectService.java w/src/main/java/com/taskflow/service/ProjectService.java
index 40b6462..465ad41 100644
--- c/src/main/java/com/taskflow/service/ProjectService.java
+++ w/src/main/java/com/taskflow/service/ProjectService.java
@@ -1,5 +1,6 @@
 package com.taskflow.service;
 
+import com.taskflow.dto.ProjectProgressResponse;
 import com.taskflow.dto.ProjectRequest;
 import com.taskflow.dto.ProjectSummaryResponse;
 import com.taskflow.exception.ProjectNotFoundException;
@@ -15,6 +16,7 @@ import org.springframework.security.core.userdetails.UsernameNotFoundException;
 import org.springframework.stereotype.Service;
 
 import java.time.LocalDate;
+import java.util.Comparator;
 import java.util.EnumMap;
 import java.util.List;
 import java.util.Map;
@@ -119,4 +121,22 @@ public class ProjectService {
         long vencidas = tareas.stream().filter(Task::estaVencida).count();
         return ProjectMapper.aResumen(proyecto, tareas.size(), porEstado, vencidas);
     }
+
+    /** Avance de todos los proyectos, ordenados por id ascendente. */
+    public List<ProjectProgressResponse> progresoPorProyecto() {
+        return projectRepository.findAll().stream()
+                .sorted(Comparator.comparing(Project::getId))
+                .map(proyecto -> {
+                    List<Task> tareas = taskRepository.findByProjectId(proyecto.getId());
+                    long totalTasks = tareas.size();
+                    long doneTasks = tareas.stream()
+                            .filter(tarea -> tarea.getStatus() == TaskStatus.DONE)
+                            .count();
+                    double percentDone = totalTasks == 0
+                            ? 0.0
+                            : Math.round(doneTasks * 1000.0 / totalTasks) / 10.0;
+                    return ProjectMapper.aProgreso(proyecto, totalTasks, doneTasks, percentDone);
+                })
+                .toList();
+    }
 }
diff --git c/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java w/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java
new file mode 100644
index 0000000..43883c2
--- /dev/null
+++ w/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java
@@ -0,0 +1,53 @@
+package com.taskflow.slice;
+
+import com.taskflow.controller.ReportController;
+import com.taskflow.dto.ProjectProgressResponse;
+import com.taskflow.security.JwtAuthenticationFilter;
+import com.taskflow.service.ProjectService;
+import org.junit.jupiter.api.Test;
+import org.springframework.beans.factory.annotation.Autowired;
+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
+import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
+import org.springframework.test.context.bean.override.mockito.MockitoBean;
+import org.springframework.test.web.servlet.MockMvc;
+
+import java.util.List;
+
+import static org.mockito.Mockito.when;
+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
+
+@WebMvcTest(ReportController.class)
+@AutoConfigureMockMvc(addFilters = false)
+class ProgresoProyectosControllerTest {
+
+    @Autowired
+    private MockMvc mockMvc;
+
+    @MockitoBean
+    private ProjectService projectService;
+
+    @MockitoBean
+    private JwtAuthenticationFilter jwtAuthenticationFilter;
+
+    @Test
+    void getProgreso_devuelve200ConCadaCampo() throws Exception {
+        when(projectService.progresoPorProyecto()).thenReturn(List.of(
+                new ProjectProgressResponse(1L, "Plataforma TaskFlow", 5, 1, 20.0),
+                new ProjectProgressResponse(2L, "App Móvil", 3, 1, 33.3)));
+
+        mockMvc.perform(get("/reports/progress"))
+                .andExpect(status().isOk())
+                .andExpect(jsonPath("$[0].projectId").value(1))
+                .andExpect(jsonPath("$[0].projectName").value("Plataforma TaskFlow"))
+                .andExpect(jsonPath("$[0].totalTasks").value(5))
+                .andExpect(jsonPath("$[0].doneTasks").value(1))
+                .andExpect(jsonPath("$[0].percentDone").value(20.0))
+                .andExpect(jsonPath("$[1].projectId").value(2))
+                .andExpect(jsonPath("$[1].projectName").value("App Móvil"))
+                .andExpect(jsonPath("$[1].totalTasks").value(3))
+                .andExpect(jsonPath("$[1].doneTasks").value(1))
+                .andExpect(jsonPath("$[1].percentDone").value(33.3));
+    }
+}
diff --git c/src/test/java/com/taskflow/unit/ProgresoProyectosServiceTest.java w/src/test/java/com/taskflow/unit/ProgresoProyectosServiceTest.java
new file mode 100644
index 0000000..1368150
--- /dev/null
+++ w/src/test/java/com/taskflow/unit/ProgresoProyectosServiceTest.java
@@ -0,0 +1,67 @@
+package com.taskflow.unit;
+
+import com.taskflow.dto.ProjectProgressResponse;
+import com.taskflow.exception.TaskValidationException;
+import com.taskflow.model.Priority;
+import com.taskflow.model.Project;
+import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.repository.ProjectRepository;
+import com.taskflow.repository.TaskRepository;
+import com.taskflow.repository.UserRepository;
+import com.taskflow.service.ProjectService;
+import org.junit.jupiter.api.Test;
+import org.junit.jupiter.api.extension.ExtendWith;
+import org.mockito.InjectMocks;
+import org.mockito.Mock;
+import org.mockito.junit.jupiter.MockitoExtension;
+
+import java.util.List;
+
+import static org.junit.jupiter.api.Assertions.assertEquals;
+import static org.mockito.Mockito.when;
+
+@ExtendWith(MockitoExtension.class)
+class ProgresoProyectosServiceTest {
+
+    @Mock
+    private ProjectRepository projectRepository;
+
+    @Mock
+    private TaskRepository taskRepository;
+
+    @Mock
+    private UserRepository userRepository;
+
+    @InjectMocks
+    private ProjectService service;
+
+    @Test
+    void progresoPorProyecto_calculaPorcentajesYOrdenaPorId() throws TaskValidationException {
+        Project proyecto3 = new Project(3L, "Migración Legacy", "d", 1L, null);
+        Project proyecto1 = new Project(1L, "Plataforma TaskFlow", "d", 1L, null);
+        Project proyecto2 = new Project(2L, "App Móvil", "d", 1L, null);
+        when(projectRepository.findAll()).thenReturn(List.of(proyecto3, proyecto1, proyecto2));
+        when(taskRepository.findByProjectId(1L)).thenReturn(List.of(
+                tarea(1L, 1L, TaskStatus.DONE),
+                tarea(2L, 1L, TaskStatus.TODO),
+                tarea(3L, 1L, TaskStatus.IN_PROGRESS),
+                tarea(4L, 1L, TaskStatus.TODO),
+                tarea(5L, 1L, TaskStatus.TODO)));
+        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
+                tarea(6L, 2L, TaskStatus.DONE),
+                tarea(7L, 2L, TaskStatus.TODO),
+                tarea(8L, 2L, TaskStatus.IN_PROGRESS)));
+        when(taskRepository.findByProjectId(3L)).thenReturn(List.of());
+
+        assertEquals(List.of(
+                new ProjectProgressResponse(1L, "Plataforma TaskFlow", 5, 1, 20.0),
+                new ProjectProgressResponse(2L, "App Móvil", 3, 1, 33.3),
+                new ProjectProgressResponse(3L, "Migración Legacy", 0, 0, 0.0)),
+                service.progresoPorProyecto());
+    }
+
+    private Task tarea(Long id, Long projectId, TaskStatus status) throws TaskValidationException {
+        return new Task(id, "Tarea " + id, "d", status, Priority.MED, projectId, null, null);
+    }
+}


[cost: 0% used · $0.30 left]
```

</details>


---

<sub>7s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/specs/summary.md.**

`/home/gordolap/taskflow-copilot-oscarmariles/specs/summary.md`

<details>
<summary>53 lines</summary>

````
## Qué se pide

Un endpoint nuevo, `GET /projects/{id}/summary`, que resume un proyecto: **cuántas tareas tiene en
cada estado y cuántas están vencidas**. Sirve para pintar un tablero sin descargar todas las tareas del
proyecto. Pide el token de `POST /auth/login`, como todo lo que no es público.

## Respuesta 200

```json
{
  "projectId": 2,
  "projectName": "App Móvil",
  "totalTasks": 4,
  "byStatus": { "TODO": 1, "IN_PROGRESS": 2, "DONE": 1 },
  "overdue": 1
}
```

| Campo | Tipo | Qué es |
|---|---|---|
| `projectId` | número | el `id` del proyecto pedido |
| `projectName` | texto | el `name` del proyecto |
| `totalTasks` | número | cuántas tareas tiene el proyecto |
| `byStatus` | objeto | una clave por cada valor de `TaskStatus` (`TODO`, `IN_PROGRESS`, `DONE`), **siempre las tres**, aunque valgan 0 |
| `overdue` | número | cuántas tareas del proyecto cumplen `Task.estaVencida()` |

## Reglas

1. **Vencida** es exactamente lo que ya dice `Task.estaVencida()`: tiene fecha límite, la fecha ya pasó y
   el estado no es `DONE`. Se reutiliza ese método; no se reescribe la regla en el servicio.
2. Un proyecto **sin tareas** responde 200 con `totalTasks` 0, las tres claves de `byStatus` en 0 y `overdue` 0.
3. Un proyecto **que no existe** responde **404** con el `ErrorResponse` uniforme de siempre
   (`ProjectNotFoundException`, igual que `GET /projects/{id}`).
4. **Sin token** responde **401**, como todo lo que no es público.
5. Cualquier usuario autenticado puede pedir el resumen de cualquier proyecto (igual que `GET /projects/{id}/tasks`).

## Resultado esperado con la semilla del perfil `h2`

| Petición | `totalTasks` | `byStatus` | `overdue` |
|---|---|---|---|
| `GET /projects/1/summary` | 5 | `TODO` 3 · `IN_PROGRESS` 1 · `DONE` 1 | 0 (la tarea 2 tiene fecha pasada, pero está `DONE`) |
| `GET /projects/2/summary` | 4 | `TODO` 1 · `IN_PROGRESS` 2 · `DONE` 1 | 1 (la tarea 7) |
| `GET /projects/3/summary` | 0 | `TODO` 0 · `IN_PROGRESS` 0 · `DONE` 0 | 0 |
| `GET /projects/99/summary` | — | — | 404 |

Si antes de probar creaste tareas en un proyecto (por la UI o con el servidor MCP), `totalTasks` y
`TODO` de ese proyecto suben en la misma cantidad. Al reiniciar la app con el perfil `h2` vuelven a
ser los de la tabla.

## Cómo se construye (convenciones de TaskFlow)

- DTO de salida: un `record` en `com.taskflow.dto`, `ProjectSummaryResponse`.
- La lógica de conteo va en el servicio (`ProjectService`), no en el controller.
- El controller solo traduce HTTP: busca el proyecto (404 si no existe) y delega.
- Tests:
  - **unit** del servicio con Mockito: un proyecto con tareas en los tres estados y una vencida; un proyecto sin tareas.
  - **slice** `@WebMvcTest` del controller: 200 con el JSON de arriba y 404 con un proyecto inexistente.
- `mvn -q test` en verde al terminar, sin modificar tests existentes.

## Criterios de aceptación

- [ ] `GET /projects/2/summary` con el token de `ana` devuelve el JSON del ejemplo.
- [ ] `GET /projects/3/summary` devuelve ceros en los cinco números.
- [ ] `GET /projects/99/summary` devuelve 404.
- [ ] `mvn -q test` en verde: los tests de antes más los nuevos.


[cost: 0% used · $0.30 left]
````

</details>


---

<sub>7s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/specs/unassigned.md.**

`/home/gordolap/taskflow-copilot-oscarmariles/specs/unassigned.md`

<details>
<summary>39 lines</summary>

```
# Especificación — `GET /tasks/unassigned`

## Qué

Un endpoint que lista las tareas sin responsable de todos los proyectos, para repartirlas.

## Reglas

1. Una tarea está sin responsable si `assigneeId` es `null`. La regla ya existe como predicado:
   `ReportService.SIN_ASIGNAR`. Úsalo; no escribas otra vez `t.getAssigneeId() == null`.
2. Entran tareas en cualquier estado (`TODO`, `IN_PROGRESS` o `DONE`): la regla es solo el responsable.
3. Orden: por `dueDate` ascendente, con las que no tienen fecha al final. Es exactamente
   `TaskOrders.POR_FECHA`: úsalo.
4. Respuesta: `200` con una lista de `TaskResponse` (vía `TaskMapper.aResponse`). Si no hay tareas sin
   responsable, `200` con `[]`.
5. Seguridad: igual que el resto de `/tasks` (sin token → `401`). No cambies `SecurityConfig`.

## Dónde

- Método nuevo en `TaskService`: `public List<Task> sinResponsable()`. No lo confundas con
  `ReportService.sinAsignar()`, que devuelve un conteo (`long`) y no se toca.
- Endpoint nuevo en `TaskController`: `@GetMapping("/tasks/unassigned")`, junto a `GET /tasks/overdue`.
  Spring elige la ruta literal `/tasks/unassigned` antes que la plantilla `/tasks/{id}` sin importar
  en qué orden estén declarados los métodos: **no escribas comentarios sobre el orden de declaración**.

## Tests que deben existir al terminar

- Unit en `TaskServiceTest`, dentro de un `@Nested` llamado `SinResponsable`:
  - con el repositorio devolviendo, **en este orden**, una tarea sin responsable con fecha en 10 días,
    una con responsable, una sin responsable sin fecha y una sin responsable con fecha en 2 días,
    `sinResponsable()` devuelve exactamente las tres sin responsable en el orden: la de 2 días, la de
    10 días y la sin fecha. Compara los ids en orden (`assertEquals(List.of(...), ids)`).
    Este test tiene que **fallar** si alguien quita el `.sorted(...)` del servicio.
  - con el repositorio devolviendo solo tareas con responsable, devuelve una lista vacía.
- Slice en `TaskControllerTest`: `GET /tasks/unassigned` responde `200` y el JSON trae el `id` y el
  `assigneeId` (`null`) de lo que devuelve `taskService.sinResponsable()`. **No pruebes el orden en el
  slice**: ahí la lista la inventa el mock, así que el orden solo se prueba en el unit.

## Resultado esperado con la semilla

Con la app arrancada con el perfil `h2`, `GET /tasks/unassigned` devuelve dos tareas, en este orden:
la `4` («Escribir tests MockMvc», vence en 7 días) y la `6` («Publicar en la tienda», vence en 10 días).

## Restricciones

- No modifiques ningún test existente.
- No toques archivos fuera de `TaskService.java`, `TaskController.java`, `TaskServiceTest.java` y
  `TaskControllerTest.java`.
- No escribas comentarios que afirmen algo que no verificaste.
- Al terminar, `mvn -q test` tiene que pasar completo.


[cost: 0% used · $0.30 left]
```

</details>


---

<sub>7s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/specs/overdue.md.**

`/home/gordolap/taskflow-copilot-oscarmariles/specs/overdue.md`

<details>
<summary>30 lines</summary>

```
# Especificación — `GET /tasks/overdue`

## Qué

Un endpoint que lista las tareas vencidas de todos los proyectos, para ver de un vistazo qué se
atrasó sin revisar proyecto por proyecto.

## Reglas

1. Una tarea está vencida si `Task.estaVencida()` devuelve `true` (ya existe: tiene `dueDate`, la
   fecha ya pasó y el estado no es `DONE`). No reimplementes la regla: úsala.
2. Orden: por `dueDate` ascendente (la más vencida primero). Usa el comparador que ya existe,
   `TaskOrders.POR_FECHA`.
3. Respuesta: `200` con una lista de `TaskResponse` (el mismo DTO que `GET /tasks`, vía
   `TaskMapper.aResponse`). Si no hay vencidas, `200` con `[]`.
4. Seguridad: igual que el resto de `/tasks` (sin token → `401`). No cambies `SecurityConfig`.

## Dónde

- Método nuevo en `TaskService`: `public List<Task> vencidas()`.
- Endpoint nuevo en `TaskController`: `@GetMapping("/tasks/overdue")`. Spring la elige antes que `GET /tasks/{id}` sin importar el orden de declaración: no escribas comentarios sobre ese orden (hoy `GET /tasks/overdue` responde `400` con «El
  parámetro 'id' tiene un valor ilegible»).

## Tests que deben existir al terminar

- Unit en `TaskServiceTest`: devuelve solo vencidas y en orden; una tarea `DONE` con fecha pasada NO
  aparece; una sin `dueDate` NO aparece.
- Slice en `TaskControllerTest`: `GET /tasks/overdue` responde `200` y el JSON trae el id y el title de las tareas que devuelve el servicio (el orden se prueba en el unit).

## Resultado esperado con la semilla

Con la app arrancada con el perfil `h2`, `GET /tasks/overdue` devuelve una sola tarea: la `7`
(«Corregir bug de fechas», `IN_PROGRESS`, vencida ayer). Las tareas `2` y `8` también tienen fecha
pasada, pero están `DONE`.

## Restricciones

- No modifiques ningún test existente.
- No toques archivos fuera de `TaskService.java`, `TaskController.java`, `TaskServiceTest.java` y
  `TaskControllerTest.java`.
- Al terminar, `mvn -q test` tiene que pasar completo.


[cost: 0% used · $0.30 left]
```

</details>


---

<sub>7s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/specs/progress.md.**

`/home/gordolap/taskflow-copilot-oscarmariles/specs/progress.md`

<details>
<summary>78 lines</summary>

````
# Especificación — `GET /reports/progress`

## Qué

Un reporte con el avance de **cada** proyecto: cuántas tareas tiene, cuántas están terminadas y qué
porcentaje representan. Sirve para una pantalla de «cómo vamos» sin pedir las tareas proyecto por
proyecto.

```
GET /reports/progress
Authorization: Bearer <token>
```

## Respuesta 200

```json
[
  { "projectId": 1, "projectName": "Plataforma TaskFlow", "totalTasks": 5, "doneTasks": 1, "percentDone": 20.0 },
  { "projectId": 2, "projectName": "App Móvil",           "totalTasks": 4, "doneTasks": 1, "percentDone": 25.0 },
  { "projectId": 3, "projectName": "Migración Legacy",    "totalTasks": 0, "doneTasks": 0, "percentDone": 0.0 }
]
```

| Campo | Tipo | Qué es |
|---|---|---|
| `projectId` | número | el `id` del proyecto |
| `projectName` | texto | el `name` del proyecto |
| `totalTasks` | número | cuántas tareas tiene el proyecto |
| `doneTasks` | número | cuántas de esas están en `DONE` |
| `percentDone` | número decimal | `doneTasks` entre `totalTasks`, por 100, redondeado a **un decimal** |

## Reglas

1. Aparecen **todos** los proyectos, también los que no tienen tareas.
2. Proyecto sin tareas: `totalTasks` 0, `doneTasks` 0 y `percentDone` **`0.0`**. Nunca `NaN` ni un
   error por dividir entre cero.
3. El porcentaje se calcula en decimal **antes** de dividir (`doneTasks * 100.0 / totalTasks`) y se
   redondea a un decimal: 1 de 3 → `33.3`; 2 de 3 → `66.7`; 1 de 8 → `12.5`. Es la trampa `long/long`
   que ya documenta `ReportService.porcentajeCompletadas()`: con división entera, 1 de 4 da `0`.
4. Orden: por `projectId` ascendente, aunque el repositorio los devuelva en otro orden.
5. Seguridad: cualquier usuario autenticado puede pedirlo (sin token → `401`). No cambies
   `SecurityConfig`.

## Dónde

- DTO de salida nuevo en `com.taskflow.dto`:
  `public record ProjectProgressResponse(Long projectId, String projectName, long totalTasks, long doneTasks, double percentDone)`,
  con su Javadoc.
- Mapper: método nuevo `public static ProjectProgressResponse aProgreso(Project proyecto, long totalTasks, long doneTasks, double percentDone)`
  en `ProjectMapper`.
- Método nuevo en `ProjectService`: `public List<ProjectProgressResponse> progresoPorProyecto()`.
  `ProjectService` ya tiene los dos repositorios que hacen falta (`projectRepository` y
  `taskRepository`): usa `projectRepository.findAll()` y `taskRepository.findByProjectId(Long)`.
  **No agregues métodos a los repositorios.** La cuenta y el redondeo van aquí, no en el controller.
- Controller **nuevo** `ReportController` en `com.taskflow.controller`, con
  `@Tag(name = "Reports", description = …)`, `@GetMapping("/reports/progress")` y `@Operation` en
  español. Recibe `ProjectService` por constructor. Es un controller nuevo, así que ningún slice test
  existente lo conoce y no rompe nada.

## Tests que deben existir al terminar

Los dos en **clases nuevas**:

- **Unit** `src/test/java/com/taskflow/unit/ProgresoProyectosServiceTest.java`, con `@Mock` de
  `ProjectRepository`, `TaskRepository` y `UserRepository` (los tres del constructor de
  `ProjectService`) e `@InjectMocks ProjectService`. Un caso con tres proyectos que el mock devuelve
  en orden `3, 1, 2`:
  - el 1 con 5 tareas y 1 `DONE` → `20.0`;
  - el 2 con 3 tareas y 1 `DONE` → `33.3` (prueba el redondeo);
  - el 3 sin tareas → `0.0`;
  - y la lista sale en orden `1, 2, 3`.
- **Slice** `src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java`, con
  `@WebMvcTest(ReportController.class)`, `@AutoConfigureMockMvc(addFilters = false)` y `@MockitoBean`
  de `ProjectService` y `JwtAuthenticationFilter`. Caso: `200` y cada campo del JSON de los dos
  primeros elementos que devuelve el mock (`$[0].projectId`, `$[0].percentDone`, `$[1].totalTasks`…).

## Resultado esperado con la semilla

Con la app recién arrancada con el perfil `h2` y el token de `ana`:

| Petición | Resultado |
|---|---|
| `GET /reports/progress` | `200` con los tres objetos del ejemplo de arriba, en ese orden |
| `PATCH /tasks/1/status` con `{"status": "DONE"}` y luego `GET /reports/progress` | el proyecto 1 pasa a `doneTasks` 2 y `percentDone` `40.0` (la tarea 1 tiene responsable, así que el PATCH responde 200) |
| `GET /reports/progress` sin token | `401` |

## Restricciones para el agente

- No modifiques, borres ni desactives ningún test existente.
- No toques archivos fuera de `ProjectProgressResponse.java` (nuevo), `ProjectMapper.java`,
  `ProjectService.java`, `ReportController.java` (nuevo) y las dos clases de test nuevas.
- Al terminar, `mvn -q test` tiene que pasar completo.

El pull request del proyecto final lleva además `semana3/`, `.github/skills/verificar-taskflow/casos-progress.ps1`
y una línea nueva en `verificar.ps1`. Esos archivos los agregas tú en el proceso (PF-2 a PF-7 de la guía),
no el agente: no cuentan contra esta restricción.


[cost: 0% used · $0.30 left]
````

</details>


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/controller/ReportController.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/controller/ReportController.java`

<details>
<summary>23 lines</summary>

```
package com.taskflow.controller;

import com.taskflow.dto.ProjectProgressResponse;
import com.taskflow.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Reports", description = "Reportes de avance de los proyectos.")
public class ReportController {

    private final ProjectService projectService;

    public ReportController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Operation(summary = "Consulta el avance de los proyectos",
            description = "Devuelve las tareas totales y completadas, y su porcentaje, para cada proyecto.")
    @GetMapping("/reports/progress")
    public List<ProjectProgressResponse> getProgress() {
        return projectService.progresoPorProyecto();
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/dto/ProjectProgressResponse.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/dto/ProjectProgressResponse.java`

<details>
<summary>15 lines</summary>

```
package com.taskflow.dto;

/**
 * ProjectProgressResponse — contrato de salida de GET /reports/progress.
 *
 * Representa el avance de un proyecto según sus tareas completadas.
 */
public record ProjectProgressResponse(
        Long projectId,
        String projectName,
        long totalTasks,
        long doneTasks,
        double percentDone
) {
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/mapper/ProjectMapper.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/mapper/ProjectMapper.java`

<details>
<summary>35 lines</summary>

```
package com.taskflow.mapper;

import com.taskflow.dto.ProjectProgressResponse;
import com.taskflow.dto.ProjectResponse;
import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.model.Project;
import com.taskflow.model.TaskStatus;

import java.util.Map;

/**
 * ProjectMapper — puente DTO &lt;-&gt; dominio del lado Project. Estático, a mano, sin MapStruct.
 *
 * Mapeo trivial: la entidad guarda 'ownerId' directo (no un objeto User), así que aResponse no
 * deriva el id desde un objeto — lee p.getOwnerId() tal cual. Cuando el
 * dominio coincide con el contrato de salida (ProjectResponse con ownerId Long), el mapeo es una línea.
 */
public final class ProjectMapper {

    private ProjectMapper() {
        // no instanciable
    }

    /** Entidad -> DTO de salida. ownerId sale directo del campo (sin puente por objeto). */
    public static ProjectResponse aResponse(Project p) {
        return new ProjectResponse(p.getId(), p.getName(), p.getDescription(),
                p.getOwnerId(), p.getCreatedAt());
    }

    /** Proyecto + conteos ya calculados por el service -> DTO de salida de GET /projects/{id}/summary. */
    public static ProjectSummaryResponse aResumen(Project p, long totalTasks, Map<TaskStatus, Long> byStatus,
                                                  long overdue) {
        return new ProjectSummaryResponse(p.getId(), p.getName(), totalTasks, byStatus, overdue);
    }

    /** Proyecto + conteos ya calculados por el service -> DTO de salida de GET /reports/progress. */
    public static ProjectProgressResponse aProgreso(Project proyecto, long totalTasks, long doneTasks,
                                                    double percentDone) {
        return new ProjectProgressResponse(proyecto.getId(), proyecto.getName(), totalTasks, doneTasks, percentDone);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/service/ProjectService.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/service/ProjectService.java`

<details>
<summary>130 lines</summary>

```
package com.taskflow.service;

import com.taskflow.dto.ProjectProgressResponse;
import com.taskflow.dto.ProjectRequest;
import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.exception.ProjectNotFoundException;
import com.taskflow.mapper.ProjectMapper;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.model.User;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * ProjectService — la capa de negocio del lado Project. Cero HTTP aquí (el "no existe" se traduce con
 * orElseThrow -> ProjectNotFoundException; el advice le pone el 404).
 *
 * Dos decisiones que se ven aquí:
 *   - Project guarda un ownerId (Long), no un objeto User, así que 'crear' y 'reemplazar' manejan
 *     ese Long. 'crear' construye con id null y la BD asigna el id (IDENTITY).
 *   - 'tareasDe' usa la derived query taskRepository.findByProjectId(id) en vez de filtrar findAll()
 *     con un stream: el filtro lo hace la BD.
 */
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;   // para resolver el owner desde el username del JWT

    public ProjectService(ProjectRepository projectRepository, TaskRepository taskRepository,
                          UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    /** Todos los proyectos. */
    public List<Project> listar() {
        return projectRepository.findAll();
    }

    /** Un proyecto por id (el Optional sube tal cual: el controller decide 404 vs 200). */
    public Optional<Project> buscarPorId(Long id) {
        return projectRepository.findById(id);
    }

    /**
     * Las tareas de un proyecto, con la derived query taskRepository.findByProjectId(projectId):
     * el WHERE project_id = ? lo hace
     * la BD (viajan solo las filas del proyecto). "no existe el proyecto" (404) lo decide el
     * controller con buscarPorId; ESTE método, si el proyecto existe pero no tiene tareas, devuelve
     * [] (-> 200 con []). No son lo mismo.
     */
    public List<Task> tareasDe(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    /**
     * Crea un proyecto (POST): el request trae name y description; el ownerId NO es una constante
     * — se resuelve del USERNAME AUTENTICADO (el que puso el JWT en el
     * Authentication). El dueño no lo decide el cliente ni una semilla: es QUIEN llama. createdAt = hoy;
     * id == null -> la BD lo asigna (IDENTITY).
     */
    public Project crear(ProjectRequest request, String ownerUsername) {
        User owner = userRepository.findByUsername(ownerUsername)
                .orElseThrow(() -> new UsernameNotFoundException(ownerUsername));
        Project nuevo = new Project(null, request.name(), request.description(),
                owner.getId(), LocalDate.now());
        return projectRepository.save(nuevo);
    }

    /**
     * Reemplazo COMPLETO (PUT): existe -> reconstruye con el MISMO id, conservando ownerId y createdAt
     * (el cliente no los toca); name y description vienen del request. save con id presente = update.
     * No existe -> 404.
     */
    public Project reemplazar(Long id, ProjectRequest request) {
        Project actual = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        Project reemplazo = new Project(actual.getId(), request.name(), request.description(),
                actual.getOwnerId(), actual.getCreatedAt());
        return projectRepository.save(reemplazo);
    }

    /**
     * Elimina un proyecto (DELETE) con CASCADA MANUAL: borra primero sus tareas (regla "no Task sin
     * Project" — y además la FK task.project_id lo EXIGE: borrar el proyecto con tareas colgando daría
     * una violación de integridad) y luego el proyecto. No existe -> 404. La regla owner/ADMIN no
     * vive aquí: la aplica el @PreAuthorize del controller antes de llegar a este método.
     */
    public void eliminar(Long id) {
        projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        tareasDe(id).forEach(t -> taskRepository.deleteById(t.getId()));   // cascada manual (la FK obliga el orden)
        projectRepository.deleteById(id);
    }

    /**
     * Resumen de un proyecto que ya existe (el 404 lo resuelve el controller): cuántas tareas tiene en cada
     * estado y cuántas están vencidas. Vencida = Task.estaVencida(); la regla no se reescribe aquí.
     */
    public ProjectSummaryResponse resumen(Project proyecto) {
        List<Task> tareas = taskRepository.findByProjectId(proyecto.getId());
        Map<TaskStatus, Long> porEstado = new EnumMap<>(TaskStatus.class);
        for (TaskStatus estado : TaskStatus.values()) {
            porEstado.put(estado, 0L);                      // las tres claves siempre, aunque valgan 0
        }
        tareas.forEach(t -> porEstado.merge(t.getStatus(), 1L, Long::sum));
        long vencidas = tareas.stream().filter(Task::estaVencida).count();
        return ProjectMapper.aResumen(proyecto, tareas.size(), porEstado, vencidas);
    }

    /** Avance de todos los proyectos, ordenados por id ascendente. */
    public List<ProjectProgressResponse> progresoPorProyecto() {
        return projectRepository.findAll().stream()
                .sorted(Comparator.comparing(Project::getId))
                .map(proyecto -> {
                    List<Task> tareas = taskRepository.findByProjectId(proyecto.getId());
                    long totalTasks = tareas.size();
                    long doneTasks = tareas.stream()
                            .filter(tarea -> tarea.getStatus() == TaskStatus.DONE)
                            .count();
                    double percentDone = totalTasks == 0
                            ? 0.0
                            : Math.round(doneTasks * 1000.0 / totalTasks) / 10.0;
                    return ProjectMapper.aProgreso(proyecto, totalTasks, doneTasks, percentDone);
                })
                .toList();
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java`

<details>
<summary>45 lines</summary>

```
package com.taskflow.slice;

import com.taskflow.controller.ReportController;
import com.taskflow.dto.ProjectProgressResponse;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProgresoProyectosControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void getProgreso_devuelve200ConCadaCampo() throws Exception {
        when(projectService.progresoPorProyecto()).thenReturn(List.of(
                new ProjectProgressResponse(1L, "Plataforma TaskFlow", 5, 1, 20.0),
                new ProjectProgressResponse(2L, "App Móvil", 3, 1, 33.3)));

        mockMvc.perform(get("/reports/progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(1))
                .andExpect(jsonPath("$[0].projectName").value("Plataforma TaskFlow"))
                .andExpect(jsonPath("$[0].totalTasks").value(5))
                .andExpect(jsonPath("$[0].doneTasks").value(1))
                .andExpect(jsonPath("$[0].percentDone").value(20.0))
                .andExpect(jsonPath("$[1].projectId").value(2))
                .andExpect(jsonPath("$[1].projectName").value("App Móvil"))
                .andExpect(jsonPath("$[1].totalTasks").value(3))
                .andExpect(jsonPath("$[1].doneTasks").value(1))
                .andExpect(jsonPath("$[1].percentDone").value(33.3));
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/unit/ProgresoProyectosServiceTest.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/unit/ProgresoProyectosServiceTest.java`

<details>
<summary>57 lines</summary>

```
package com.taskflow.unit;

import com.taskflow.dto.ProjectProgressResponse;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgresoProyectosServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService service;

    @Test
    void progresoPorProyecto_calculaPorcentajesYOrdenaPorId() throws TaskValidationException {
        Project proyecto3 = new Project(3L, "Migración Legacy", "d", 1L, null);
        Project proyecto1 = new Project(1L, "Plataforma TaskFlow", "d", 1L, null);
        Project proyecto2 = new Project(2L, "App Móvil", "d", 1L, null);
        when(projectRepository.findAll()).thenReturn(List.of(proyecto3, proyecto1, proyecto2));
        when(taskRepository.findByProjectId(1L)).thenReturn(List.of(
                tarea(1L, 1L, TaskStatus.DONE),
                tarea(2L, 1L, TaskStatus.TODO),
                tarea(3L, 1L, TaskStatus.IN_PROGRESS),
                tarea(4L, 1L, TaskStatus.TODO),
                tarea(5L, 1L, TaskStatus.TODO)));
        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
                tarea(6L, 2L, TaskStatus.DONE),
                tarea(7L, 2L, TaskStatus.TODO),
                tarea(8L, 2L, TaskStatus.IN_PROGRESS)));
        when(taskRepository.findByProjectId(3L)).thenReturn(List.of());

        assertEquals(List.of(
                new ProjectProgressResponse(1L, "Plataforma TaskFlow", 5, 1, 20.0),
                new ProjectProgressResponse(2L, "App Móvil", 3, 1, 33.3),
                new ProjectProgressResponse(3L, "Migración Legacy", 0, 0, 0.0)),
                service.progresoPorProyecto());
    }

    private Task tarea(Long id, Long projectId, TaskStatus status) throws TaskValidationException {
        return new Task(id, "Tarea " + id, "d", status, Priority.MED, projectId, null, null);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/service/ReportService.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/service/ReportService.java`

<details>
<summary>111 lines</summary>

```
package com.taskflow.service;

import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * ReportService — los reportes, cada uno calculado donde conviene, con JUICIO.
 *
 * La idea NO es "meter derived queries en todo": es DECIDIR, método por método, dónde manda la
 * BD y dónde mandan los streams. Los métodos de consulta llevan un comentario que justifica la
 * decisión. Tres categorías:
 *   - DERIVED: el filtro/conteo lo hace la BD y viajan menos filas (buscarPorTitulo, porcentaje...).
 *   - MIXTO: la BD filtra, el stream ordena porque el orden es regla de DOMINIO, no del dialecto.
 *   - STREAMS: agrupaciones Map&lt;K, List&lt;Task&gt;&gt; que SQL GROUP BY no devuelve (da conteos);
 *     a esta escala la claridad gana. Nota honesta: con millones de filas se repiensa.
 *
 * repo es el JpaRepository (proxy de Spring Data), pero el constructor recibe la INTERFAZ
 * TaskRepository por inyección: no depende de qué implementación hay detrás. Esa es la paga de
 * programar contra el contrato.
 */
@Service
public class ReportService {

    private final TaskRepository repo;

    public ReportService(TaskRepository repo) {
        this.repo = repo;
    }

    // ---- Predicados nombrados (se leen como reglas de negocio y se reutilizan en los streams) ----

    /** Una tarea está pendiente mientras NO esté DONE. '!=' entre enums es seguro. */
    public static final Predicate<Task> ES_PENDIENTE = t -> t.getStatus() != TaskStatus.DONE;

    /** Está sin asignar si no tiene responsable. */
    public static final Predicate<Task> SIN_ASIGNAR = t -> t.getAssigneeId() == null;

    // ==================== Reportes ====================

    /**
     * Tareas por estado: agrupa por estado.
     * streams: SQL GROUP BY devuelve CONTEOS, no Map&lt;Enum, List&lt;Task&gt;&gt;; a esta escala la claridad gana.
     */
    public Map<TaskStatus, List<Task>> tareasPorEstado() {
        return repo.findAll().stream()
                .collect(Collectors.groupingBy(Task::getStatus));
    }

    /**
     * Pendientes ordenadas con la ESTRATEGIA que se le pase.
     * mixto: el filtro "no DONE" va a la BD (findByStatusNot); el ORDEN es intercambiable y de dominio, en stream.
     */
    public List<Task> pendientes(Comparator<Task> orden) {
        return repo.findByStatusNot(TaskStatus.DONE).stream()
                .sorted(orden)
                .collect(Collectors.toList());
    }

    /**
     * Pendientes ordenadas por fecha. Delega en la sobrecarga con POR_FECHA.
     * mixto: el orden de los null (nullsLast) es regla de DOMINIO, no del dialecto — el comparator se queda en Java.
     */
    public List<Task> pendientesPorFecha() {
        return pendientes(TaskOrders.POR_FECHA);
    }

    /**
     * Buscar por título: las tareas cuyo título CONTIENE q, sin distinguir mayúsculas.
     * derived: el LIKE lo hace la BD (findByTitleContainingIgnoreCase); viajan menos filas que traer todo y filtrar en memoria.
     */
    public List<Task> buscarPorTitulo(String q) {
        return repo.findByTitleContainingIgnoreCase(q);
    }

    /**
     * % completadas: DONE respecto al total.
     * derived: contar en la BD (countByStatus/count), no traer todo para contarlo; ojo con la trampa long/long (* 100.0).
     */
    public double porcentajeCompletadas() {
        long total = repo.count();
        if (total == 0) {
            return 0.0;                                  // evita 0/0 = NaN
        }
        long completadas = repo.countByStatus(TaskStatus.DONE);
        return completadas * 100.0 / total;             // * 100.0 ANTES de dividir (si no, división entera -> 0)
    }

    /**
     * Tareas por asignado: agrupa por assigneeId (primero descarta las sin responsable: groupingBy
     * lanza NPE si el clasificador da null).
     * streams: es otra agrupación Map&lt;K, List&lt;Task&gt;&gt; que GROUP BY no devuelve; claridad a esta escala.
     */
    public Map<Long, List<Task>> tareasPorAsignado() {
        return repo.findAll().stream()
                .filter(SIN_ASIGNAR.negate())
                .collect(Collectors.groupingBy(Task::getAssigneeId));
    }

    /** Cuántas tareas están sin asignar (complemento del reporte anterior). */
    public long sinAsignar() {
        return repo.findAll().stream()
                .filter(SIN_ASIGNAR)
                .count();
    }

    // ==================== Reportes extra ====================

    /** Tareas por prioridad: mismo patrón de agrupación en stream. */
    public Map<Priority, List<Task>> tareasPorPrioridad() {
        return repo.findAll().stream()
                .collect(Collectors.groupingBy(Task::getPriority));
    }

    /** Exportar títulos a una sola línea CSV con Collectors.joining(", "). */
    public String titulosCsv() {
        return repo.findAll().stream()
                .map(Task::getTitle)
                .collect(Collectors.joining(", "));
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/model/TaskStatus.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/model/TaskStatus.java`

<details>
<summary>20 lines</summary>

```
package com.taskflow.model;

/**
 * TaskStatus — los 3 estados posibles de una tarea. Conjunto CERRADO que vigila el
 * compilador: nadie puede meter un "DONEE", como pasaría con String mágicos.
 *
 * Cada constante lleva su 'etiqueta' legible: un enum PUEDE tener campos y constructor.
 */
public enum TaskStatus {
    TODO("Por hacer"),
    IN_PROGRESS("En curso"),
    DONE("Hecha");

    private final String etiqueta;

    TaskStatus(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>19s</sub>

### `rg`

**ProjectProgressResponse|Javadoc|ProjectProgressResponse —|Representa el avance|sin token|requestMatchers|anyRequest**

`"ProjectProgressResponse|Javadoc|ProjectProgressResponse —|Representa el avance|sin token|requestMatchers|anyRequest" (src/main/java/com/taskflow/dto/ProjectProgressResponse.java, src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java, src/main/java/com/taskflow/security/SecurityConfig.java)`

<details>
<summary>8 matches</summary>

```
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/dto/ProjectProgressResponse.java:4: * ProjectProgressResponse — contrato de salida de GET /reports/progress.
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/dto/ProjectProgressResponse.java:6: * Representa el avance de un proyecto según sus tareas completadas.
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/dto/ProjectProgressResponse.java:8:public record ProjectProgressResponse(
/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java:4:import com.taskflow.dto.ProjectProgressResponse;
/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java:37:                new ProjectProgressResponse(1L, "Plataforma TaskFlow", 5, 1, 20.0),
/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java:38:                new ProjectProgressResponse(2L, "App Móvil", 3, 1, 33.3)));

(Warning: Some search paths were skipped because they do not exist: /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/security/SecurityConfig.java)

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>19s</sub>

### `view` — Failed

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/security/SecurityConfig.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/security/SecurityConfig.java`

```
Path does not exist
```


---

<sub>22s</sub>

### `glob`

**\*\*/\*Security\*Config\*.java**

`"**/*Security*Config*.java" in src/main/java`

```
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/config/SecurityConfig.java

[cost: 1% used · $0.30 left]
```


---

<sub>22s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/config/SecurityConfig.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/config/SecurityConfig.java`

<details>
<summary>165 lines</summary>

```
package com.taskflow.config;

import com.taskflow.security.JwtAuthenticationFilter;
import jakarta.servlet.DispatcherType;
import java.util.List;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * SecurityConfig — la configuración de seguridad de la API. Reemplaza CADA default de
 * spring-boot-starter-security:
 *   - la SecurityFilterChain por defecto -> nuestra chain con lambda DSL (moderna: el
 *     WebSecurityConfigurerAdapter MURIÓ en Spring Security 6, los tutoriales viejos no compilan);
 *   - el usuario en memoria -> la tabla users (vía JpaUserDetailsService);
 *   - Basic Auth -> JWT stateless (nuestro JwtAuthenticationFilter).
 *
 * @EnableMethodSecurity habilita @PreAuthorize (la regla de owner en el DELETE de proyectos).
 * Decisión de diseño: reglas por URL para lo GRUESO (aquí) + UN @PreAuthorize para lo DATA-DRIVEN.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * La SecurityFilterChain. ORDEN de los matchers: de lo específico a lo general, y
     * anyRequest().authenticated() SIEMPRE al final (declararlo antes de un permitAll ->
     * IllegalStateException y la app NI ARRANCA).
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF deshabilitado: protege apps con SESIÓN/cookies (un atacante forja requests que
                // viajan con tu cookie). Con token en header no hay cookie que forjar. En una app
                // server-side con sesión NO se deshabilita.
                .csrf(csrf -> csrf.disable())
                // CORS ANTES que todo lo demas: sin esto, un frontend servido en otro origen
                // (localhost:5173, :3000, :4200...) ni siquiera llega. El navegador manda primero
                // un OPTIONS de preflight, ese OPTIONS no lleva token, cae en
                // anyRequest().authenticated() -> 401, y el navegador cancela la peticion real.
                // El sintoma que ve quien programa el front es un error de CORS que no menciona
                // autenticacion por ningun lado. Con .cors(), Spring Security atiende el preflight
                // ANTES de la cadena de autenticacion.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        // ERROR primero, y no es un detalle: cuando Spring no encuentra un handler
                        // responde 404 y REENVIA a /error. Ese reenvio vuelve a pasar por esta cadena,
                        // /error no estaba permitido, y el resultado era un 401 "No autenticado" para
                        // CUALQUIER ruta mal escrita. Quien se equivocaba en una letra de la URL se
                        // ponia a arreglar su login, que no era el problema. Permitiendo el dispatch
                        // de ERROR, el codigo real (404) llega intacto al cliente.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // La UI estática (index.html, register.html,
                        // projects.html, project.html, help.html y sus css/js), que vive
                        // en src/main/resources/static/. Sin esta línea, anyRequest()
                        // .authenticated() devuelve 401 hasta para "/" y el navegador no
                        // llega ni a pintar el login: la UI no se puede servir desde aquí.
                        // Solo GET, y solo la raíz o rutas con extensión — el API no usa
                        // extensiones, así que no hay forma de que choquen.
                        .requestMatchers(HttpMethod.GET,
                                "/", "/*.html", "/css/**", "/js/**", "/favicon.ico").permitAll()
                        // Público: login/registro y las herramientas de doc/consola.
                        .requestMatchers("/auth/**").permitAll()
                        // /info: metadatos del servicio (nombre + versión) — PÚBLICO para el smoke
                        // test de un despliegue (curl http://<host>:8080/info). Sin esta línea
                        // heredaría anyRequest().authenticated() -> 401 sin token, y el smoke test
                        // no podría distinguir "no desplegado" de "desplegado y pidiendo login".
                        .requestMatchers("/info").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        // Todo lo demás exige autenticación (sin token -> 401).
                        .anyRequest().authenticated())
                // Stateless: el servidor no guarda sesión; cada request se autoexplica con su token.
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Sin este entry point, el anónimo recibiría 403; lo forzamos a 401 JSON (la
                // distinción 401 vs 403 depende de esto).
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(restAuthenticationEntryPoint())
                        .accessDeniedHandler(restAccessDeniedHandler()))
                // La consola H2 se pinta en un <frame>: permitir same-origin para que no salga en blanco.
                .headers(h -> h.frameOptions(f -> f.sameOrigin()))
                // Nuestro filtro JWT ANTES del de user/password: si hay Bearer válido, ya deja autenticado.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * CORS para frontends servidos en otro origen. Origen abierto A PROPOSITO: cada frontend corre en
     * su propio puerto (Vite 5173, CRA 3000, Angular 4200...) y mantener una lista de orígenes
     * sería pelearse con ella a cada cambio.
     *
     * allowCredentials queda en FALSE, y por eso "*" es admisible: el token viaja en la cabecera
     * Authorization, no en una cookie. Si algun dia se pasara a cookies, "*" dejaria de estar
     * permitido por la propia especificacion y habria que enumerar los origenes.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOriginPatterns(List.of("*"));
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("*"));
        cfg.setAllowCredentials(false);
        cfg.setMaxAge(3600L);   // el navegador cachea el preflight una hora
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }

    /** BCrypt: salt automático + factor de costo. El mismo password da hashes DISTINTOS -> matches(). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager: Spring lo arma a partir de los
     * beans presentes (nuestro UserDetailsService + PasswordEncoder) en un DaoAuthenticationProvider.
     * Lo usa AuthService.login para verificar credenciales.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Entry point: responde 401 JSON cuando un request SIN autenticación toca un endpoint
     * protegido. "No sé quién eres" -> 401 (autenticación), distinto del 403 (autorización).
     */
    @Bean
    public AuthenticationEntryPoint restAuthenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":401,\"message\":\"No autenticado: falta un token válido.\"}");
        };
    }

    /**
     * Access denied handler: 403 JSON cuando un usuario AUTENTICADO no tiene permiso
     * (la regla @PreAuthorize del owner al borrar un proyecto ajeno). Distinto del 401.
     */
    @Bean
    public AccessDeniedHandler restAccessDeniedHandler() {
        return (request, response, ex) -> {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":403,\"message\":\"Sin permiso para esta operación.\"}");
        };
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>29s</sub>

### `rg`

**@AutoConfigureMockMvc|@Test|mockMvc.perform|getProgress**

`"@AutoConfigureMockMvc|@Test|mockMvc.perform|getProgress" (src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java)`

```
/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java:22:@AutoConfigureMockMvc(addFilters = false)
/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java:34:    @Test
/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java:40:        mockMvc.perform(get("/reports/progress"))

[cost: 2% used · $0.29 left]
```


---

<sub>33s</sub>

### Copilot

| # | Gravedad | Archivo:línea | Punto de la checklist | Qué pasa | Qué harías |
|---|---|---|---|---|---|
| 1 | Sugerencia | `ProgresoProyectosControllerTest.java:22,40` | Tests que prueban algo | El slice desactiva los filtros y solo verifica el caso 200; no comprueba el 401 sin token que pide la especificación. La configuración actual exige autenticación para las demás rutas. | Añadir una prueba de seguridad separada que verifique el 401. |

**Casos sin test:** petición a `/reports/progress` sin token → 401.

Veredicto: APROBADO

---

<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>
