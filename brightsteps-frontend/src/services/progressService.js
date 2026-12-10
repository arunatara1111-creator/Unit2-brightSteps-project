import { apiRequest } from "./api";

export function getDailyProgress(childId, date) {
  return apiRequest(
    `/progress/child/${childId}/daily?date=${date}`
  );
}

export function getWeeklyProgress(childId, date) {
  return apiRequest(
    `/progress/child/${childId}/weekly?date=${date}`
  );
}