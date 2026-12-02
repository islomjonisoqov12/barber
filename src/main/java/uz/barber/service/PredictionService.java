package uz.barber.service;

import uz.barber.domain.User;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.RebookSuggestionDto;

/**
 * Smart rebooking: offers a client their usual barber at their usual time shortly before the next visit is due.
 */
public interface PredictionService {

    /** Callback data of the bot buttons: "rebook:yes:{suggestionId}" or "rebook:no:{suggestionId}". */
    String REBOOK_CALLBACK_PREFIX = "rebook:";

    /**
     * Sends one suggestion per visit cycle to every client whose next visit is 3 days away (daily job).
     */
    void suggestDue();

    /**
     * Admin demo: computes and sends a suggestion for one client right now, ignoring the date and the cycle.
     */
    RebookSuggestionDto runNow(User admin, Long clientId);

    /**
     * "Yes" button: books the suggested time, unpaid; the result carries the payment link.
     */
    BookingDto accept(Long telegramId, Long suggestionId);

    /**
     * "Not needed" button: no more suggestions until the next visit.
     */
    void decline(Long telegramId, Long suggestionId);
}
