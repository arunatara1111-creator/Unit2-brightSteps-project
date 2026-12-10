import { apiRequest } from "./api";

// GET tasks for a specific child
export async function getTasks(childId) {

    const tasks = await apiRequest(
        `/tasks/child/${childId}`
    );

    return tasks.map(task => ({
        ...task,
        label: task.taskName
    }));
}

// POST - Add task
export function createTask(childId, task) {
    return apiRequest(`/tasks/child/${childId}`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(task)
    });
}


// PUT - UPDATE an existing task
export function updateTask(taskId, task) {
    return apiRequest(`/tasks/${taskId}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(task)
    });
}

// DELETE a task
export function deleteTask(taskId) {
    return apiRequest(`/tasks/${taskId}`, {
        method: "DELETE"
    });
}