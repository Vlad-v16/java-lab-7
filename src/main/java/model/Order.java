package model;

import java.time.LocalDate;
import java.util.Locale;

public record Order(String orderNumber, String category, double amount, LocalDate date) {

    public static Order parse(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("Очікувалось 4 поля, отримано " + parts.length);
        }
        return new Order(
                parts[0].trim(),
                parts[1].trim(),
                Double.parseDouble(parts[2].trim()),
                LocalDate.parse(parts[3].trim())
        );
    }

    public String formatTopLine() {
        return String.format(Locale.US, "%9.2f  %-10s  %-12s (%s)", amount, orderNumber, category, date);
    }

    public String formatDetail() {
        return String.format(Locale.US, "%s (%s), сума %.2f грн", category, date, amount);
    }
}