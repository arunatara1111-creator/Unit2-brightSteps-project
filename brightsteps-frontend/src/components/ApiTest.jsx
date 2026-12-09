import { useState, useEffect } from "react";
import { getTasks } from "../services/taskService";

export default function ApiTest() {

    const [tasks, setTasks] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {

        async function loadTasks() {

            try {
                const data = await getTasks(1);
                setTasks(data);

            } catch (error) {
                setError(error.message);

            } finally {
                setLoading(false);
            }
        }

        loadTasks();

    }, []);

    if (loading) {
        return <p>Loading tasks...</p>;
    }

    if (error) {
        return <p>{error}</p>;
    }

    return (
        <div>
            <h1>Bright Steps API Test</h1>

            <p>Total tasks: {tasks.length}</p>

            {tasks.map(task => (
                <div key={task.id}>
                    <p>
                        {task.time} - {task.label}
                    </p>
                </div>
            ))}
        </div>
    );
}