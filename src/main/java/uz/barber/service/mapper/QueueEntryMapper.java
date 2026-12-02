package uz.barber.service.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.QueueEntry;
import uz.barber.service.dto.QueueDto;
import uz.barber.service.dto.QueueEntryDto;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface QueueEntryMapper extends EntityMapper<QueueEntryDto, QueueEntry> {

    @Override
    @Mapping(target = "bookingId", source = "booking.id")
    QueueEntryDto toDto(QueueEntry entry);

    @Override
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "booking", ignore = true)
    QueueEntry toEntity(QueueEntryDto dto);

    @Override
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "booking", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(@MappingTarget QueueEntry entry, QueueEntryDto dto);

    @Mapping(target = "barberId", source = "id")
    @Mapping(target = "barberName", source = "displayName")
    QueueDto toQueueDto(BarberProfile barber);
}
