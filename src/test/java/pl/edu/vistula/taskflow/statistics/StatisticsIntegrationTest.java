package pl.edu.vistula.taskflow.statistics;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.vistula.taskflow.category.api.CategoryRequest;
import pl.edu.vistula.taskflow.category.api.CategoryResponse;
import pl.edu.vistula.taskflow.category.service.CategoryService;
import pl.edu.vistula.taskflow.statistics.api.StatisticsResponse;
import pl.edu.vistula.taskflow.statistics.service.StatisticsService;
import pl.edu.vistula.taskflow.task.api.TaskRequest;
import pl.edu.vistula.taskflow.task.api.TaskResponse;
import pl.edu.vistula.taskflow.task.domain.Priority;
import pl.edu.vistula.taskflow.task.service.TaskService;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class StatisticsIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private StatisticsService statisticsService;

    @Test
    void calculatesStatisticsWithNativeQueries() {
        CategoryResponse university = categoryService.create(new CategoryRequest("University", "#2563eb"));
        taskService.create(new TaskRequest("Exam", null, Priority.HIGH, LocalDate.now().minusDays(1), university.id(), false));
        taskService.create(new TaskRequest("Essay", null, Priority.MEDIUM, null, university.id(), true));
        taskService.create(new TaskRequest("Shopping", null, Priority.LOW, null, null, false));

        StatisticsResponse stats = statisticsService.summary();

        assertThat(stats.total()).isEqualTo(3);
        assertThat(stats.completed()).isEqualTo(1);
        assertThat(stats.open()).isEqualTo(2);
        assertThat(stats.overdue()).isEqualTo(1);
        assertThat(stats.completionRate()).isEqualTo(33.3);
        assertThat(stats.byPriority()).containsEntry("HIGH", 1L).containsEntry("MEDIUM", 1L).containsEntry("LOW", 1L);
        assertThat(stats.byCategory())
                .extracting(StatisticsResponse.CategoryStatistics::name, StatisticsResponse.CategoryStatistics::total, StatisticsResponse.CategoryStatistics::completed)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("University", 2L, 1L),
                        org.assertj.core.groups.Tuple.tuple("Uncategorized", 1L, 0L));
    }

    @Test
    void filtersBySearchTextAndOverdue() {
        taskService.create(new TaskRequest("Prepare slides", "Angular part", Priority.HIGH, LocalDate.now().minusDays(2), null, false));
        taskService.create(new TaskRequest("Fix bug", "slides export", Priority.LOW, LocalDate.now().plusDays(3), null, false));

        List<TaskResponse> bySearch = taskService.findAll(null, null, null, "SLIDES", null);
        List<TaskResponse> overdue = taskService.findAll(null, null, null, null, true);

        assertThat(bySearch).hasSize(2);
        assertThat(overdue).extracting(TaskResponse::title).containsExactly("Prepare slides");
    }

    @Test
    void deletingCategoryKeepsItsTasksUncategorized() {
        CategoryResponse work = categoryService.create(new CategoryRequest("Work", null));
        TaskResponse task = taskService.create(new TaskRequest("Deploy", null, Priority.MEDIUM, null, work.id(), false));

        categoryService.delete(work.id());

        TaskResponse reloaded = taskService.find(task.id());
        assertThat(reloaded.categoryId()).isNull();
        assertThat(categoryService.findAll()).isEmpty();
    }
}
