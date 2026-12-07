# Arquitectura de TaskFlow

TaskFlow es una API REST con Spring Boot organizada en capas. El paquete raíz es
`com.taskflow`; el punto de entrada está en
`src/main/java/com/taskflow/TaskflowApiApplication.java`. Las dependencias siguen
el recorrido habitual de una petición: controlador → servicio → repositorio → base
de datos. El dominio se representa mediante entidades y concentra las reglas que
deben cumplirse independientemente de cómo se invoque la API.

## Capas y paquetes

- **`controller`**: adaptadores HTTP. Reciben rutas, parámetros y cuerpos JSON;
  validan los DTO de entrada, delegan el trabajo y construyen las respuestas HTTP.
  Por ejemplo, `TaskController` está en
  `src/main/java/com/taskflow/controller/TaskController.java`.
- **`service`**: casos de uso y coordinación entre colaboradores. `TaskService`
  está en `src/main/java/com/taskflow/service/TaskService.java` y
  `ProjectService` en `src/main/java/com/taskflow/service/ProjectService.java`.
- **`repository`**: contratos de persistencia basados en Spring Data JPA. Sus
  interfaces generan las operaciones y consultas; por ejemplo, `TaskRepository`
  está en `src/main/java/com/taskflow/repository/TaskRepository.java`.
- **`model`**: entidades JPA y tipos del dominio. `Task` está en
  `src/main/java/com/taskflow/model/Task.java`; junto a ella están `Project`
  (`src/main/java/com/taskflow/model/Project.java`), `User`
  (`src/main/java/com/taskflow/model/User.java`) y los enums `TaskStatus`
  (`src/main/java/com/taskflow/model/TaskStatus.java`), `Priority`
  (`src/main/java/com/taskflow/model/Priority.java`) y `Role`
  (`src/main/java/com/taskflow/model/Role.java`).
- **`dto`**: contratos de entrada y salida de la API. `TaskRequest` y
  `TaskResponse` están en `src/main/java/com/taskflow/dto/TaskRequest.java` y
  `src/main/java/com/taskflow/dto/TaskResponse.java`. Los controladores exponen
  DTOs, no entidades.
- **`mapper`**: conversión manual entre DTOs y modelos. `TaskMapper` está en
  `src/main/java/com/taskflow/mapper/TaskMapper.java`.
- **`security`** y **`config`**: autenticación/autorización y configuración de
  Spring. Incluyen `JwtAuthenticationFilter`,
  `src/main/java/com/taskflow/security/JwtAuthenticationFilter.java`,
  `JwtService` (`src/main/java/com/taskflow/security/JwtService.java`), y
  `SecurityConfig` (`src/main/java/com/taskflow/config/SecurityConfig.java`).
- **`exception`** y **`advice`**: excepciones del dominio y su traducción a
  respuestas HTTP. `GlobalExceptionHandler` está en
  `src/main/java/com/taskflow/advice/GlobalExceptionHandler.java`.

La interfaz web estática se sirve desde `src/main/resources/static/`. La
configuración de dependencias, perfiles Maven y tests está en `pom.xml`.

## Recorrido de `POST /projects/{projectId}/tasks`

1. **Seguridad de la petición.** La ruta no está entre las públicas: la cadena de
   seguridad exige autenticación. Antes de que Spring MVC invoque el controlador,
   `JwtAuthenticationFilter` busca `Authorization: Bearer <token>`. Si hay token,
   `JwtService` verifica firma y vigencia; después el filtro carga al usuario con
   `JpaUserDetailsService` y establece la autenticación para el resto de la
   petición. Sin credenciales válidas, la petición protegida termina con `401`.
2. **Entrada HTTP y validación.** Spring dirige la ruta a
   `TaskController.createTask`. `@Valid` valida el JSON contra `TaskRequest`:
   título obligatorio de 3 a 120 caracteres y prioridad obligatoria. El cuerpo no
   acepta `projectId` ni `status`: el proyecto viene de la ruta y la tarea nace en
   `TODO`. Si la forma del JSON no pasa validación, `GlobalExceptionHandler`
   responde `400`.
3. **Comprobación del proyecto.** El controlador llama a
   `ProjectService.buscarPorId(projectId)`, que consulta `ProjectRepository`.
   Si no existe, el controlador lanza `ProjectNotFoundException` y el advice
   responde `404`. La comprobación ocurre antes de crear la tarea.
4. **Creación del modelo.** El controlador delega en
   `TaskService.crear(request, projectId)`. El servicio llama a
   `TaskMapper.aEntidadNueva`, que pasa los campos permitidos y el ID de la ruta a
   `Task.crear`. La fábrica aplica las reglas de creación: valida el título y el
   proyecto, rechaza una fecha límite anterior al día actual y fija `status` en
   `TODO`. Una infracción de estas reglas llega al advice como `400`.
5. **Persistencia.** `TaskService` entrega la entidad a
   `TaskRepository.save`. Spring Data JPA y Hibernate la insertan en la tabla
   `tasks`; el `id` se genera en la base de datos (`IDENTITY`). En `Task`,
   `projectId` corresponde a la columna `project_id`; la asociación a `Project`
   permite navegación, pero no es la que escribe esa columna.
6. **Respuesta.** El servicio devuelve la entidad persistida. El controlador la
   convierte con `TaskMapper.aResponse` a `TaskResponse` y responde `201 Created`,
   con `Location` apuntando a `/tasks/{id}` y el DTO en el cuerpo.

En forma compacta:

`TaskController` → `ProjectService`/`ProjectRepository` (verificación) →
`TaskService` → `TaskMapper` → `Task.crear` → `TaskRepository.save` →
JPA/Hibernate y base de datos → `TaskResponse`.

## Reglas de negocio

Las reglas propias de una tarea viven principalmente en `Task`, no en los
controladores. La fábrica `Task.crear` establece el estado inicial y rechaza una
fecha límite pasada; el constructor de rehidratación valida invariantes como el
título y el proyecto, pero permite leer tareas que vencieron después de crearse.
`Task.estaVencida()` también define cuándo una tarea cuenta como vencida.

La transición de estado está encapsulada en `Task.setStatus`: no permite pasar a
`DONE` si la tarea no tiene responsable. `TaskService.cambiarStatus` coordina la
lectura y persistencia, y traduce esa infracción a `TaskStateException`; el advice
la presenta como `422`. En cambio, los errores de validación de creación o edición
se presentan como `400`. Los controladores se ocupan del protocolo HTTP y los
servicios coordinan operaciones; ninguno debería duplicar estas reglas del modelo.

## Seguridad con JWT

`SecurityConfig` declara una cadena sin estado (`STATELESS`) e instala
`JwtAuthenticationFilter` antes del filtro de autenticación de usuario y
contraseña. La mayoría de las rutas exige autenticación; login y registro bajo
`/auth/**`, `/info`, Swagger, la consola H2 y ciertos recursos estáticos son
públicos. Las contraseñas se guardan con BCrypt.

Para iniciar sesión, `AuthService` delega la verificación de credenciales al
`AuthenticationManager`; `JpaUserDetailsService` obtiene usuario y rol desde la
base de datos y el codificador BCrypt comprueba la contraseña. Si el login es
correcto, `JwtService` firma un token con el username como sujeto y una fecha de
expiración. En cada petición autenticada, el filtro verifica el token y vuelve a
cargar las autoridades del usuario desde la base de datos. El claim de rol del
token es informativo: las autoridades cargadas son las que emplea Spring Security
para autorizar.

La autenticación y autorización se distinguen en la respuesta: falta un token
válido da `401`; un usuario autenticado sin permiso da `403`. Además de las reglas
generales por ruta, `ProjectController` aplica `@PreAuthorize` al borrado de
proyectos: permite a un `ADMIN` o al propietario, mediante la comprobación de
`ProjectSecurity`, definido en
`src/main/java/com/taskflow/security/ProjectSecurity.java`.

## Organización de los tests

Los tests están en `src/test/java/com/taskflow/`, agrupados según el alcance:

- **`unit`**: JUnit y Mockito sin levantar Spring. `TaskServiceTest` comprueba la
  coordinación del servicio con el repositorio simulado
  (`src/test/java/com/taskflow/unit/TaskServiceTest.java`);
  `TaskValidationTest` comprueba directamente las reglas de `Task`
  (`src/test/java/com/taskflow/unit/TaskValidationTest.java`). También está
  `ReportServiceTest` (`src/test/java/com/taskflow/unit/ReportServiceTest.java`).
- **`slice`**: pruebas de una parte acotada del contexto. `TaskControllerTest` usa
  `@WebMvcTest` y `MockMvc` para rutas, validación y respuestas HTTP, con servicios
  simulados (`src/test/java/com/taskflow/slice/TaskControllerTest.java`).
  `ProjectControllerTest` cubre el controlador de proyectos
  (`src/test/java/com/taskflow/slice/ProjectControllerTest.java`) y
  `TaskRepositoryTest` usa `@DataJpaTest` con H2 en memoria para consultas y
  mapeo JPA (`src/test/java/com/taskflow/slice/TaskRepositoryTest.java`).
- **`integration`**: pruebas con el contexto completo o componentes reales.
  `SecurityRulesTest` verifica acceso con JWT y respuestas `401`/`403`
  (`src/test/java/com/taskflow/integration/SecurityRulesTest.java`);
  `FlujoCompletoE2ETest` recorre registro, login, creación y consulta
  (`src/test/java/com/taskflow/integration/FlujoCompletoE2ETest.java`); y
  `AuthControllerTest`, `InfoControllerTest` y `TaskflowApiApplicationTests`
  cubren sus respectivos endpoints y el arranque, en
  `src/test/java/com/taskflow/integration/AuthControllerTest.java`,
  `src/test/java/com/taskflow/integration/InfoControllerTest.java` y
  `src/test/java/com/taskflow/integration/TaskflowApiApplicationTests.java`.
- **PostgreSQL opcional**: `TaskRepositoryPostgresIT` repite comprobaciones JPA
  contra PostgreSQL con Testcontainers
  (`src/test/java/com/taskflow/integration/TaskRepositoryPostgresIT.java`). El
  patrón `*IT.java` no forma parte de la ejecución Maven normal: requiere Docker y la propiedad
  `-Ddocker.tests=true`.

La suite habitual se ejecuta con `mvn -q test`; no requiere Docker.
Las fechas límite se validan en `Task` (`src/main/java/com/taskflow/model/Task.java`).
