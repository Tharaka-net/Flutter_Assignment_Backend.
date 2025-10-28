package com.example.Flutter_Assignment.controller;




import com.example.Flutter_Assignment.model.Task;
import com.example.Flutter_Assignment.repository.TaskRepository;
import com.example.Flutter_Assignment.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired
    private TaskRepository taskRepository;

    // Get all tasks for the logged-in user
    @GetMapping
    public List<Task> getTasks(@RequestHeader("Authorization") String token) {
        String email = JwtUtils.validateToken(token.replace("Bearer ", ""));
        return taskRepository.findByUserEmail(email);
    }

    // Add new task
    @PostMapping
    public Task addTask(@RequestHeader("Authorization") String token,
                        @RequestBody Task task) {
        String email = JwtUtils.validateToken(token.replace("Bearer ", ""));
        task.setUserEmail(email);
        task.setStatus("Pending");
        return taskRepository.save(task);
    }
    
    
    //update task details
    
    @PutMapping("details/{id}")
    public Task updateTaskdetails(@RequestHeader("Authorization") String token,
                           @PathVariable Long id,
                           @RequestBody Map<String, String> body) {
        String email = JwtUtils.validateToken(token.replace("Bearer ", ""));
        Task task = taskRepository.findById(id).orElseThrow();
        if (!task.getUserEmail().equals(email)) throw new RuntimeException("Unauthorized");

        if (body.containsKey("title")) task.setTitle(body.get("title"));
        if (body.containsKey("description")) task.setDescription(body.get("description"));
        if (body.containsKey("status")) task.setStatus(body.get("status"));

        return taskRepository.save(task);
    }

    
    
    // Update task status
    @PutMapping("{id}")
    public Task updateTask(@RequestHeader("Authorization") String token,
                           @PathVariable Long id,
                           @RequestBody Map<String, String> body) {
        String email = JwtUtils.validateToken(token.replace("Bearer ", ""));
        Task task = taskRepository.findById(id).orElseThrow();
        if (!task.getUserEmail().equals(email)) throw new RuntimeException("Unauthorized");

        String newStatus = body.get("status");
        task.setStatus(newStatus);
        return taskRepository.save(task);
    }
    
    
    // Delete task
    @DeleteMapping("/{id}")
    public Map<String, String> deleteTask(@RequestHeader("Authorization") String token,
                                          @PathVariable Long id) {
        String email = JwtUtils.validateToken(token.replace("Bearer ", ""));
        Task task = taskRepository.findById(id).orElseThrow();
        if (!task.getUserEmail().equals(email)) throw new RuntimeException("Unauthorized");

        taskRepository.delete(task);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Task deleted successfully");
        return response;
    }
}
