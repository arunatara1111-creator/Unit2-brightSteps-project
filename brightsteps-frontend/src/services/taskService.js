import { apiRequest } from "./api";

export async function getTasks(childId) {

    const tasks = await apiRequest(
        `/tasks/child/${childId}`
    );

    return tasks.map(task => ({
        ...task,
        label: task.taskName
    }));
}