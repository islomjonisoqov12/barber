package uz.barber.service.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import uz.barber.domain.Booking;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.BookingSaveDto;

@Mapper(componentModel = "spring", uses = {BarberProfileMapper.class, UserMapper.class})
public interface BookingMapper extends EntityMapper<BookingDto, Booking> {

    @Override
    @Mapping(target = "serviceId", source = "service.id")
    @Mapping(target = "serviceName", source = "service.name")
    @Mapping(target = "barberLat", source = "barber.lat")
    @Mapping(target = "barberLng", source = "barber.lng")
    BookingDto toDto(Booking booking);

    @Override
    @Mapping(target = "barber", ignore = true)
    @Mapping(target = "client", ignore = true)
    Booking toEntity(BookingDto dto);

    @Override
    @Mapping(target = "barber", ignore = true)
    @Mapping(target = "client", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(@MappingTarget Booking booking, BookingDto dto);

    @Mapping(target = "barber", ignore = true)
    @Mapping(target = "service", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(@MappingTarget Booking booking, BookingSaveDto dto);
}
