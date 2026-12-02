package uz.barber.service.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import uz.barber.domain.Announcement;
import uz.barber.service.dto.AnnouncementDto;
import uz.barber.service.dto.AnnouncementSaveDto;

@Mapper(componentModel = "spring", uses = BarberProfileMapper.class)
public interface AnnouncementMapper extends EntityMapper<AnnouncementDto, Announcement> {

    @Override
    @Mapping(target = "barber", ignore = true)
    Announcement toEntity(AnnouncementDto dto);

    @Override
    @Mapping(target = "barber", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(@MappingTarget Announcement announcement, AnnouncementDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(@MappingTarget Announcement announcement, AnnouncementSaveDto dto);
}
