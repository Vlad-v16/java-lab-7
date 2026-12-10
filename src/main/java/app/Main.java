package app;

import model.Order;
import report.OrderAnalytics;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);

        if (args.length < 2) {
            out.println("Використання: java -jar target/report.jar <шлях_до_файлу> <ключ_замовлення>");
            return;
        }

        Path filePath = Path.of(args[0]);
        String searchKey = args[1].trim();

        if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
            out.println("Помилка: файл " + filePath + " не знайдено");
            return;
        }

        OrderAnalytics analytics = new OrderAnalytics();
        try {
            OrderAnalytics.LoadResult loaded = analytics.loadOrders(filePath);
            List<Order> uniqueOrders = loaded.uniqueOrders();

            out.println("Рядків у файлі: " + loaded.totalRows()
                    + ", унікальних записів: " + uniqueOrders.size());

            out.println("Категорії (кількість, сума замовлень):");
            Map<String, DoubleSummaryStatistics> byCategory = analytics.summarizeByCategory(uniqueOrders);
            byCategory.forEach((category, stats) ->
                    out.printf(Locale.US, "  %-14s %3d  %10.2f грн%n",
                            category, stats.getCount(), stats.getSum()));

            out.println("Топ-5 за сумою замовлення:");
            analytics.topByAmount(uniqueOrders, 5)
                    .forEach(order -> out.println("  " + order.formatTopLine()));

            String lookupResult = analytics.findByOrderNumber(uniqueOrders, searchKey)
                    .map(Order::formatDetail)
                    .orElse("не знайдено");
            out.println("Пошук " + searchKey + ": " + lookupResult);
        } catch (IOException e) {
            out.println("Помилка читання файлу: " + e.getMessage());
        }
    }
}