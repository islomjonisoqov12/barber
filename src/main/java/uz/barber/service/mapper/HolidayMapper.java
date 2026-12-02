package uz.barber.service.mapper;

import org.mapstruct.Mapper;
import uz.barber.domain.Holiday;
import uz.barber.service.dto.HolidayDto;

@Mapper(componentModel = "spring")
public interface HolidayMapper extends EntityMapper<HolidayDto, Holiday> {
}
