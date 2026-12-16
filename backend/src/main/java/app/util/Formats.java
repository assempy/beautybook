package app.util;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class Formats {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter HUMAN = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", java.util.Locale.ENGLISH);

    private Formats() {
    }

    public static String dateTime(LocalDateTime value) {
        return value == null ? null : value.format(DATE_TIME);
    }

    public static String time(LocalTime value) {
        return value == null ? null : value.format(TIME);
    }

    // "Tue 3 Nov, 13:00" for notification texts
    public static String human(LocalDateTime value) {
        return value.format(HUMAN);
    }

    public static String initials(String fullName) {
        StringBuilder result = new StringBuilder();
        for (String part : fullName.trim().split("\\s+")) {
            if (!part.isEmpty() && result.length() < 2) {
                result.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return result.toString();
    }
}
