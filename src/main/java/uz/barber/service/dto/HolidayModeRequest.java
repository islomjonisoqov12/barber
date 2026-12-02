package uz.barber.service.dto;

import jakarta.validation.constraints.FutureOrPresent;
import java.time.LocalDate;

/**
 * @param until last day of holiday mode; null turns it off
 */
public record HolidayModeRequest(@FutureOrPresent(message = "O'tgan sanani tanlab bo'lmaydi") LocalDate until) {
}
