package pl.edu.vistula.taskflow.statistics.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.vistula.taskflow.statistics.api.StatisticsResponse;
import pl.edu.vistula.taskflow.task.domain.Priority;
import pl.edu.vistula.taskflow.task.repository.TaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    private final TaskRepository tasks;
    private final Clock clock;

    public StatisticsService(TaskRepository tasks, Clock clock) {
        this.tasks = tasks;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public StatisticsResponse summary() {
        long total = tasks.count();
        long completed = tasks.countByCompleted(true);
        long overdue = tasks.countByCompletedFalseAndDueDateBefore(LocalDate.now(clock));
        double rate = total == 0 ? 0.0 : Math.round(completed * 1000.0 / total) / 10.0;

        Map<String, Long> byPriority = new LinkedHashMap<>();
        for (Priority priority : Priority.values()) {
            byPriority.put(priority.name(), 0L);
        }
        tasks.countPerPriority().forEach(row -> byPriority.put(row.getPriority(), row.getTotal()));

        List<StatisticsResponse.CategoryStatistics> byCategory = tasks.countPerCategory().stream()
                .map(row -> new StatisticsResponse.CategoryStatistics(row.getName(), row.getTotal(), row.getCompleted()))
                .toList();

        return new StatisticsResponse(total, completed, total - completed, overdue, rate, byPriority, byCategory);
    }
}
