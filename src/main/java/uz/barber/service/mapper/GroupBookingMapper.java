package uz.barber.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import uz.barber.domain.GroupBooking;
import uz.barber.service.dto.GroupBookingDto;
import uz.barber.service.dto.GroupBookingSaveDto;

@Mapper(componentModel = "spring", uses = {BarberProfileMapper.class, UserMapper.class})
public interface GroupBookingMapper {

    @Mapping(target = "barber", source = "barber")
    @Mapping(target = "organizer", source = "organizer")
    @Mapping(target = "serviceName", source = "service.name")
    @Mapping(target = "inviteLink", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "unpaidDeposit", ignore = true)
    @Mapping(target = "own", ignore = true)
    @Mapping(target = "seats", ignore = true)
    GroupBookingDto toDto(GroupBooking groupBooking);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizer", ignore = true)
    @Mapping(target = "barber", ignore = true)
    @Mapping(target = "service", ignore = true)
    @Mapping(target = "inviteCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    GroupBooking toEntity(GroupBookingSaveDto dto);
}
