package uz.barber.service;

import uz.barber.domain.User;
import uz.barber.domain.enumeration.Gender;
import uz.barber.domain.enumeration.Role;
import uz.barber.service.dto.TelegramUser;
import uz.barber.service.dto.UserDto;

public interface UserService {

    User getOrCreate(TelegramUser telegramUser);

    UserDto getMe(User user);

    boolean verifyPhone(Long telegramId, String phone);

    UserDto chooseRole(User user, Role role);

    UserDto updateGender(User user, Gender gender);

    UserDto setSmartReminders(User user, boolean enabled);
}
