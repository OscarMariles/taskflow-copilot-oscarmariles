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
