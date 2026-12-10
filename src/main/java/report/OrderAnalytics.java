package report;

import model.Order;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class OrderAnalytics {

    public record LoadResult(int totalRows, List<Order> uniqueOrders) {
    }

    public LoadResult loadOrders(Path filePath) throws IOException {
        List<Order> allOrders;
        try (Stream<String> lines = Files.lines(filePath, StandardCharsets.UTF_8)) {
            allOrders = lines
                    .skip(1)
                    .filter(line -> !line.isBlank())
                    .map(Order::parse)
                    .toList();
        }
        // Усунення повних повторів засобами Stream API (record має value-based equals/hashCode)
        List<Order> uniqueOrders = allOrders.stream()
                .distinct()
                .toList();
        return new LoadResult(allOrders.size(), uniqueOrders);
    }

    // Групування за категоріями в алфавітному порядку (TreeMap) із підрахунком кількості й суми
    public Map<String, DoubleSummaryStatistics> summarizeByCategory(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::category,
                        TreeMap::new,
                        Collectors.summarizingDouble(Order::amount)
                ));
    }

    // Топ-5 замовлень за сумою (за спаданням), при рівних сумах - за ключем (номером замовлення)
    public List<Order> topByAmount(List<Order> orders, int limit) {
        return orders.stream()
                .sorted(Comparator.comparingDouble(Order::amount).reversed()
                        .thenComparing(Order::orderNumber))
                .limit(limit)
                .toList();
    }

    // Пошук за ключем із поверненням Optional (без null і без винятків)
    public Optional<Order> findByOrderNumber(List<Order> orders, String orderNumber) {
        return orders.stream()
                .filter(order -> order.orderNumber().equals(orderNumber))
                .findFirst();
    }
}