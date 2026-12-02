package uz.barber.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import uz.barber.domain.User;
import uz.barber.service.dto.TelegramUser;
import uz.barber.service.dto.UserDto;
import uz.barber.service.dto.UserShortDto;

@Mapper(componentModel = "spring")
public interface UserMapper extends EntityMapper<UserDto, User> {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "telegramId", source = "id")
    void updateFromTelegram(@MappingTarget User user, TelegramUser telegramUser);

    UserShortDto toShortDto(User user);
}
