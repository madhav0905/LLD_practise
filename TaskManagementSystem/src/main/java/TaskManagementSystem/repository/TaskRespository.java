package TaskManagementSystem.repository;

import TaskManagementSystem.Enums.Priority;
import TaskManagementSystem.Enums.Status;
import TaskManagementSystem.Models.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRespository {

        void save(Task task);

        Optional<Task> findById(Long id);

        List<Task> findAll();

        void deleteById(Long id);

        List<Task> findByStatus(Status status);

        List<Task> findByPriority(Priority priority);

    }
