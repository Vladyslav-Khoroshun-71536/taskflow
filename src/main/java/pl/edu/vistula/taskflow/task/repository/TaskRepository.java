package pl.edu.vistula.taskflow.task.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.Param;
import pl.edu.vistula.taskflow.task.domain.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {

    @Override
    @EntityGraph(attributePaths = "category")
    List<Task> findAll(Specification<Task> specification, Sort sort);

    @EntityGraph(attributePaths = "category")
    Optional<Task> findWithCategoryById(Long id);

    long countByCategoryId(Long categoryId);

    long countByCompleted(boolean completed);

    long countByCompletedFalseAndDueDateBefore(LocalDate date);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Task t set t.category = null where t.category.id = :categoryId")
    int detachCategory(@Param("categoryId") Long categoryId);

    @Query(value = """
            SELECT COALESCE(c.name, 'Uncategorized') AS name,
                   COUNT(t.id) AS total,
                   COUNT(CASE WHEN t.completed THEN 1 END) AS completed
            FROM tasks t
            LEFT JOIN categories c ON c.id = t.category_id
            GROUP BY c.name
            ORDER BY total DESC, name ASC
            """, nativeQuery = true)
    List<CategoryCount> countPerCategory();

    @Query(value = """
            SELECT t.priority AS priority, COUNT(t.id) AS total
            FROM tasks t
            GROUP BY t.priority
            """, nativeQuery = true)
    List<PriorityCount> countPerPriority();

    interface CategoryCount {
        String getName();

        Long getTotal();

        Long getCompleted();
    }

    interface PriorityCount {
        String getPriority();

        Long getTotal();
    }
}
