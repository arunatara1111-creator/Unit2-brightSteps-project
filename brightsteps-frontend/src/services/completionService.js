import { apiRequest } from "./api";

// GET completion records for a child and date
export async function getCompletions(childId, date) {

  const completions = await apiRequest(
    `/completions/child/${childId}?date=${date}`
  );

  const log = {};

  completions.forEach((completion) => {
    log[completion.task.id] = completion.completed;
  });

  return log;
}


// PUT - Complete or uncomplete a task
export function updateCompletion(taskId, date, completed) {
  return apiRequest(
    `/completions/${taskId}?date=${date}`,
    {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({ completed }),
    }
  );
}