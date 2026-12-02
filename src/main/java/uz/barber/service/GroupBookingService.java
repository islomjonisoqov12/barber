package uz.barber.service;

import uz.barber.domain.User;
import uz.barber.domain.enumeration.PaymentProvider;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.GroupBookingDto;
import uz.barber.service.dto.GroupBookingSaveDto;

/**
 * Wedding package: one organizer holds several back-to-back seats at one barber, friends take and pay their own.
 */
public interface GroupBookingService {

    /**
     * Holds seatsCount back-to-back seats for 30 minutes, all in the organizer's name until friends take them.
     */
    GroupBookingDto create(User user, GroupBookingSaveDto dto);

    /**
     * For the organizer, a seat holder or the barber.
     */
    GroupBookingDto get(User user, Long id);

    GroupBookingDto getByInvite(User user, String inviteCode);

    /**
     * A friend takes a free seat; the result carries the payment link unless the organizer already paid it.
     */
    BookingDto takeSeat(User user, String inviteCode, Long seatId);

    /**
     * "I pay for everyone": the organizer pays the deposit of every unpaid seat.
     */
    GroupBookingDto payAll(User user, Long id, PaymentProvider provider);
}
