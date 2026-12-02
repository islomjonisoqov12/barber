package uz.barber.service.projections;

/**
 * A client with smart reminders on and the barber they visited most.
 */
public interface HolidayTarget {

    Long getTelegramId();

    Long getBarberId();

    String getBarberName();
}
