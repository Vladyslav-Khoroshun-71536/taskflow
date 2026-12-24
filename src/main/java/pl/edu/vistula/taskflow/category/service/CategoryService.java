package pl.edu.vistula.taskflow.category.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.vistula.taskflow.category.api.CategoryRequest;
import pl.edu.vistula.taskflow.category.api.CategoryResponse;
import pl.edu.vistula.taskflow.category.domain.Category;
import pl.edu.vistula.taskflow.category.repository.CategoryRepository;
import pl.edu.vistula.taskflow.shared.exception.ConflictException;
import pl.edu.vistula.taskflow.shared.exception.ResourceNotFoundException;
import pl.edu.vistula.taskflow.task.repository.TaskRepository;

import java.util.List;

@Service
public class CategoryService {

    private static final String DEFAULT_COLOR = "#2563eb";

    private final CategoryRepository categories;
    private final TaskRepository tasks;

    public CategoryService(CategoryRepository categories, TaskRepository tasks) {
        this.categories = categories;
        this.tasks = tasks;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categories.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse find(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (categories.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category '" + name + "' already exists");
        }
        return toResponse(categories.save(new Category(name, colorOrDefault(request.color()))));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getOrThrow(id);
        String name = request.name().trim();
        if (categories.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Category '" + name + "' already exists");
        }
        category.setName(name);
        category.setColor(colorOrDefault(request.color()));
        return toResponse(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = getOrThrow(id);
        tasks.detachCategory(id);
        categories.delete(category);
    }

    public Category getOrThrow(Long id) {
        return categories.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getColor(), tasks.countByCategoryId(category.getId()));
    }

    private String colorOrDefault(String color) {
        return color == null || color.isBlank() ? DEFAULT_COLOR : color.toLowerCase();
    }
}
