<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>TODO List</title>
    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-KyZXEAg3QhqLMpG8r+8fhAXLRX6lF6b1z+KxY3V0hF6bo16q3nZ5e5Q5l5tF8Q1F" crossorigin="anonymous">
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css" rel="stylesheet">
    <style>
        body { padding: 2rem; }
        .task-item { display: flex; align-items: center; justify-content: space-between; }
        .task-text { flex-grow: 1; margin: 0 0.5rem; }
        .task-text.completed { text-decoration: line-through; color: gray; }
    </style>
</head>
<body>
<div class="container">
    <h1 class="mb-4">My TODO List</h1>
    <div class="input-group mb-3">
        <input type="text" id="newTaskTitle" class="form-control" placeholder="New task...">
        <button id="addTaskBtn" class="btn btn-primary" type="button">Add</button>
    </div>
    <ul id="tasks" class="list-group"></ul>
</div>

<!-- Bootstrap JS (with Popper) -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js" integrity="sha384-LtrjvnR4/JjqcPOt5u5s0j+8jkVpv89H5upj8kcJFlU62x4QSM8BypAql2ZgO5Bh" crossorigin="anonymous"></script>
<script>
    const apiBase = '/todo-webapp/api/tasks';

    async function fetchTasks() {
        const res = await fetch(apiBase);
        return res.json();
    }

    function renderTasks(tasks) {
        const list = document.getElementById('tasks');
        list.innerHTML = '';
        tasks.forEach(t => {
            const li = document.createElement('li');
            li.className = 'list-group-item task-item';
            const checkbox = document.createElement('input');
            checkbox.type = 'checkbox';
            checkbox.checked = t.completed;
            checkbox.addEventListener('change', () => toggleCompleted(t));

            const span = document.createElement('span');
            span.className = 'task-text' + (t.completed ? ' completed' : '');
            span.textContent = t.title;
            span.contentEditable = true;
            span.addEventListener('blur', () => updateTaskTitle(t, span.textContent));

            const icons = document.createElement('div');
            icons.innerHTML =
                '<i class="bi bi-trash-fill text-danger me-2" style="cursor:pointer"></i>' +
                '<i class="bi bi-pencil-fill text-secondary" style="cursor:pointer"></i>';
            icons.children[0].addEventListener('click', () => deleteTask(t.id));
            icons.children[1].addEventListener('click', () => span.focus());

            li.appendChild(checkbox);
            li.appendChild(span);
            li.appendChild(icons);
            list.appendChild(li);
        });
    }

    async function loadTasks() {
        const tasks = await fetchTasks();
        renderTasks(tasks);
    }

    async function addTask() {
        const title = document.getElementById('newTaskTitle').value.trim();
        if (!title) return;
        await fetch(apiBase, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ title, completed: false })
        });
        document.getElementById('newTaskTitle').value = '';
        loadTasks();
    }

    async function deleteTask(id) {
        await fetch(`${apiBase}/${id}`, { method: 'DELETE' });
        loadTasks();
    }

    async function updateTaskTitle(task, title) {
        if (title === task.title) return;
        task.title = title;
        await fetch(`${apiBase}/${task.id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(task)
        });
        loadTasks();
    }

    async function toggleCompleted(task) {
        task.completed = !task.completed;
        await fetch(`${apiBase}/${task.id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(task)
        });
        loadTasks();
    }

    document.getElementById('addTaskBtn').addEventListener('click', addTask);
    document.getElementById('newTaskTitle').addEventListener('keypress', e => {
        if (e.key === 'Enter') addTask();
    });

    // initial load
    loadTasks();
</script>
</body>
</html>
