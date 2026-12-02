package uz.barber.bot;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Formatting shared by bot messages.
 */
public final class BotText {

    private static final DateTimeFormatter DAY_TIME =
            DateTimeFormatter.ofPattern("dd.MM HH:mm").withZone(ZoneId.systemDefault());

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd.MM");
    private static final List<String> WEEKDAYS =
            List.of("dushanba", "seshanba", "chorshanba", "payshanba", "juma", "shanba", "yakshanba");

    private BotText() {
    }

    /** 50000 → "50 000 so'm" */
    public static String money(long sum) {
        return String.format("%,d", sum).replace(',', ' ') + " so'm";
    }

    /** "05.12 15:30" in Tashkent time */
    public static String dayTime(Instant instant) {
        return DAY_TIME.format(instant);
    }

    /** "shanba 05.12 11:00" in Tashkent time */
    public static String weekdayTime(Instant instant) {
        int day = instant.atZone(ZoneId.systemDefault()).getDayOfWeek().getValue();
        return WEEKDAYS.get(day - 1) + " " + dayTime(instant);
    }

    /** "05.12" */
    public static String date(LocalDate date) {
        return DAY.format(date);
    }

    /** "05.12 14:00 – 05.12 18:00" */
    public static String period(Instant from, Instant to) {
        return dayTime(from) + " – " + dayTime(to);
    }
}
