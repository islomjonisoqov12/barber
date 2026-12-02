package uz.barber.service;

import uz.barber.domain.Booking;
import uz.barber.domain.User;
import uz.barber.service.dto.QueueDto;

public interface QueueService {

    QueueDto get(User user, Long barberId);

    QueueDto join(User user, Long barberId);

    QueueDto getMine(User user);

    QueueDto addWalkIn(User user);

    /**
     * Finishes the client in service and calls the next one.
     */
    QueueDto next(User user);

    QueueDto setWorking(User user, boolean working);

    void addCheckedIn(Booking booking);
}
