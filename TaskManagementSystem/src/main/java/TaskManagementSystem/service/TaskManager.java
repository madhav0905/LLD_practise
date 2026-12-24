package TaskManagementSystem.service;

import TaskManagementSystem.Models.Task;
import TaskManagementSystem.Enums.Priority;
import TaskManagementSystem.Enums.Status;


import TaskManagementSystem.repository.TaskRespository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RequiredArgsConstructor
public class TaskManager {

    private final TaskRespository taskRepository;

    private final AtomicLong idGenerator = new AtomicLong(1);

    public Task createTask(
            String title,
            String description,
            Priority priority,
            LocalDate dueDate) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        Task task = Task.builder()
                .id(idGenerator.getAndIncrement())
                .title(title)
                .description(description)
                .priority(priority)
                .status(Status.TODO)
                .createdAt(LocalDateTime.now())
                .dueDate(dueDate)
                .build();

        taskRepository.save(task);

        return task;
    }

    public void updateTask(
            Long id,
            String title,
            String description,
            Priority priority,
            LocalDate dueDate) {

        Task task = getTask(id);

        task.updateDetails(title, description, priority, dueDate);

        taskRepository.save(task);
    }

    public void deleteTask(Long id) {
        getTask(id);
        taskRepository.deleteById(id);
    }

    public void completeTask(Long id) {
        Task task = getTask(id);
        task.markCompleted();
        taskRepository.save(task);
    }

    public Task getTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Task not found: " + id));
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public List<Task> getTasksByStatus(Status status) {
        return taskRepository.findByStatus(status);
    }

    public List<Task> getTasksByPriority(Priority priority) {
        return taskRepository.findByPriority(priority);
    }

    public List<Task> searchByTitle(String keyword) {
        return taskRepository.findAll()
                .stream()
                .filter(task -> task.getTitle()
                        .toLowerCase()
                        .contains(keyword.toLowerCase()))
                .toList();
    }
}