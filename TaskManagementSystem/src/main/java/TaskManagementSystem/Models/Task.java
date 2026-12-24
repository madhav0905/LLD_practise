package TaskManagementSystem.Models;

import TaskManagementSystem.Enums.Priority;
import TaskManagementSystem.Enums.Status;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@ToString
public class Task {

    private Long id;

    private String title;

    private String description;

    private Priority priority;

    private Status status;

    private LocalDateTime createdAt;

    private LocalDate dueDate;

    public void markCompleted() {
        this.status = Status.COMPLETED;
    }

    public void updateDetails(
            String title,
            String description,
            Priority priority,
            LocalDate dueDate) {

        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
    }
}