package com.example.todo.servlet;

import com.example.todo.dao.TaskDAO;
import com.example.todo.model.Task;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/tasks/*")
public class TasksServlet extends HttpServlet {
    private TaskDAO taskDAO = new TaskDAO();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        String pathInfo = req.getPathInfo();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // GET /api/tasks - Get all tasks
                List<Task> tasks = taskDAO.getAllTasks();
                resp.getWriter().write(objectMapper.writeValueAsString(tasks));
            } else {
                // GET /api/tasks/123 - Get task by ID
                String idStr = pathInfo.substring(1);
                if (!idStr.isEmpty()) {
                    int id = Integer.parseInt(idStr);
                    Task task = taskDAO.getTaskById(id);
                    if (task != null) {
                        resp.getWriter().write(objectMapper.writeValueAsString(task));
                    } else {
                        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        resp.getWriter().write("{\"error\": \"Task not found\"}");
                    }
                } else {
                    // GET /api/tasks/ - Get all tasks (same as /api/tasks)
                    List<Task> tasks = taskDAO.getAllTasks();
                    resp.getWriter().write(objectMapper.writeValueAsString(tasks));
                }
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Invalid task ID\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        try {
            Task task = objectMapper.readValue(req.getInputStream(), Task.class);
            Task createdTask = taskDAO.addTask(task);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write(objectMapper.writeValueAsString(createdTask));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Invalid request body\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        String pathInfo = req.getPathInfo();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\": \"Task ID is required\"}");
                return;
            }
            
            String idStr = pathInfo.substring(1);
            if (!idStr.isEmpty()) {
                int id = Integer.parseInt(idStr);
                Task task = objectMapper.readValue(req.getInputStream(), Task.class);
                task.setId(id);
                
                if (taskDAO.updateTask(task)) {
                    resp.getWriter().write(objectMapper.writeValueAsString(task));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"error\": \"Task not found\"}");
                }
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\": \"Task ID is required\"}");
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Invalid task ID\"}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Invalid request body\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        String pathInfo = req.getPathInfo();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\": \"Task ID is required\"}");
                return;
            }
            
            String idStr = pathInfo.substring(1);
            if (!idStr.isEmpty()) {
                int id = Integer.parseInt(idStr);
                
                if (taskDAO.deleteTask(id)) {
                    resp.getWriter().write("{\"message\": \"Task deleted successfully\"}");
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"error\": \"Task not found\"}");
                }
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\": \"Task ID is required\"}");
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Invalid task ID\"}");
        }
    }
}
