package pl.edu.vistula.taskflow.task.repository;

import org.springframework.data.jpa.domain.Specification;
import pl.edu.vistula.taskflow.task.domain.Priority;
import pl.edu.vistula.taskflow.task.domain.Task;

import java.time.LocalDate;

public final class TaskSpecifications {

    private TaskSpecifications() {
    }

    public static Specification<Task> filter(Long categoryId, Boolean completed, Priority priority, String query, Boolean overdue, LocalDate today) {
        return Specification.allOf(
                hasCategory(categoryId),
                hasCompleted(completed),
                hasPriority(priority),
                matches(query),
                isOverdue(overdue, today)
        );
    }

    private static Specification<Task> hasCategory(Long categoryId) {
        return (root, cq, cb) -> categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId);
    }

    private static Specification<Task> hasCompleted(Boolean completed) {
        return (root, cq, cb) -> completed == null ? null : cb.equal(root.get("completed"), completed);
    }

    private static Specification<Task> hasPriority(Priority priority) {
        return (root, cq, cb) -> priority == null ? null : cb.equal(root.get("priority"), priority);
    }

    private static Specification<Task> matches(String query) {
        return (root, cq, cb) -> {
            if (query == null || query.isBlank()) {
                return null;
            }
            String pattern = "%" + query.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.<String>get("title")), pattern),
                    cb.like(cb.lower(cb.coalesce(root.<String>get("description"), "")), pattern)
            );
        };
    }

    private static Specification<Task> isOverdue(Boolean overdue, LocalDate today) {
        return (root, cq, cb) -> {
            if (overdue == null || !overdue) {
                return null;
            }
            return cb.and(cb.isFalse(root.<Boolean>get("completed")), cb.lessThan(root.<LocalDate>get("dueDate"), today));
        };
    }
}
