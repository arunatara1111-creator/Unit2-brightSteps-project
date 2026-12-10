
export function todayStr(offset = 0) {
  const date = new Date();

  date.setDate(date.getDate() + offset);

  return date.toISOString().slice(0, 10);
}
export function niceDay(dateStr) {
    const d = new Date(dateStr + "T00:00:00");
  
    return d.toLocaleDateString(undefined, {
      weekday: "short",
    });
  }
  

