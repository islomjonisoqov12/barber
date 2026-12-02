package uz.barber.service;

import java.util.List;
import uz.barber.domain.User;
import uz.barber.service.dto.FollowDto;

public interface FollowService {

    void follow(User user, Long barberId);

    void unfollow(User user, Long barberId);

    /**
     * Followed barbers with their status now; lat/lng (optional) give the distance.
     */
    List<FollowDto> getMine(User user, Double lat, Double lng);

    /**
     * Turns the bot messages (announcements) of one followed barber on or off.
     */
    void setNotify(User user, Long barberId, boolean notify);
}
