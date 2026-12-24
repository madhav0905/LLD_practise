package TaskManagementSystem.repository;

import TaskManagementSystem.Enums.Priority;
import TaskManagementSystem.Enums.Status;
import TaskManagementSystem.Models.Task;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTaskRepository implements TaskRespository {

    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();

    @Override
    public void save(Task task) {
        tasks.put(task.getId(), task);
    }

    @Override
    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findAll() {
        return List.copyOf(tasks.values());
    }

    @Override
    public void deleteById(Long id) {
        tasks.remove(id);
    }

    @Override
    public List<Task> findByStatus(Status status) {
        return tasks.values()
                .stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    @Override
    public List<Task> findByPriority(Priority priority) {
        return tasks.values()
                .stream()
                .filter(task -> task.getPriority() == priority)
                .toList();
    }
}