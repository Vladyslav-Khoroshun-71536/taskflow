package pl.edu.vistula.taskflow.category.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.vistula.taskflow.category.domain.Category;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Category> findAllByOrderByNameAsc();
}
