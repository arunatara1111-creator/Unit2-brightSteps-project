import { apiRequest } from "./api";

// Convert time into minutes for chronological sorting
function timeToMinutes(time, period) {

    const match = String(time ?? "")
      .trim()
      .match(/^(\d{1,2}):(\d{2})\s*(AM|PM)?$/i);
  
    if (!match) return Infinity;
  
    let hours = Number(match[1]);
    const minutes = Number(match[2]);
    const meridiem = match[3]?.toUpperCase();
  
    if (hours > 23 || minutes > 59) {
      return Infinity;
    }
  
    // Handle 12-hour format
    if (meridiem) {
  
      if (hours < 1 || hours > 12) {
        return Infinity;
      }
  
      hours = hours % 12;
  
      if (meridiem === "PM") {
        hours += 12;
      }
  
    } else if (
      period === "evening" &&
      hours > 0 &&
      hours < 12
    ) {
  
      // Support existing evening times like 4:30
      hours += 12;
  
    }
  
    return hours * 60 + minutes;
  }
  
  // Sort tasks by scheduled time
  function sortTasks(tasks) {
  
    return [...tasks].sort((a, b) => {
  
      const timeA = timeToMinutes(a.time, a.period);
      const timeB = timeToMinutes(b.time, b.period);
  
      if (timeA === timeB) {
        return (a.sortOrder ?? 0) - (b.sortOrder ?? 0);
      }
  
      return timeA - timeB;
  
    });
  }
  

// GET tasks for a specific child
export async function getTasks(childId) {

    const tasks = await apiRequest(
        `/tasks/child/${childId}`
    );

    const formattedTasks = tasks.map((task) => ({
        ...task,
        label: task.taskName,
      }));
    
      return sortTasks(formattedTasks);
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