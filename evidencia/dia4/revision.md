# Copilot CLI Session

> [!NOTE]
> - **Session ID:** `e1e30219-6147-4b61-a04d-9e1808bea535`  
> - **Started:** 8/12/2026, 8:09:06 a.m.  
> - **Duration:** 32s  
> - **Exported:** 8/12/2026, 8:09:38 a.m.  

---

<sub>1s</sub>

### User

Revisa evidencia/dia4/summary.diff contra la especificación specs/summary.md.

---

<sub>3s</sub>

### `skill` — Failed

**none**

<details>
<summary>Arguments</summary>

```json
{
  "skill": "none"
}
```

</details>

```
Skill not found: none
```


---

<sub>5s</sub>

### `view` — Failed

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/evidencia/dia4/summary.diff.**

`/home/gordolap/taskflow-copilot-oscarmariles/evidencia/dia4/summary.diff`

```
Path does not exist
```


---

<sub>5s</sub>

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

### `glob`

**/home/gordolap/taskflow-copilot-oscarmariles**

`"**/summary.diff"`

```
No files matched the pattern.

[cost: 0% used · $0.30 left]
```


---

<sub>7s</sub>

### `glob`

**/home/gordolap/taskflow-copilot-oscarmariles**

`"**/*Summary*"`

```
/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java
/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/dto/ProjectSummaryResponse.java

[cost: 0% used · $0.30 left]
```


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/evidencia/dia4.**

`/home/gordolap/taskflow-copilot-oscarmariles/evidencia/dia4`

```
verificar-sesion.md
verificar.txt

[cost: 0% used · $0.30 left]
```


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/dto/ProjectSummaryResponse.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/dto/ProjectSummaryResponse.java`

<details>
<summary>17 lines</summary>

```
package com.taskflow.dto;

import com.taskflow.model.TaskStatus;

import java.util.Map;

/**
 * ProjectSummaryResponse — contrato de salida de GET /projects/{id}/summary.
 *
 * byStatus trae siempre las tres claves de TaskStatus (TODO, IN_PROGRESS, DONE), aunque valgan 0.
 */
public record ProjectSummaryResponse(
        Long projectId,
        String projectName,
        long totalTasks,
        Map<TaskStatus, Long> byStatus,
        long overdue
) {
}


[cost: 0% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java`

<details>
<summary>59 lines</summary>

```
package com.taskflow.unit;

import com.taskflow.dto.ProjectSummaryResponse;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/** Unit de ProjectService.resumen: sin Spring, tareas reales. */
@ExtendWith(MockitoExtension.class)
class ProjectSummaryServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService service;

    private final Project appMovil = new Project(2L, "App Móvil", "d", 2L, null);

    @Test
    void resumen_cuentaPorEstadoYVencidas() throws TaskValidationException {
        LocalDate ayer = LocalDate.now().minusDays(1);
        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
                tarea(6L, TaskStatus.TODO, LocalDate.now().plusDays(10)),
                tarea(7L, TaskStatus.IN_PROGRESS, ayer),          // vencida
                tarea(8L, TaskStatus.DONE, ayer.minusDays(4)),    // fecha pasada pero DONE: NO vence
                tarea(9L, TaskStatus.IN_PROGRESS, null)));        // sin fecha: NO vence

        // Contado a mano: TODO 1, IN_PROGRESS 2, DONE 1; vencida solo la 7 (igual que el proyecto 2 de la semilla)
        assertEquals(new ProjectSummaryResponse(2L, "App Móvil", 4,
                        Map.of(TaskStatus.TODO, 1L, TaskStatus.IN_PROGRESS, 2L, TaskStatus.DONE, 1L), 1),
                service.resumen(appMovil));
    }

    @Test
    void resumen_proyectoSinTareas_todoEnCeroYLasTresClaves() {
        Project legacy = new Project(3L, "Migración Legacy", "d", 1L, null);
        when(taskRepository.findByProjectId(3L)).thenReturn(List.of());

        assertEquals(new ProjectSummaryResponse(3L, "Migración Legacy", 0,
                        Map.of(TaskStatus.TODO, 0L, TaskStatus.IN_PROGRESS, 0L, TaskStatus.DONE, 0L), 0),
                service.resumen(legacy));
    }

    private Task tarea(Long id, TaskStatus estado, LocalDate fecha) throws TaskValidationException {
        return new Task(id, "Tarea " + id, "d", estado, Priority.MED, 2L, 1L, fecha);
    }
}


[cost: 0% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java`

<details>
<summary>54 lines</summary>

```
package com.taskflow.slice;

import com.taskflow.controller.ProjectController;
import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.model.Project;
import com.taskflow.model.TaskStatus;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Slice web de GET /projects/{id}/summary: solo el contrato HTTP. */
@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)   // la seguridad no se prueba en el slice; el 401 de esta ruta lo comprueba verificar.ps1
class ProjectSummaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void getResumen_existente_devuelve200ConCadaCampo() throws Exception {
        when(projectService.buscarPorId(2L)).thenReturn(Optional.of(new Project(2L, "App Móvil", "d", 2L, null)));
        when(projectService.resumen(any(Project.class))).thenReturn(new ProjectSummaryResponse(2L, "App Móvil", 4,
                Map.of(TaskStatus.TODO, 1L, TaskStatus.IN_PROGRESS, 2L, TaskStatus.DONE, 1L), 1));

        mockMvc.perform(get("/projects/2/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(2))
                .andExpect(jsonPath("$.projectName").value("App Móvil"))
                .andExpect(jsonPath("$.totalTasks").value(4))
                .andExpect(jsonPath("$.byStatus.TODO").value(1))
                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(2))
                .andExpect(jsonPath("$.byStatus.DONE").value(1))
                .andExpect(jsonPath("$.overdue").value(1));
    }

    @Test
    void getResumen_proyectoInexistente_devuelve404() throws Exception {
        when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projects/99/summary"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}


[cost: 0% used · $0.30 left]
```

</details>


---

<sub>12s</sub>

### `rg`

**/home/gordolap/taskflow-copilot-oscarmariles/src/main/java**

`"resumen\(|summary|estaVencida|findByProjectId" in *.java (src/main/java)`

<details>
<summary>247 matches</summary>

```
[grep content: 80 matches across 11 file(s) under /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow; delimited groups]

service/ProjectService.java (7 match(es)):
  27-  * Dos decisiones que se ven aquí:
  28-  *   - Project guarda un ownerId (Long), no un objeto User, así que 'crear' y 'reemplazar' manejan
  29-  *     ese Long. 'crear' construye con id null y la BD asigna el id (IDENTITY).
  30:  *   - 'tareasDe' usa la derived query taskRepository.findByProjectId(id) en vez de filtrar findAll()
  31-  *     con un stream: el filtro lo hace la BD.
  32-  */
  33- @Service
  55-     }
  56- 
  57-     /**
  58:      * Las tareas de un proyecto, con la derived query taskRepository.findByProjectId(projectId):
  59-      * el WHERE project_id = ? lo hace
  60-      * la BD (viajan solo las filas del proyecto). "no existe el proyecto" (404) lo decide el
  61-      * controller con buscarPorId; ESTE método, si el proyecto existe pero no tiene tareas, devuelve
  62-      * [] (-> 200 con []). No son lo mismo.
  63-      */
  64-     public List<Task> tareasDe(Long projectId) {
  65:         return taskRepository.findByProjectId(projectId);
  66-     }
  67- 
  68-     /**
  107- 
  108-     /**
  109-      * Resumen de un proyecto que ya existe (el 404 lo resuelve el controller): cuántas tareas tiene en cada
  110:      * estado y cuántas están vencidas. Vencida = Task.estaVencida(); la regla no se reescribe aquí.
  111-      */
  112:     public ProjectSummaryResponse resumen(Project proyecto) {
  113:         List<Task> tareas = taskRepository.findByProjectId(proyecto.getId());
  114-         Map<TaskStatus, Long> porEstado = new EnumMap<>(TaskStatus.class);
  115-         for (TaskStatus estado : TaskStatus.values()) {
  116-             porEstado.put(estado, 0L);                      // las tres claves siempre, aunque valgan 0
  117-         }
  118-         tareas.forEach(t -> porEstado.merge(t.getStatus(), 1L, Long::sum));
  119:         long vencidas = tareas.stream().filter(Task::estaVencida).count();
  120-         return ProjectMapper.aResumen(proyecto, tareas.size(), porEstado, vencidas);
  121-     }
  122- }

service/TaskService.java (1 match(es)):
  107-     /** Lista solo las tareas vencidas, ordenadas por fecha límite ascendente. */
  108-     public List<Task> vencidas() {
  109-         return repository.findAll().stream()
  110:                 .filter(Task::estaVencida)
  111-                 .sorted(TaskOrders.POR_FECHA)
  112-                 .toList();
  113-     }

service/TaskOrders.java (3 match(es)):
  36- 
  37-     /**
  38-      * POR_URGENCIA — la estrategia compuesta, encadenando comparing/thenComparing:
  39:      *   1) las VENCIDAS primero (estaVencida() == true antes que false),
  40-      *   2) a igualdad, prioridad de mayor a menor (HIGH -> MED -> LOW),
  41-      *   3) a igualdad, dueDate ascendente con las sin fecha al final.
  42-      *
  43-      * Detalle: el orden natural del enum Priority es LOW, MED, HIGH (LOW el menor); por eso
  44:      * reverseOrder() deja HIGH primero. Y reverseOrder() sobre el boolean de estaVencida() deja
  45-      * el true (vencida) antes que el false.
  46-      */
  47-     public static final Comparator<Task> POR_URGENCIA =
  48:             Comparator.comparing(Task::estaVencida, Comparator.reverseOrder())
  49-                     .thenComparing(Task::getPriority, Comparator.reverseOrder())
  50-                     .thenComparing(Task::getDueDate,
  51-                             Comparator.nullsLast(Comparator.naturalOrder()));

repository/TaskRepository.java (7 match(es)):
  26-     List<Task> findByStatus(TaskStatus status);
  27- 
  28-     /** Tareas de un proyecto (por la columna project_id). La consume ProjectService.tareasDe. */
  29:     List<Task> findByProjectId(Long projectId);
  30- 
  31-     /** Combina dos criterios con And: tareas de un asignado en un estado. */
  32-     List<Task> findByAssigneeIdAndStatus(Long assigneeId, TaskStatus status);

dto/ProjectSummaryResponse.java (1 match(es)):
  5- import java.util.Map;
  6- 
  7- /**
  8:  * ProjectSummaryResponse — contrato de salida de GET /projects/{id}/summary.
  9-  *
  10-  * byStatus trae siempre las tres claves de TaskStatus (TODO, IN_PROGRESS, DONE), aunque valgan 0.
  11-  */

mapper/ProjectMapper.java (1 match(es)):
  26-                 p.getOwnerId(), p.getCreatedAt());
  27-     }
  28- 
  29:     /** Proyecto + conteos ya calculados por el service -> DTO de salida de GET /projects/{id}/summary. */
  30-     public static ProjectSummaryResponse aResumen(Project p, long totalTasks, Map<TaskStatus, Long> byStatus,
  31-                                                   long overdue) {
  32-         return new ProjectSummaryResponse(p.getId(), p.getName(), totalTasks, byStatus, overdue);

controller/ProjectController.java (10 match(es)):
  48-     }
  49- 
  50-     /** GET /projects — todos los proyectos como ProjectResponse. */
  51:     @Operation(summary = "Lista todos los proyectos",
  52-             description = "Devuelve todos los proyectos como ProjectResponse (lista vacía si no hay ninguno).")
  53-     @GetMapping("/projects")
  54-     public List<ProjectResponse> getProjects() {
  58-     }
  59- 
  60-     /** GET /projects/{id} — 200 con ProjectResponse; 404 uniforme si no existe. */
  61:     @Operation(summary = "Obtiene un proyecto por id",
  62-             description = "200 con el ProjectResponse; 404 uniforme si el id no existe.")
  63-     @GetMapping("/projects/{id}")
  64-     public ProjectResponse getProject(@PathVariable("id") Long id) {
  72-      * proyecto inexistente -> 404 (orElseThrow); proyecto sin tareas -> 200 con []. El filtro
  73-      * ?status= es opcional (mismo enum que /tasks). Delega en ProjectService.tareasDe.
  74-      */
  75:     @Operation(summary = "Lista las tareas de un proyecto",
  76-             description = "Tareas del proyecto como TaskResponse; 404 si el proyecto no existe, 200 con [] si no tiene tareas. Filtro opcional ?status=.")
  77-     @GetMapping("/projects/{id}/tasks")
  78-     public List<TaskResponse> getTareasDeProyecto(
  92-      * El owner sale del JWT — el Authentication (inyectado por Spring Security) trae el username
  93-      * del token; el service lo resuelve a ownerId. El dueño es QUIEN crea, no una constante.
  94-      */
  95:     @Operation(summary = "Crea un proyecto",
  96-             description = "El owner se toma del usuario autenticado (el username del JWT).")
  97-     @PostMapping("/projects")
  98-     public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request,
  106-     }
  107- 
  108-     /** PUT /projects/{id} — reemplazo COMPLETO. 200 con ProjectResponse; 404 si no existe. */
  109:     @Operation(summary = "Reemplaza un proyecto",
  110-             description = "Conserva id, owner y createdAt; name y description vienen del cuerpo.")
  111-     @PutMapping("/projects/{id}")
  112-     public ProjectResponse updateProject(@PathVariable("id") Long id,
  124-      * es owner -> 403 (la API SÍ sabe quién es, por eso 403 y no 401). Proyecto inexistente ->
  125-      * esOwner devuelve true a propósito para que hable el 404 del servicio.
  126-      */
  127:     @Operation(summary = "Borra un proyecto y sus tareas",
  128-             description = "Solo ADMIN o el owner. Un USER no-owner recibe 403.")
  129-     @PreAuthorize("hasRole('ADMIN') or @projectSecurity.esOwner(#id, authentication.name)")
  130-     @DeleteMapping("/projects/{id}")
  133-         return ResponseEntity.noContent().build();
  134-     }
  135- 
  136:     /** GET /projects/{id}/summary — 200 con el resumen; 404 uniforme si el proyecto no existe. */
  137:     @Operation(summary = "Resumen de un proyecto",
  138-             description = "Tareas por estado (siempre TODO, IN_PROGRESS y DONE) y cuántas están vencidas. 404 si el proyecto no existe.")
  139:     @GetMapping("/projects/{id}/summary")
  140-     public ProjectSummaryResponse getResumen(@PathVariable("id") Long id) {
  141-         Project proyecto = projectService.buscarPorId(id)
  142-                 .orElseThrow(() -> new ProjectNotFoundException(id));
  143:         return projectService.resumen(proyecto);
  144-     }
  145- }

controller/TaskController.java (8 match(es)):
  55-     }
  56- 
  57-     /** GET /tasks — todas o filtradas por ?status= / ?priority=. Devuelve TaskResponse. */
  58:     @Operation(summary = "Lista tareas",
  59-             description = "Todas las tareas, o filtradas por ?status= / ?priority=. Devuelve TaskResponse.")
  60-     @GetMapping("/tasks")
  61-     public List<TaskResponse> getTasks(
  73-     }
  74- 
  75-     /** GET /tasks/overdue — tareas vencidas ordenadas por fecha límite. */
  76:     @Operation(summary = "Lista las tareas vencidas",
  77-             description = "Devuelve las tareas vencidas de todos los proyectos, primero la más antigua.")
  78-     @GetMapping("/tasks/overdue")
  79-     public List<TaskResponse> getOverdueTasks() {
  81-     }
  82- 
  83-     /** GET /tasks/unassigned — tareas sin responsable, ordenadas por fecha límite. */
  84:     @Operation(summary = "Lista las tareas sin responsable",
  85-             description = "Devuelve las tareas sin responsable de todos los proyectos, primero la fecha más próxima.")
  86-     @GetMapping("/tasks/unassigned")
  87-     public List<TaskResponse> getUnassignedTasks() {
  89-     }
  90- 
  91-     /** GET /tasks/{id} — 200 con TaskResponse, o 404 uniforme (orElseThrow -> advice). */
  92:     @Operation(summary = "Obtiene una tarea por id",
  93-             description = "200 con el TaskResponse; 404 uniforme si el id no existe.")
  94-     @GetMapping("/tasks/{id}")
  95-     public TaskResponse getTaskPorId(@PathVariable("id") Long id) {
  103-      * apuntando a donde el recurso SE LEE (/tasks/{id}), no a la URL de creación. @Valid dispara Bean
  104-      * Validation (400 si falla). Cableo: si el proyecto no existe -> 404 (ProjectNotFoundException).
  105-      */
  106:     @Operation(summary = "Crea una tarea dentro de un proyecto",
  107-             description = "El proyecto debe existir (404 si no). La tarea nace en estado TODO.")
  108-     @PostMapping("/projects/{projectId}/tasks")
  109-     public ResponseEntity<TaskResponse> createTask(@PathVariable("projectId") Long projectId,
  120-     }
  121- 
  122-     /** PUT /tasks/{id} — reemplazo COMPLETO. 200 con TaskResponse; 404 si no existe. */
  123:     @Operation(summary = "Reemplaza una tarea por completo",
  124-             description = "Semántica PUT: conserva id, status y projectId; el resto viene del cuerpo.")
  125-     @PutMapping("/tasks/{id}")
  126-     public TaskResponse updateTask(@PathVariable("id") Long id,
  131-     }
  132- 
  133-     /** DELETE /tasks/{id} — 204 No Content; 404 uniforme si no existe (advice). */
  134:     @Operation(summary = "Borra una tarea",
  135-             description = "204 No Content; 404 uniforme si la tarea no existe.")
  136-     @DeleteMapping("/tasks/{id}")
  137-     public ResponseEntity<Void> deleteTask(@PathVariable("id") Long id) {
  143-      * PATCH /tasks/{id}/status — cambia SOLO el estado. 200 con TaskResponse; 404 si no existe; y
  144-      * 422 si la regla de estado lo prohíbe (DONE sin assignee), vía TaskStateException.
  145-      */
  146:     @Operation(summary = "Cambia el estado de una tarea",
  147-             description = "TODO/IN_PROGRESS/DONE. Pasar a DONE sin responsable responde 422.")
  148-     @PatchMapping("/tasks/{id}/status")
  149-     public TaskResponse patchStatus(@PathVariable("id") Long id,

controller/InfoController.java (7 match(es)):
  33-     public static final String VERSION = "3.0.0";
  34- 
  35-     @SecurityRequirements   // publico: lo consulta el smoke test del deploy, sin credenciales
  36:     @Operation(summary = "Nombre y versión del servicio",
  37-             description = "Público (sin token): lo consume el smoke test del deploy tras cada release.")
  38-     @GetMapping("/info")
  39-     public Map<String, String> info() {

model/Task.java (14 match(es)):
  149-     // ---- Comportamiento: vive CON los datos ----
  150- 
  151-     /** true si tiene fecha, ya pasó, y la tarea aún no está terminada. */
  152:     public boolean estaVencida() {
  153-         return dueDate != null && dueDate.isBefore(LocalDate.now()) && status != TaskStatus.DONE;
  154-     }
  155- 
  258-                 + ", priority=" + priority
  259-                 + ", assigneeId=" + (assigneeId == null ? "sin asignar" : assigneeId)
  260-                 + ", dueDate=" + (dueDate == null ? "sin fecha" : dueDate)
  261:                 + (estaVencida() ? " *VENCIDA*" : "")
  262-                 + '}';
  263-     }
  264- }

controller/AuthController.java (21 match(es)):
  42- 
  43-     /** POST /auth/register — 201 con UserResponse. Username duplicado -> 409 (advice). */
  44-     @SecurityRequirements   // publico: exigir token para registrarse seria circular
  45:     @Operation(summary = "Registra un usuario",
  46-             description = "El password viaja una vez y se guarda hasheado (BCrypt). Nunca se devuelve.")
  47-     @PostMapping("/register")
  48-     public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
  52- 
  53-     /** POST /auth/login — 200 con AuthResponse(token). Credenciales malas -> 401 (advice). */
  54-     @SecurityRequirements   // publico: es el endpoint que ENTREGA el token
  55:     @Operation(summary = "Autentica y devuelve un JWT",
  56-             description = "Manda el token en 'Authorization: Bearer <token>' en los demás endpoints.")
  57-     @PostMapping("/login")
  58-     public AuthResponse login(@Valid @RequestBody LoginRequest request) {
  63-      * GET /auth/me: devuelve el UserResponse del usuario del token. Resuelve el username
  64-      * desde el Authentication (lo puso el JwtAuthenticationFilter); no recibe ningún id del cliente.
  65-      */
  66:     @Operation(summary = "Datos del usuario autenticado",
  67-             description = "Lee el username del token (Authentication), no un id del cliente.")
  68-     @GetMapping("/me")
  69-     public UserResponse me(Authentication authentication) {

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>12s</sub>

### `rg`

**/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow**

`"class ProjectController|buscarPorId|ProjectNotFoundException|record ErrorResponse" in *.java (src/main/java/com/taskflow)`

<details>
<summary>164 matches</summary>

```
[grep content: 98 matches across 7 file(s) under /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow; delimited groups]

service/ProjectService.java (42 match(es)):
  2- 
  3- import com.taskflow.dto.ProjectRequest;
  4- import com.taskflow.dto.ProjectSummaryResponse;
  5: import com.taskflow.exception.ProjectNotFoundException;
  6- import com.taskflow.mapper.ProjectMapper;
  7- import com.taskflow.model.Project;
  8- import com.taskflow.model.Task;
  22- 
  23- /**
  24-  * ProjectService — la capa de negocio del lado Project. Cero HTTP aquí (el "no existe" se traduce con
  25:  * orElseThrow -> ProjectNotFoundException; el advice le pone el 404).
  26-  *
  27-  * Dos decisiones que se ven aquí:
  28-  *   - Project guarda un ownerId (Long), no un objeto User, así que 'crear' y 'reemplazar' manejan
  50-     }
  51- 
  52-     /** Un proyecto por id (el Optional sube tal cual: el controller decide 404 vs 200). */
  53:     public Optional<Project> buscarPorId(Long id) {
  54-         return projectRepository.findById(id);
  55-     }
  56- 
  58-      * Las tareas de un proyecto, con la derived query taskRepository.findByProjectId(projectId):
  59-      * el WHERE project_id = ? lo hace
  60-      * la BD (viajan solo las filas del proyecto). "no existe el proyecto" (404) lo decide el
  61:      * controller con buscarPorId; ESTE método, si el proyecto existe pero no tiene tareas, devuelve
  62-      * [] (-> 200 con []). No son lo mismo.
  63-      */
  64-     public List<Task> tareasDe(Long projectId) {
  86-      */
  87-     public Project reemplazar(Long id, ProjectRequest request) {
  88-         Project actual = projectRepository.findById(id)
  89:                 .orElseThrow(() -> new ProjectNotFoundException(id));
  90-         Project reemplazo = new Project(actual.getId(), request.name(), request.description(),
  91-                 actual.getOwnerId(), actual.getCreatedAt());
  92-         return projectRepository.save(reemplazo);
  100-      */
  101-     public void eliminar(Long id) {
  102-         projectRepository.findById(id)
  103:                 .orElseThrow(() -> new ProjectNotFoundException(id));
  104-         tareasDe(id).forEach(t -> taskRepository.deleteById(t.getId()));   // cascada manual (la FK obliga el orden)
  105-         projectRepository.deleteById(id);
  106-     }

service/TaskService.java (7 match(es)):
  128-     }
  129- 
  130-     /** Busca una tarea por id: delega en el repositorio y deja subir el Optional TAL CUAL. */
  131:     public Optional<Task> buscarPorId(Long id) {
  132-         return repository.findById(id);
  133-     }
  134- 

advice/GlobalExceptionHandler.java (2 match(es)):
  1- package com.taskflow.advice;
  2- 
  3- import com.taskflow.dto.ErrorResponse;
  4: import com.taskflow.exception.ProjectNotFoundException;
  5- import com.taskflow.exception.TaskNotFoundException;
  6- import com.taskflow.exception.TaskStateException;
  7- import com.taskflow.exception.TaskValidationException;
  42- public class GlobalExceptionHandler {
  43- 
  44-     /** 404 — recurso inexistente. Un solo handler para las dos excepciones de "no encontrado". */
  45:     @ExceptionHandler({TaskNotFoundException.class, ProjectNotFoundException.class})
  46-     public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex) {
  47-         return construir(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
  48-     }

exception/ProjectNotFoundException.java (3 match(es)):
  1- package com.taskflow.exception;
  2- 
  3- /**
  4:  * ProjectNotFoundException — se lanza cuando se busca un proyecto por id y NO existe. El
  5-  * GlobalExceptionHandler la mapea a 404, en el MISMO handler que TaskNotFoundException (un solo
  6-  * @ExceptionHandler con dos tipos).
  7-  *
  9-  * se encontró y sube sola hasta el advice. La usan ProjectService (GET/PUT/DELETE de un proyecto
  10-  * inexistente) y el cableo Task↔Project (POST /projects/{id}/tasks contra un proyecto que no existe).
  11-  */
  12: public class ProjectNotFoundException extends RuntimeException {
  13- 
  14-     private final Long id;
  15- 
  16:     public ProjectNotFoundException(Long id) {
  17-         super("No existe proyecto con id " + id + ".");
  18-         this.id = id;
  19-     }

dto/ErrorResponse.java (1 match(es)):
  15-  * Alternativa: Spring trae ProblemDetail (RFC 9457) como formato estándar del mundo real; este
  16-  * proyecto usa su propio ErrorResponse para que el advice quede escrito a mano, a la vista.
  17-  */
  18: public record ErrorResponse(
  19-         Instant timestamp,
  20-         int status,
  21-         String message,

controller/ProjectController.java (38 match(es)):
  4- import com.taskflow.dto.ProjectResponse;
  5- import com.taskflow.dto.ProjectSummaryResponse;
  6- import com.taskflow.dto.TaskResponse;
  7: import com.taskflow.exception.ProjectNotFoundException;
  8- import com.taskflow.mapper.ProjectMapper;
  9- import com.taskflow.mapper.TaskMapper;
  10- import com.taskflow.model.Project;
  39-  */
  40- @RestController
  41- @Tag(name = "Projects", description = "CRUD de proyectos y sus tareas. Borrar un proyecto arrastra sus tareas (cascada).")
  42: public class ProjectController {
  43- 
  44-     private final ProjectService projectService;
  45- 
  62-             description = "200 con el ProjectResponse; 404 uniforme si el id no existe.")
  63-     @GetMapping("/projects/{id}")
  64-     public ProjectResponse getProject(@PathVariable("id") Long id) {
  65:         Project proyecto = projectService.buscarPorId(id)
  66:                 .orElseThrow(() -> new ProjectNotFoundException(id));
  67-         return ProjectMapper.aResponse(proyecto);
  68-     }
  69- 
  78-     public List<TaskResponse> getTareasDeProyecto(
  79-             @PathVariable("id") Long id,
  80-             @RequestParam(name = "status", required = false) TaskStatus status) {   // status: opcional
  81:         projectService.buscarPorId(id)
  82:                 .orElseThrow(() -> new ProjectNotFoundException(id));
  83-         List<Task> tareas = projectService.tareasDe(id);
  84-         if (status != null) {                          // filtro opcional por estado
  85-             tareas = tareas.stream().filter(t -> t.getStatus() == status).toList();
  138-             description = "Tareas por estado (siempre TODO, IN_PROGRESS y DONE) y cuántas están vencidas. 404 si el proyecto no existe.")
  139-     @GetMapping("/projects/{id}/summary")
  140-     public ProjectSummaryResponse getResumen(@PathVariable("id") Long id) {
  141:         Project proyecto = projectService.buscarPorId(id)
  142:                 .orElseThrow(() -> new ProjectNotFoundException(id));
  143-         return projectService.resumen(proyecto);
  144-     }
  145- }

controller/TaskController.java (5 match(es)):
  3- import com.taskflow.dto.TaskRequest;
  4- import com.taskflow.dto.TaskResponse;
  5- import com.taskflow.dto.TaskStatusUpdateRequest;
  6: import com.taskflow.exception.ProjectNotFoundException;
  7- import com.taskflow.exception.TaskNotFoundException;
  8- import com.taskflow.exception.TaskValidationException;
  9- import com.taskflow.mapper.TaskMapper;
  93-             description = "200 con el TaskResponse; 404 uniforme si el id no existe.")
  94-     @GetMapping("/tasks/{id}")
  95-     public TaskResponse getTaskPorId(@PathVariable("id") Long id) {
  96:         Task task = taskService.buscarPorId(id)
  97-                 .orElseThrow(() -> new TaskNotFoundException(id));
  98-         return TaskMapper.aResponse(task);
  99-     }
  101-     /**
  102-      * POST /projects/{projectId}/tasks — crea una tarea bajo un proyecto. 201 + header Location
  103-      * apuntando a donde el recurso SE LEE (/tasks/{id}), no a la URL de creación. @Valid dispara Bean
  104:      * Validation (400 si falla). Cableo: si el proyecto no existe -> 404 (ProjectNotFoundException).
  105-      */
  106-     @Operation(summary = "Crea una tarea dentro de un proyecto",
  107-             description = "El proyecto debe existir (404 si no). La tarea nace en estado TODO.")
  109-     public ResponseEntity<TaskResponse> createTask(@PathVariable("projectId") Long projectId,
  110-                                                    @Valid @RequestBody TaskRequest request)
  111-             throws TaskValidationException {
  112:         projectService.buscarPorId(projectId)
  113:                 .orElseThrow(() -> new ProjectNotFoundException(projectId));
  114-         Task creada = taskService.crear(request, projectId);
  115-         URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
  116-                 .path("/tasks/{id}")

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>12s</sub>

### `glob`

**/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow**

`"**/*Project*" in src/main/java/com/taskflow`

<details>
<summary>11 matches</summary>

```
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/service/ProjectService.java
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/security/ProjectSecurity.java
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/repository/ProjectRepository.java
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/model/Project.java
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/mapper/ProjectMapper.java
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/exception/ProjectNotFoundException.java
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/dto/ProjectSummaryResponse.java
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/dto/ProjectResponse.java
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/dto/ProjectRequest.java
/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/controller/ProjectController.java

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>18s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/service/ProjectService.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/service/ProjectService.java (lines 105-122)`

<details>
<summary>18 lines</summary>

```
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
}

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>18s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/controller/ProjectController.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/main/java/com/taskflow/controller/ProjectController.java (lines 134-145)`

<details>
<summary>12 lines</summary>

```
    }

    /** GET /projects/{id}/summary — 200 con el resumen; 404 uniforme si el proyecto no existe. */
    @Operation(summary = "Resumen de un proyecto",
            description = "Tareas por estado (siempre TODO, IN_PROGRESS y DONE) y cuántas están vencidas. 404 si el proyecto no existe.")
    @GetMapping("/projects/{id}/summary")
    public ProjectSummaryResponse getResumen(@PathVariable("id") Long id) {
        Project proyecto = projectService.buscarPorId(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        return projectService.resumen(proyecto);
    }
}

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>18s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java (lines 20-75)`

<details>
<summary>38 lines</summary>

```
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Slice web de GET /projects/{id}/summary: solo el contrato HTTP. */
@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)   // la seguridad no se prueba en el slice; el 401 de esta ruta lo comprueba verificar.ps1
class ProjectSummaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void getResumen_existente_devuelve200ConCadaCampo() throws Exception {
        when(projectService.buscarPorId(2L)).thenReturn(Optional.of(new Project(2L, "App Móvil", "d", 2L, null)));
        when(projectService.resumen(any(Project.class))).thenReturn(new ProjectSummaryResponse(2L, "App Móvil", 4,
                Map.of(TaskStatus.TODO, 1L, TaskStatus.IN_PROGRESS, 2L, TaskStatus.DONE, 1L), 1));

        mockMvc.perform(get("/projects/2/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(2))
                .andExpect(jsonPath("$.projectName").value("App Móvil"))
                .andExpect(jsonPath("$.totalTasks").value(4))
                .andExpect(jsonPath("$.byStatus.TODO").value(1))
                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(2))
                .andExpect(jsonPath("$.byStatus.DONE").value(1))
                .andExpect(jsonPath("$.overdue").value(1));
    }

    @Test
    void getResumen_proyectoInexistente_devuelve404() throws Exception {
        when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projects/99/summary"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>18s</sub>

### `view`

**view the file at /home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java.**

`/home/gordolap/taskflow-copilot-oscarmariles/src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java (lines 25-70)`

<details>
<summary>36 lines</summary>

```

/** Unit de ProjectService.resumen: sin Spring, tareas reales. */
@ExtendWith(MockitoExtension.class)
class ProjectSummaryServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService service;

    private final Project appMovil = new Project(2L, "App Móvil", "d", 2L, null);

    @Test
    void resumen_cuentaPorEstadoYVencidas() throws TaskValidationException {
        LocalDate ayer = LocalDate.now().minusDays(1);
        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
                tarea(6L, TaskStatus.TODO, LocalDate.now().plusDays(10)),
                tarea(7L, TaskStatus.IN_PROGRESS, ayer),          // vencida
                tarea(8L, TaskStatus.DONE, ayer.minusDays(4)),    // fecha pasada pero DONE: NO vence
                tarea(9L, TaskStatus.IN_PROGRESS, null)));        // sin fecha: NO vence

        // Contado a mano: TODO 1, IN_PROGRESS 2, DONE 1; vencida solo la 7 (igual que el proyecto 2 de la semilla)
        assertEquals(new ProjectSummaryResponse(2L, "App Móvil", 4,
                        Map.of(TaskStatus.TODO, 1L, TaskStatus.IN_PROGRESS, 2L, TaskStatus.DONE, 1L), 1),
                service.resumen(appMovil));
    }

    @Test
    void resumen_proyectoSinTareas_todoEnCeroYLasTresClaves() {
        Project legacy = new Project(3L, "Migración Legacy", "d", 1L, null);
        when(taskRepository.findByProjectId(3L)).thenReturn(List.of());

        assertEquals(new ProjectSummaryResponse(3L, "Migración Legacy", 0,
                        Map.of(TaskStatus.TODO, 0L, TaskStatus.IN_PROGRESS, 0L, TaskStatus.DONE, 0L), 0),
                service.resumen(legacy));
    }

    private Task tarea(Long id, TaskStatus estado, LocalDate fecha) throws TaskValidationException {
        return new Task(id, "Tarea " + id, "d", estado, Priority.MED, 2L, 1L, fecha);

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>21s</sub>

### `glob`

**/home/gordolap/taskflow-copilot-oscarmariles**

`"**/*verificar*"`

```
/home/gordolap/taskflow-copilot-oscarmariles/.github/skills/verificar-taskflow/verificar.ps1
/home/gordolap/taskflow-copilot-oscarmariles/evidencia/dia4/verificar-sesion.md
/home/gordolap/taskflow-copilot-oscarmariles/evidencia/dia4/verificar.txt

[cost: 1% used · $0.30 left]
```


---

<sub>21s</sub>

### `rg`

**/home/gordolap/taskflow-copilot-oscarmariles**

`"projects/.*/summary|summary|401" in *.{ps1,sh,md,txt}`

```
[grep content: 220 matches across 21 file(s) under /home/gordolap/taskflow-copilot-oscarmariles; delimited groups]

evidenciadia4evision.md (72 match(es)):
  15: Revisa evidencia/dia4/summary.diff contra la especificación specs/summary.md.
  26: <summary>Arguments</summary>
  49: **view the file at /home/gordolap/taskflow-copilot-oscarmariles/evidencia/dia4/summary.diff.**
  51: `/home/gordolap/taskflow-copilot-oscarmariles/evidencia/dia4/summary.diff`
  64: **view the file at /home/gordolap/taskflow-copilot-oscarmariles/specs/summary.md.**
  66: `/home/gordolap/taskflow-copilot-oscarmariles/specs/summary.md`
  69: <summary>53 lines</summary>
  74: Un endpoint nuevo, `GET /projects/{id}/summary`, que resume un proyecto: **cuántas tareas tiene en
  105: 4. **Sin token** responde **401**, como todo lo que no es público.
  112: | `GET /projects/1/summary` | 5 | `TODO` 3 · `IN_PROGRESS` 1 · `DONE` 1 | 0 (la tarea 2 tiene fecha pasada, pero está `DONE`) |
  113: | `GET /projects/2/summary` | 4 | `TODO` 1 · `IN_PROGRESS` 2 · `DONE` 1 | 1 (la tarea 7) |
  114: | `GET /projects/3/summary` | 0 | `TODO` 0 · `IN_PROGRESS` 0 · `DONE` 0 | 0 |
  115: | `GET /projects/99/summary` | — | — | 404 |
  133: - [ ] `GET /projects/2/summary` con el token de `ana` devuelve el JSON del ejemplo.
  134: - [ ] `GET /projects/3/summary` devuelve ceros en los cinco números.
  135: - [ ] `GET /projects/99/summary` devuelve 404.
  156: <summary>17 matches</summary>
  188: **\*\*/summary.diff**
  190: `"**/summary.diff"`
  228: <summary>111 lines</summary>
  372: <summary>17 lines</summary>
  382:  * ProjectSummaryResponse — contrato de salida de GET /projects/{id}/summary.
  432: <summary>59 lines</summary>
  526: <summary>54 lines</summary>
  553: /** Slice web de GET /projects/{id}/summary: solo el contrato HTTP. */
  555: @AutoConfigureMockMvc(addFilters = false)   // la seguridad no se prueba en el slice; el 401 de esta ruta lo comprueba verificar.ps1
  573:         mockMvc.perform(get("/projects/2/summary"))
  588:         mockMvc.perform(get("/projects/99/summary"))
  607: **summary|resumen**
  609: `"summary|resumen" (src/main/java/com/taskflow/controller, src/main/java/com/taskflow/mapper, src/main/java/com/taskflow/model)`
  612: <summary>28 matches</summary>
  617: mapper/ProjectMapper.java:29:     /** Proyecto + conteos ya calculados por el service -> DTO de salida de GET /projects/{id}/summary. */
  620:   51:     @Operation(summary = "Lista todos los proyectos",
  621:   61:     @Operation(summary = "Obtiene un proyecto por id",
  622:   75:     @Operation(summary = "Lista las tareas de un proyecto",
  623:   95:     @Operation(summary = "Crea un proyecto",
  624:   109:     @Operation(summary = "Reemplaza un proyecto",
  625:   127:     @Operation(summary = "Borra un proyecto y sus tareas",
  626:   136:     /** GET /projects/{id}/summary — 200 con el resumen; 404 uniforme si el proyecto no existe. */
  627:   137:     @Operation(summary = "Resumen de un proyecto",
  628:   139:     @GetMapping("/projects/{id}/summary")
  631: controller/InfoController.java:36:     @Operation(summary = "Nombre y versión del servicio",
  634:   58:     @Operation(summary = "Lista tareas",
  635:   76:     @Operation(summary = "Lista las tareas vencidas",
  636:   84:     @Operation(summary = "Lista las tareas sin responsable",
  637:   92:     @Operation(summary = "Obtiene una tarea por id",
  638:   106:     @Operation(summary = "Crea una tarea dentro de un proyecto",
  639:   123:     @Operation(summary = "Reemplaza una tarea por completo",
  640:   134:     @Operation(summary = "Borra una tarea",
  641:   146:     @Operation(summary = "Cambia el estado de una tarea",
  644:   45:     @Operation(summary = "Registra un usuario",
  645:   55:     @Operation(summary = "Autentica y devuelve un JWT",
  646:   66:     @Operation(summary = "Datos del usuario autenticado",
  665: <summary>16 lines</summary>
  675: [OK]    GET /projects/1/summary
  676: [OK]    GET /projects/2/summary
  677: [OK]    GET /projects/3/summary
  678: [OK]    GET /projects/99/summary responde 404
  679: [OK]    GET /projects/1/summary sin token responde 401
  727: <summary>Arguments</summary>
  763: <summary>17 lines</summary>
  773: [OK]    GET /projects/1/summary
  774: [OK]    GET /projects/2/summary
  775: [OK]    GET /projects/3/summary
  776: [OK]    GET /projects/99/summary responde 404
  777: [OK]    GET /projects/1/summary sin token responde 401
  797: [OK]    GET /projects/1/summary
  798: [OK]    GET /projects/2/summary
  799: [OK]    GET /projects/3/summary
  800: [OK]    GET /projects/99/summary responde 404
  801: [OK]    GET /projects/1/summary sin token responde 401
  822: | 1 | Bloquea | `evidencia/dia4/summary.diff` | Alcance y tests existentes | El archivo no está en el repositorio; no puedo revisar el diff ni verificar qué archivos cambió o si modificó tests existentes. | Incluir el diff para poder completar la revisión. |

evidenciadia4erificar-sesion.md (7 match(es)):
  26: <summary>Arguments</summary>
  62: <summary>17 lines</summary>
  72: [OK]    GET /projects/1/summary
  73: [OK]    GET /projects/2/summary
  74: [OK]    GET /projects/3/summary
  75: [OK]    GET /projects/99/summary responde 404
  76: [OK]    GET /projects/1/summary sin token responde 401

evidenciadia4summary-sesion.md (47 match(es)):
  15: /crear-endpoint-taskflow Implementa la especificación de specs/summary.md.
  26: <summary>Arguments</summary>
  57: **view the file at /home/gordolap/taskflow-copilot-oscarmariles/specs/summary.md.**
  59: `/home/gordolap/taskflow-copilot-oscarmariles/specs/summary.md`
  62: <summary>53 lines</summary>
  67: Un endpoint nuevo, `GET /projects/{id}/summary`, que resume un proyecto: **cuántas tareas tiene en
  98: 4. **Sin token** responde **401**, como todo lo que no es público.
  105: | `GET /projects/1/summary` | 5 | `TODO` 3 · `IN_PROGRESS` 1 · `DONE` 1 | 0 (la tarea 2 tiene fecha pasada, pero está `DONE`) |
  106: | `GET /projects/2/summary` | 4 | `TODO` 1 · `IN_PROGRESS` 2 · `DONE` 1 | 1 (la tarea 7) |
  107: | `GET /projects/3/summary` | 0 | `TODO` 0 · `IN_PROGRESS` 0 · `DONE` 0 | 0 |
  108: | `GET /projects/99/summary` | — | — | 404 |
  126: - [ ] `GET /projects/2/summary` con el token de `ana` devuelve el JSON del ejemplo.
  127: - [ ] `GET /projects/3/summary` devuelve ceros en los cinco números.
  128: - [ ] `GET /projects/99/summary` devuelve 404.
  149: <summary>168 lines</summary>
  217:     @Operation(summary = "Carga de un proyecto",
  386: ?? evidenciadia4summary-sesion.md
  404: <summary>134 lines</summary>
  457:     @Operation(summary = "Lista todos los proyectos",
  467:     @Operation(summary = "Obtiene un proyecto por id",
  481:     @Operation(summary = "Lista las tareas de un proyecto",
  501:     @Operation(summary = "Crea un proyecto",
  515:     @Operation(summary = "Reemplaza un proyecto",
  530:      * es owner -> 403 (la API SÍ sabe quién es, por eso 403 y no 401). Proyecto inexistente ->
  533:     @Operation(summary = "Borra un proyecto y sus tareas",
  542:     /** GET /projects/{id}/summary — 200 con el resumen; 404 uniforme si el proyecto no existe. */
  543:     @Operation(summary = "Resumen de un proyecto",
  545:     @GetMapping("/projects/{id}/summary")
  571: <summary>111 lines</summary>
  715: <summary>29 lines</summary>
  746:     /** Proyecto + conteos ya calculados por el service -> DTO de salida de GET /projects/{id}/summary. */
  771: <summary>117 lines</summary>
  876:      * 401 — credenciales inválidas en el login. El AuthenticationManager lanza
  921: <summary>8 matches</summary>
  949: <summary>226 lines</summary>
  1235: <summary>20 lines</summary>
  1288: <summary>17 lines</summary>
  1298:  * ProjectSummaryResponse — contrato de salida de GET /projects/{id}/summary.
  1329: <summary>59 lines</summary>
  1423: <summary>54 lines</summary>
  1450: /** Slice web de GET /projects/{id}/summary: solo el contrato HTTP. */
  1452: @AutoConfigureMockMvc(addFilters = false)   // la seguridad no se prueba en el slice; el 401 de esta ruta lo comprueba verificar.ps1
  1470:         mockMvc.perform(get("/projects/2/summary"))
  1485:         mockMvc.perform(get("/projects/99/summary"))
  1509: ?? evidenciadia4summary-sesion.md
  1527: <summary>7 lines</summary>
  1550: La especificación ya estaba implementada: `GET /projects/{id}/summary`, el DTO, el mapper y las pruebas unitarias y slice existentes cubren el resumen, los estados en cero, las tareas vencidas y el 404. **No modifiqué ni creé archivos**; dejé intacto `evidenciadia4summary-sesion.md`, que ya estaba sin seguimiento.

issues/summary.md (9 match(es)):
  3: Un endpoint nuevo, `GET /projects/{id}/summary`, que resume un proyecto: **cuántas tareas tiene en
  34: 4. **Sin token** responde **401**, como todo lo que no es público.
  41: | `GET /projects/1/summary` | 5 | `TODO` 3 · `IN_PROGRESS` 1 · `DONE` 1 | 0 (la tarea 2 tiene fecha pasada, pero está `DONE`) |
  42: | `GET /projects/2/summary` | 4 | `TODO` 1 · `IN_PROGRESS` 2 · `DONE` 1 | 1 (la tarea 7) |
  43: | `GET /projects/3/summary` | 0 | `TODO` 0 · `IN_PROGRESS` 0 · `DONE` 0 | 0 |
  44: | `GET /projects/99/summary` | — | — | 404 |
  62: - [ ] `GET /projects/2/summary` con el token de `ana` devuelve el JSON del ejemplo.
  63: - [ ] `GET /projects/3/summary` devuelve ceros en los cinco números.
  64: - [ ] `GET /projects/99/summary` devuelve 404.

.github/agents/revisor.agent.md (2 match(es)):
  16: `evidencia/dia4/summary.diff`) y, si existe, la especificación que implementa (un archivo de
  28: 4. **Contrato.** Compara nombre y tipo de cada campo del JSON, los códigos HTTP (200, 404, 401) y la

.github/skills/verificar-taskflow/SKILL.md (4 match(es)):
  3: description: Verifica TaskFlow API de punta a punta con la app arrancada de verdad - empaqueta, arranca con el perfil h2 en segundo plano, hace login y comprueba GET /tasks/overdue, GET /tasks/unassigned y GET /projects/{id}/summary contra los datos de la semilla, y apaga la app al final. Úsala cuando pidan verificar, probar contra la app corriendo, hacer un smoke test o comprobar que los endpoints responden lo esperado antes de un PR.
  36: | `/projects/{id}/summary` con `HTTP 404` en los proyectos 1, 2 y 3 | el endpoint no existe todavía (la ruta no está mapeada) |
  37: | `/projects/{id}/summary` con `HTTP 200` y números distintos, o `projectNameOk=False` | la lógica del conteo, el nombre del proyecto o los nombres de los campos no son los de la especificación |
  38: | `sin token responde 401` con otro código | se tocó `SecurityConfig` |

.github/skills/verificar-taskflow/verificar.ps1 (10 match(es)):
  60:     summary1   = 'projectId=1 totalTasks=5 TODO=3 IN_PROGRESS=1 DONE=1 overdue=0'
  61:     summary2   = 'projectId=2 totalTasks=4 TODO=1 IN_PROGRESS=2 DONE=1 overdue=1'
  62:     summary3   = 'projectId=3 totalTasks=0 TODO=0 IN_PROGRESS=0 DONE=0 overdue=0'
  157:         #    (un CommandLineRunner): /info ya responde pero ana todavía no existe y el login da 401.
  181:             $r = Pedir "/projects/$id/summary" $auth
  184:             Informar "GET /projects/$id/summary" "HTTP $($r.Codigo) $texto" "HTTP 200 $($esperado["summary$id"]) projectNameOk=True"
  187:         $r = Pedir '/projects/99/summary' $auth
  188:         Informar 'GET /projects/99/summary responde 404' "HTTP $($r.Codigo)" 'HTTP 404'
  190:         $r = Pedir '/projects/1/summary'
  191:         Informar 'GET /projects/1/summary sin token responde 401' "HTTP $($r.Codigo)" 'HTTP 401'

.github/skills/crear-endpoint-taskflow/plantillas.md:66:     @Operation(summary = "Carga de un proyecto",

.github/skills/crear-endpoint-taskflow/SKILL.md:34: | 4 | Controller | el controller del recurso | ruta **sin** `/api` (`/projects/{id}/...`), `@PathVariable("id")` con el nombre escrito, `@Operation(summary, description)` en español, `@Valid` en cada `@RequestBody`, devuelve el DTO (nunca la entidad). El 404 se resuelve **como en la ruta vecina** `GET /projects/{id}/tasks`: `projectService.buscarPorId(id).orElseThrow(() -> new ProjectNotFoundException(id))`; el `GlobalExceptionHandler` lo convierte en 404 |

.github/copilot-instructions.md:38:   existe, 422 estado inválido, 409 usuario duplicado, 401 sin token o login fallido, 403 sin permiso.

docs/ARQUITECTURA.md (3 match(es)):
  54:    petición. Sin credenciales válidas, la petición protegida termina con `401`.
  119: válido da `401`; un usuario autenticado sin permiso da `403`. Además de las reglas
  143:   `SecurityRulesTest` verifica acceso con JWT y respuestas `401`/`403`

evidencia/dia4/verificar-sesion.md (12 match(es)):
  26: <summary>Arguments</summary>
  62: <summary>17 lines</summary>
  72: [OK]    GET /projects/1/summary
  73: [OK]    GET /projects/2/summary
  74: [OK]    GET /projects/3/summary
  75: [OK]    GET /projects/99/summary responde 404
  76: [OK]    GET /projects/1/summary sin token responde 401
  96: [OK]    GET /projects/1/summary
  97: [OK]    GET /projects/2/summary
  98: [OK]    GET /projects/3/summary
  99: [OK]    GET /projects/99/summary responde 404
  100: [OK]    GET /projects/1/summary sin token responde 401

evidencia/dia4/verificar.txt (5 match(es)):
  8: [OK]    GET /projects/1/summary
  9: [OK]    GET /projects/2/summary
  10: [OK]    GET /projects/3/summary
  11: [OK]    GET /projects/99/summary responde 404
  12: [OK]    GET /projects/1/summary sin token responde 401

evidencia/dia3/playwright.md (24 match(es)):
  48: <summary>Arguments</summary>
  72: <summary>Arguments</summary>
  122: <summary>Arguments</summary>
  164: <summary>Arguments</summary>
  206: <summary>Arguments</summary>
  217: <summary>12 lines</summary>
  254: <summary>Arguments</summary>
  293: <summary>Arguments</summary>
  304: <summary>9 lines</summary>
  328: <summary>Arguments</summary>
  339: <summary>11 lines</summary>
  367: <summary>Arguments</summary>
  378: <summary>9 lines</summary>
  402: <summary>Arguments</summary>
  413: <summary>9 lines</summary>
  437: <summary>Arguments</summary>
  469: <summary>Arguments</summary>
  483: <summary>9 lines</summary>
  507: <summary>Arguments</summary>
  518: <summary>9 lines</summary>
  542: <summary>Arguments</summary>
  553: <summary>11 lines</summary>
  579: <summary>Arguments</summary>
  588: <summary>6 lines</summary>

evidencia/dia3/integrador.md (4 match(es)):
  34: <summary>Arguments</summary>
  54: <summary>Arguments</summary>
  74: <summary>Arguments</summary>
  102: <summary>Arguments</summary>

evidencia/dia2/comprobacion.txt:3: sin token:  401

README.md (5 match(es)):
  62: | Nadie entra sin identificarse | Filtro JWT | `401` |
  65: Ojo a la distinción **401 vs 403**: sin token es `401` («no sé quién eres»); con token válido
  68: `accessDeniedHandler` — con uno solo, todo cae en `401` y la diferencia se pierde.
  166: tranquila y todo login devuelve `401` sin decir por qué. El `.gitattributes` de esta carpeta
  212:   `anyRequest().authenticated()`, hasta el CSS respondería `401`.

specs/summary.md (9 match(es)):
  3: Un endpoint nuevo, `GET /projects/{id}/summary`, que resume un proyecto: **cuántas tareas tiene en
  34: 4. **Sin token** responde **401**, como todo lo que no es público.
  41: | `GET /projects/1/summary` | 5 | `TODO` 3 · `IN_PROGRESS` 1 · `DONE` 1 | 0 (la tarea 2 tiene fecha pasada, pero está `DONE`) |
  42: | `GET /projects/2/summary` | 4 | `TODO` 1 · `IN_PROGRESS` 2 · `DONE` 1 | 1 (la tarea 7) |
  43: | `GET /projects/3/summary` | 0 | `TODO` 0 · `IN_PROGRESS` 0 · `DONE` 0 | 0 |
  44: | `GET /projects/99/summary` | — | — | 404 |
  62: - [ ] `GET /projects/2/summary` con el token de `ana` devuelve el JSON del ejemplo.
  63: - [ ] `GET /projects/3/summary` devuelve ceros en los cinco números.
  64: - [ ] `GET /projects/99/summary` devuelve 404.

specs/unassigned.md:16: 5. Seguridad: igual que el resto de `/tasks` (sin token → `401`). No cambies `SecurityConfig`.

specs/overdue.md:16: 4. Seguridad: igual que el resto de `/tasks` (sin token → `401`). No cambies `SecurityConfig`.

evidencia/dia1/verificador.txt:97:   `-Ddocker.tests=true` (l. 156), `*IT.java` (l. 155), `/auth/**` (l. 106), `201 Created` (l. 77), `400` (l. 60), `401` (l. 54), `403` (l. 119), `404` (l. 64), `422` (l. 97), `ADMIN` (l. 121), `advice` (l. 40), `Authorization: Bearer <token>` (l. 51), `config` (l. 35), `controller` (l. 12), `DONE` (l. 95), `dto` (l. 29), `exception` (l. 40), `id` (l. 73), `IDENTITY` (l. 73), `integration` (l. 142), `mapper` (l. 33), `model` (l. 22), `mvn -q test` (l. 158), `project_id` (l. 74), `repository` (l. 19), `security` (l. 35), `service` (l. 16), `slice` (l. 135), `STATELESS` (l. 103), `status` (l. 58), `tasks` (l. 73), `TODO` (l. 59), `unit` (l. 129)

[cost: 1% used · $0.30 left]
```


---

<sub>32s</sub>

### Copilot

| # | Gravedad | Archivo:línea | Punto de la checklist | Qué pasa | Qué harías |
|---|---|---|---|---|---|
| 1 | Bloquea | `evidencia/dia4/summary.diff` | Alcance y tests existentes | El archivo no está disponible en esa ruta; no puedo comprobar qué cambió ni si modificó tests existentes. En el código actual, el servicio reutiliza `Task.estaVencida()`, y la ruta y los campos coinciden con la especificación. | Proporcionar el diff para completar la revisión. |

**Casos sin test:** No se ve una prueba de que un usuario autenticado que no sea dueño pueda consultar el resumen. El slice omite los filtros de seguridad; el script de verificación sí comprueba que la ruta sin token responda 401.

Veredicto: CAMBIOS PEDIDOS

---

<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>
