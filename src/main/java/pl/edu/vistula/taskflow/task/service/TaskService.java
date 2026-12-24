package pl.edu.vistula.taskflow.task.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.vistula.taskflow.category.domain.Category;
import pl.edu.vistula.taskflow.category.repository.CategoryRepository;
import pl.edu.vistula.taskflow.shared.exception.InvalidReferenceException;
import pl.edu.vistula.taskflow.shared.exception.ResourceNotFoundException;
import pl.edu.vistula.taskflow.task.api.TaskRequest;
import pl.edu.vistula.taskflow.task.api.TaskResponse;
import pl.edu.vistula.taskflow.task.domain.Priority;
import pl.edu.vistula.taskflow.task.domain.Task;
import pl.edu.vistula.taskflow.task.repository.TaskRepository;
import pl.edu.vistula.taskflow.task.repository.TaskSpecifications;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.asc("completed"), Sort.Order.desc("createdAt"));

    private final TaskRepository tasks;
    private final CategoryRepository categories;
    private final Clock clock;

    public TaskService(TaskRepository tasks, CategoryRepository categories, Clock clock) {
        this.tasks = tasks;
        this.categories = categories;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> findAll(Long categoryId, Boolean completed, Priority priority, String query, Boolean overdue) {
        LocalDate today = today();
        return tasks.findAll(TaskSpecifications.filter(categoryId, completed, priority, query, overdue, today), DEFAULT_SORT)
                .stream()
                .map(task -> toResponse(task, today))
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse find(Long id) {
        return toResponse(getOrThrow(id), today());
    }

    @Transactional
    public TaskResponse create(TaskRequest request) {
        Task task = new Task(request.title().trim(), normalize(request.description()), request.priority(), request.dueDate(), resolveCategory(request.categoryId()));
        task.setCompleted(Boolean.TRUE.equals(request.completed()));
        return toResponse(tasks.save(task), today());
    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        Task task = getOrThrow(id);
        task.setTitle(request.title().trim());
        task.setDescription(normalize(request.description()));
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        task.setCategory(resolveCategory(request.categoryId()));
        if (request.completed() != null) {
            task.setCompleted(request.completed());
        }
        return toResponse(tasks.saveAndFlush(task), today());
    }

    @Transactional
    public TaskResponse changeStatus(Long id, boolean completed) {
        Task task = getOrThrow(id);
        task.setCompleted(completed);
        return toResponse(tasks.saveAndFlush(task), today());
    }

    @Transactional
    public void delete(Long id) {
        if (!tasks.existsById(id)) {
            throw new ResourceNotFoundException("Task", id);
        }
        tasks.deleteById(id);
    }

    private Task getOrThrow(Long id) {
        return tasks.findWithCategoryById(id).orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categories.findById(categoryId)
                .orElseThrow(() -> new InvalidReferenceException("Category with id " + categoryId + " does not exist"));
    }

    private String normalize(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private TaskResponse toResponse(Task task, LocalDate today) {
        Category category = task.getCategory();
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.isCompleted(),
                task.getPriority(),
                task.getDueDate(),
                task.isOverdue(today),
                category == null ? null : category.getId(),
                category == null ? null : category.getName(),
                category == null ? null : category.getColor(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
