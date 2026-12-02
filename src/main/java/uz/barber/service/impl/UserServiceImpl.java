package uz.barber.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.Gender;
import uz.barber.domain.enumeration.Role;
import uz.barber.repository.BarberProfileRepository;
import uz.barber.repository.UserRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.UserService;
import uz.barber.service.dto.TelegramUser;
import uz.barber.service.dto.UserDto;
import uz.barber.service.mapper.UserMapper;
import uz.barber.web.error.BadRequestException;
import uz.barber.web.error.ConflictException;
import uz.barber.web.error.ForbiddenException;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BarberProfileRepository barberProfileRepository;
    private final UserMapper userMapper;

    @Override
    public User getOrCreate(TelegramUser telegramUser) {
        User user = userRepository.findByTelegramId(telegramUser.id())
                .orElseGet(() -> User.builder().build());
        userMapper.updateFromTelegram(user, telegramUser);
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getMe(User user) {
        return toDto(user);
    }

    @Override
    public boolean verifyPhone(Long telegramId, String phone) {
        return userRepository.findByTelegramId(telegramId)
                .map(user -> {
                    user.setPhone(withPlus(phone));
                    user.setPhoneVerified(true);
                    return true;
                })
                .orElse(false);
    }

    @Override
    public UserDto chooseRole(User user, Role role) {
        if (role == Role.ADMIN) {
            throw new BadRequestException("Bu rolni tanlab bo'lmaydi");
        }
        if (!user.getPhoneVerified()) {
            throw new ForbiddenException("Avval telefon raqamni tasdiqlang");
        }
        if (user.getRole() != null) {
            throw new ConflictException("Rol allaqachon tanlangan");
        }
        user.setRole(role);
        return toDto(userRepository.save(user));
    }

    @Override
    public UserDto updateGender(User user, Gender gender) {
        RoleGuard.requireClient(user);
        user.setGender(gender);
        return toDto(userRepository.save(user));
    }

    @Override
    public UserDto setSmartReminders(User user, boolean enabled) {
        RoleGuard.requireClient(user);
        user.setSmartReminders(enabled);
        return toDto(userRepository.save(user));
    }

    private UserDto toDto(User user) {
        UserDto dto = userMapper.toDto(user);
        dto.setHasBarberProfile(user.getRole() == Role.BARBER && barberProfileRepository.existsByUserId(user.getId()));
        return dto;
    }

    // Telegram sends the number with or without a leading "+"
    private static String withPlus(String phone) {
        return phone.startsWith("+") ? phone : "+" + phone;
    }
}
