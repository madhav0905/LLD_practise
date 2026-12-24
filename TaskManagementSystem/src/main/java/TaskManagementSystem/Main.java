package TaskManagementSystem;

import TaskManagementSystem.Enums.Priority;
import TaskManagementSystem.repository.InMemoryTaskRepository;
import TaskManagementSystem.service.TaskManager;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        TaskManager taskManager = new TaskManager(new InMemoryTaskRepository());

        taskManager.createTask("title","name", Priority.LOW, LocalDate.now().plusDays(5));

    taskManager.getAllTasks().stream().forEach(System.out::println);
        taskManager.createTask("Learn Java", "Streams and collections",
                Priority.LOW, LocalDate.now().plusDays(5));

        taskManager.createTask("Prepare LLD", "Parking lot design",
                Priority.HIGH, LocalDate.now().plusDays(2));

        System.out.println("All tasks:");
        taskManager.getAllTasks().forEach(System.out::println);

        System.out.println("High priority tasks:");
        taskManager.getTasksByPriority(Priority.HIGH).forEach(System.out::println);

        // Update task
        taskManager.updateTask(1L, "Learn Advanced Java",
                "Streams and concurrency", Priority.MEDIUM, LocalDate.now());

// Mark completed
        taskManager.completeTask(1L);

// Search
        taskManager.searchByTitle("Java").forEach(System.out::println);

// Delete
        taskManager.deleteTask(2L);

// Verify
        taskManager.getAllTasks().forEach(System.out::println);
    }
}
