package uz.barber.service.dto;

import java.time.LocalDate;

/**
 * Visit habits of a client as get_client_habits() in functions.sql computes them (Tashkent time).
 *
 * @param intervalDays    median number of days between visits; null after a single visit
 * @param favoriteWeekday ISO day of week, 1 = Monday
 * @param favoriteMinute  median start time as minutes after midnight
 */
public record ClientHabits(
        Long clientId,
        int doneCount,
        LocalDate lastDone,
        Integer intervalDays,
        Long favoriteBarberId,
        Long favoriteServiceId,
        int favoriteWeekday,
        int favoriteMinute) {
}
