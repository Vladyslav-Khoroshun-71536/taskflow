package pl.edu.vistula.taskflow.statistics.api;

import java.util.List;
import java.util.Map;

public record StatisticsResponse(
        long total,
        long completed,
        long open,
        long overdue,
        double completionRate,
        Map<String, Long> byPriority,
        List<CategoryStatistics> byCategory
) {

    public record CategoryStatistics(String name, long total, long completed) {
    }
}
