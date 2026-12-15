
import {
  useState,
  useEffect,
  useCallback,
} from "react";

import Shell from "./Shell";
import TopBar from "../../components/TopBar";
import StatsCards from "./StatsCards";
import CompletionChart from "./CompletionChart";
import TaskList from "./TaskList";
import AddTaskForm from "./AddTaskForm";

import {
  getTasks,
  createTask,
  updateTask,
  deleteTask
} from "../../services/taskService";

import {
  getChildren
} from "../../services/childService";

import {
  getDailyProgress,
  getWeeklyProgress
} from "../../services/progressService";

import {
  todayStr,
  niceDay
} from "../utils/storage";


import { TOKENS } from "../constants/tokens";

import { useAuth } from "../../context/AuthContext";

export default function ParentView() {

  const { user } = useAuth();
const parentId = user.profileId;
  
  // Child selection
  const [children, setChildren] = useState([]);
  const [childId, setChildId] = useState("");

  //Tasks and progress
  const [tasks, setTasks] = useState([]);
  const [week, setWeek] = useState([]);
  const [done, setDone] = useState(0);
  const [weekAvgPct, setWeekAvgPct] = useState(0);

  //Add task form
  const [newLabel, setNewLabel] = useState("");
  const [newTime, setNewTime] = useState("");
  const [newPeriod, setNewPeriod] = useState("morning");

   // Loading and error states
   const [loading, setLoading] = useState(true);
   const [saving, setSaving] = useState(false);
   const [error, setError] = useState("");
   const [progressError, setProgressError] = useState("");

  const date = todayStr();

  // --------------------------------
  // LOAD CHILDREN
  // --------------------------------

  useEffect(() => {

    async function loadChildren() {
        try {
            const data = await getChildren(parentId);

            setChildren(data);

            if (data.length > 0) {
                setChildId(data[0].id);
            } else {
                setChildId(null);
            }

        } catch (err) {
            setError(err.message || "Unable to load children.");
        }
    }

    loadChildren();

}, [parentId]);

  // --------------------------------
  // LOAD TASKS FROM DATABASE
  // --------------------------------

  const loadTasks = useCallback(async () => {

    const data = await getTasks(childId);

    setTasks(data);

  }, [childId]);


  // --------------------------------
  // LOAD DAILY AND WEEKLY PROGRESS
  // --------------------------------

  const loadProgress = useCallback(async () => {

    setProgressError("");

    try {

      const [daily, weekly] = await Promise.all([
        getDailyProgress(childId, date),
        getWeeklyProgress(childId, date),
      ]);

      setDone(daily.completedTasks);

      setWeekAvgPct(
        Math.round(weekly.weeklyAverage)
      );

      const days = weekly.dailyProgress.map((day) => ({
        date: day.date,
        label: niceDay(day.date),
        done: day.completedTasks,
        total: day.totalTasks || 1,
      }));

      setWeek(days);

    } catch (error) {

      console.error("Progress load error:", error);

      setDone(0);
      setWeek([]);
      setWeekAvgPct(0);
      setProgressError("Unable to load progress data.");
    }

  }, [childId, date]);

  // --------------------------------
  // LOAD DASHBOARD
  // --------------------------------

  const loadDashboard = useCallback(async () => {

    if (!childId) return;

    setLoading(true);
    setError("");

    try {

      await loadTasks();
      await loadProgress();

    } catch (error) {

      console.error(error.message || "Dashboard load error:", error);

      setTasks([]);
      setWeek([]);
      setDone(0);
      setWeekAvgPct(0);
      setError(error.message || "Unable to load dashboard data.");

    } finally {

      setLoading(false);
    }

  }, [childId, loadTasks, loadProgress]);

  // Reload when selected child changes
  useEffect(() => {

    loadDashboard();

  }, [loadDashboard]);

  // --------------------------------
  // ADD TASK
  // --------------------------------

  const addTask = async () => {

    if (
      !newLabel.trim() ||
      !newTime ||
      !childId ||
      saving
    ) return;

    setSaving(true);
    setError("");

    const task = {
      period: newPeriod,
      time: newTime,
      taskName: newLabel.trim(),
      sortOrder:
        Math.max(
          0,
          ...tasks.map((task) => task.sortOrder || 0)
        ) + 1,
    };

    try {

      await createTask(childId, task);

      setNewLabel("");
      setNewTime("");

      await loadTasks();
      await loadProgress();

    } catch (error) {

      console.error("Add task error:", error);
      setError(error.message || "Unable to add task.");

    } finally {

      setSaving(false);
    }
  };

  // --------------------------------
  // EDIT TASK
  // --------------------------------

  const editTask = async (id, updates) => {

    if (saving) return;

    const existingTask = tasks.find(
      (task) => task.id === id
    );

    if (!existingTask) return;

    setSaving(true);
    setError("");

    const updatedTask = {
      period: updates.period ?? existingTask.period,
      time: updates.time ?? existingTask.time,
      taskName: updates.label ?? existingTask.label,
      sortOrder: existingTask.sortOrder,
    };

    try {

      await updateTask(id, updatedTask);

      await loadTasks();
      await loadProgress();

    } catch (error) {

      console.error("Edit task error:", error);
      setError(error.message || "Unable to update task.");

    } finally {

      setSaving(false);
    }
  };

  // --------------------------------
  // DELETE TASK
  // --------------------------------

  const removeTask = async (id) => {

    if (saving) return;

    setSaving(true);
    setError("");

    try {

      await deleteTask(id);

      await loadTasks();
      await loadProgress();

    } catch (error) {

      console.error("Delete task error:", error);
      setError(error.message || "Unable to delete task.");

    } finally {

      setSaving(false);
    }
  };

  // --------------------------------
  // DASHBOARD UI
  // --------------------------------

  return (
    <Shell>

      <TopBar
        title="Parent dashboard"
        accent={TOKENS.skyDeep}
      />

      {/* Child selection */}

      <div style={{ marginBottom: 20 }}>

        <label
          htmlFor="child-select"
          style={{
            fontWeight: 700,
            marginRight: 10,
          }}
        >
          Select child:
        </label>

        <select
          id="child-select"
          value={childId}
          disabled={loading || saving}
          onChange={(event) => {

            setLoading(true);
            setTasks([]);
            setWeek([]);
            setDone(0);
            setWeekAvgPct(0);

            setChildId(Number(event.target.value));
          }}
          style={{
            padding: "10px 15px",
            borderRadius: 8,
            border: "1px solid #ccc",
            fontSize: 14,
          }}
        >

          {children.length === 0 && (
            <option value="">
              No children available
            </option>
          )}

          {children.map((child) => (
            <option
              key={child.id}
              value={child.id}
            >
              {child.name}
            </option>
          ))}

        </select>

      </div>

      {/* Error message */}

      {error && (
        <p role="alert" style={{ color: "red" }}>
          {error}
        </p>
      )}

      {/* Loading */}

      {loading ? (

        <div
          style={{
            textAlign: "center",
            padding: 60,
            color: TOKENS.inkSoft,
          }}
        >
          Loading dashboard...
        </div>

      ) : !childId ? (

        <p>No child profile available.</p>

      ) : (

        <>

          {/* Progress statistics */}

          {progressError ? (

            <p role="alert" style={{ color: "red" }}>
              {progressError}
            </p>

          ) : (

            <>
              <StatsCards
                done={done}
                total={tasks.length}
                weekAvgPct={weekAvgPct}
              />

              <CompletionChart week={week} />
            </>

          )}

          {/* Routine management */}

          <div
            style={{
              fontWeight: 700,
              fontSize: 14,
              marginBottom: 8,
            }}
          >
            Edit the routine
          </div>

          <TaskList
            tasks={tasks}
            onRemove={removeTask}
            onEdit={editTask}
          />

          <AddTaskForm
            newPeriod={newPeriod}
            setNewPeriod={setNewPeriod}
            newTime={newTime}
            setNewTime={setNewTime}
            newLabel={newLabel}
            setNewLabel={setNewLabel}
            onAdd={addTask}
          />

          {saving && <p>Saving changes...</p>}

        </>

      )}

    </Shell>
  );
}
