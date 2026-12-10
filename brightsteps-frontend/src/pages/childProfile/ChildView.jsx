
import { useEffect, useMemo, useState, useRef } from "react";
import { Sun, Moon, Rocket } from "lucide-react";
import confetti from "canvas-confetti";

import Shell from "./Shell";
import TopBar from "../../components/TopBar";
import TaskGroup from "./TaskGroup";
import ProgressCard from "./ProgressCard";
import Button from "../../components/Button";

import { todayStr } from "../utils/storage";
import { TOKENS } from "../constants/tokens";

import { getTasks } from "../../services/taskService";
import { getChildren } from "../../services/childService";

import {
  getCompletions,
  updateCompletion,
} from "../../services/completionService";

export default function ChildView() {

  // Temporary parent ID until authentication
  const parentId = 1;

  // Child selection
  const [children, setChildren] = useState([]);
  const [childId, setChildId] = useState("");

  // Date
  const [date, setDate] = useState(todayStr());

  // Tasks and completion records
  const [tasks, setTasks] = useState([]);
  const [log, setLog] = useState({});

  // Loading and error states
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  // Celebration
  const [launched, setLaunched] = useState(false);

  const savingRef = useRef(false);

  // LOAD CHILDREN

  useEffect(() => {

    let active = true;

    async function loadChildren() {

      try {

        const data = await getChildren(parentId);

        if (!active) return;

        setChildren(data);

        if (data.length > 0) {

          setChildId(data[0].id);

        } else {

          setLoading(false);

        }

      } catch (error) {

        if (!active) return;

        console.error("Children load error:", error);

        setError("Unable to load child profiles.");
        setLoading(false);

      }
    }

    loadChildren();

    return () => {
      active = false;
    };

  }, [parentId]);

  // LOAD TASKS AND COMPLETION RECORDS

  useEffect(() => {

    if (!childId) return;

    let active = true;

    async function loadData() {

      setLoading(true);
      setError("");

      try {

        const [loadedTasks, loadedLog] =
          await Promise.all([
            getTasks(childId),
            getCompletions(childId, date),
          ]);

        if (!active) return;

        setTasks(loadedTasks);
        setLog(loadedLog);

        const allCompleted =
          loadedTasks.length > 0 &&
          loadedTasks.every(
            (task) => loadedLog[task.id]
          );

        setLaunched(allCompleted);

      } catch (error) {

        if (!active) return;

        console.error("Child data loading error:", error);

        setTasks([]);
        setLog({});
        setLaunched(false);

        setError("Unable to load your routine.");

      } finally {

        if (active) {
          setLoading(false);
        }

      }
    }

    loadData();

    return () => {
      active = false;
    };

  }, [childId, date]);

  // COMPLETED COUNT

  const completedCount = tasks.filter(
    (task) => log[task.id]
  ).length;

  const totalTasks = tasks.length;

  const progress =
    totalTasks === 0
      ? 0
      : Math.round(
          (completedCount / totalTasks) * 100
        );

  // GROUP TASKS BY PERIOD

  const morningTasks = useMemo(
    () =>
      tasks.filter(
        (task) => task.period === "morning"
      ),
    [tasks]
  );

  const eveningTasks = useMemo(
    () =>
      tasks.filter(
        (task) => task.period === "evening"
      ),
    [tasks]
  );

  // CONFETTI ANIMATION

  const celebrate = () => {

    confetti({
      particleCount: 150,
      spread: 100,
      startVelocity: 45,
      origin: {
        x: 0.5,
        y: 0.6,
      },
    });

    setTimeout(() => {

      confetti({
        particleCount: 100,
        spread: 140,
        startVelocity: 35,
        origin: {
          x: 0.2,
          y: 0.7,
        },
      });

      confetti({
        particleCount: 100,
        spread: 140,
        startVelocity: 35,
        origin: {
          x: 0.8,
          y: 0.7,
        },
      });

    }, 300);
  };

  // COMPLETE OR UNCOMPLETE TASK

  const toggleTask = async (taskId) => {

    if (savingRef.current || loading || !childId) return;

    savingRef.current = true;

    setSaving(true);
    setError("");

    const completed = !log[taskId];

    try {

      // Save completion record in MySQL
      await updateCompletion(
        taskId,
        date,
        completed
      );

      // Update React state after successful API request
      const updatedLog = {
        ...log,
        [taskId]: completed,
      };

      setLog(updatedLog);

      // Check whether all tasks are completed
      const allCompleted =
        tasks.length > 0 &&
        tasks.every(
          (task) => updatedLog[task.id]
        );

      setLaunched(allCompleted);

      // Celebrate after completing all tasks
      if (allCompleted && completed) {
        celebrate();
      }

    } catch (error) {

      console.error("Task completion error:", error);

      setError("Unable to save task completion.");

    } finally {

      savingRef.current = false;
      setSaving(false);

    }
  };

  // DATE NAVIGATION

  const changeDate = (amount) => {

    if (savingRef.current || loading || !childId) return;

    const current = new Date(`${date}T12:00:00`);

    current.setDate(
      current.getDate() + amount
    );

    const year = current.getFullYear();

    const month = String(
      current.getMonth() + 1
    ).padStart(2, "0");

    const day = String(
      current.getDate()
    ).padStart(2, "0");

    const nextDate = `${year}-${month}-${day}`;

    // Prevent navigation to future dates
    if (nextDate > todayStr()) return;

    setLoading(true);
    setLaunched(false);
    setDate(nextDate);
  };

  // CHANGE SELECTED CHILD

  const changeChild = (event) => {

    if (savingRef.current || loading) return;

    const selectedId = Number(event.target.value);

    if (!selectedId || selectedId === childId) return;

    setLoading(true);
    setTasks([]);
    setLog({});
    setLaunched(false);
    setError("");

    setChildId(selectedId);
  };

  // LOADING SCREEN

  if (loading) {

    return (

      <Shell>

        <div
          className="child-loading"
          style={{
            padding: "60px 20px",
            textAlign: "center",
          }}
        >

          <Rocket
            size={40}
            color={TOKENS.sky}
          />

          <h2>
            Loading your routine...
          </h2>

          <p>
            Getting your Bright Steps ready!
          </p>

        </div>

      </Shell>

    );
  }

  // MAIN CHILD VIEW

  return (

    <Shell>

      {/* TOP BAR */}

      <TopBar
        title="My Bright Steps"
        accent={TOKENS.skyDeep}
      />

      {/* CHILD SELECTION */}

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
          disabled={saving || loading}
          onChange={changeChild}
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

      {/* ERROR MESSAGE */}

      {error && (

        <p
          role="alert"
          style={{ color: "red" }}
        >
          {error}
        </p>

      )}

      {/* SAVING MESSAGE */}

      {saving && (
        <p role="status">
          Saving your progress...
        </p>
      )}

      {!childId ? (

        <p>No child profile available.</p>

      ) : (

        <>

          {/* CHILD GREETING */}

          <section className="child-greeting">

            <div>

              <h2>
                Hi, {
                  children.find(
                    (child) => child.id === childId
                  )?.name || "Superstar"
                }! ⭐
              </h2>

              <p>
                Let's complete your Bright Steps.
              </p>

            </div>

            <div className="child-avatar">
              🌟
            </div>

          </section>

          {/* DATE NAVIGATION */}

          <div
            className="date-navigation"
            style={{
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
              gap: 12,
              marginBottom: 20,
            }}
          >

            <Button
              variant="secondary"
              onClick={() => changeDate(-1)}
              disabled={saving}
            >
              ← Previous
            </Button>

            <strong>

              {date === todayStr()
                ? "Today"
                : date}

            </strong>

            <Button
              variant="primary"
              onClick={() => changeDate(1)}
              disabled={
                saving || date >= todayStr()
              }
            >
              Next →
            </Button>

          </div>

          {/* PROGRESS CARD */}

          <ProgressCard
            done={completedCount}
            total={totalTasks}
            pct={progress}
            launched={launched}
          />

          {/* ALL TASKS COMPLETED */}

          {launched && (

            <div
              className="completion-message"
              style={{
                textAlign: "center",
                padding: "20px",
                margin: "20px 0",
                borderRadius: 16,
                background: TOKENS.cream,
              }}
            >

              <Rocket
                size={38}
                color={TOKENS.skyDeep}
              />

              <h2>
                Liftoff! 🚀
              </h2>

              <p>
                You completed every task
                {date === todayStr()
                  ? " today!"
                  : " for this day!"}
              </p>

              <div
                style={{
                  fontSize: 28,
                  marginTop: 8,
                }}
              >
                ⭐ ⭐ ⭐
              </div>

            </div>

          )}

          {/* MORNING TASKS */}

          {morningTasks.length > 0 && (

            <TaskGroup
              title="Morning"
              icon={<Sun size={20} />}
              tasks={morningTasks}
              log={log}
              onToggle={toggleTask}
            />

          )}

          {/* EVENING TASKS */}

          {eveningTasks.length > 0 && (

            <TaskGroup
              title="Evening"
              icon={<Moon size={20} />}
              tasks={eveningTasks}
              log={log}
              onToggle={toggleTask}
            />

          )}

          {/* NO TASKS */}

          {tasks.length === 0 && !error && (

            <div
              className="empty-tasks"
              style={{
                textAlign: "center",
                padding: 40,
              }}
            >

              <div style={{ fontSize: 50 }}>
                🌱
              </div>

              <h2>
                No tasks yet
              </h2>

              <p>
                Ask your parent to add
                some Bright Steps.
              </p>

            </div>

          )}

          {/* ENCOURAGEMENT */}

          {tasks.length > 0 && !launched && (

            <div
              className="encouragement"
              style={{
                textAlign: "center",
                marginTop: 24,
                padding: 16,
              }}
            >

              {progress === 0 && (

                <>

                  <div style={{ fontSize: 28 }}>
                    🌈
                  </div>

                  <p>
                    Ready to get started?
                    You've got this!
                  </p>

                </>

              )}

              {progress > 0 && progress < 50 && (

                <>

                  <div style={{ fontSize: 28 }}>
                    💪
                  </div>

                  <p>
                    Great start!
                    Keep going!
                  </p>

                </>

              )}

              {progress >= 50 && progress < 100 && (

                <>

                  <div style={{ fontSize: 28 }}>
                    ⭐
                  </div>

                  <p>
                    You're more than halfway there!
                  </p>

                </>

              )}

            </div>

          )}

        </>

      )}

    </Shell>

  );
}
