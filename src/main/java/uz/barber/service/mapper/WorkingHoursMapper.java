package uz.barber.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import uz.barber.domain.WorkingHours;
import uz.barber.service.dto.WorkingHoursDto;

@Mapper(componentModel = "spring")
public interface WorkingHoursMapper extends EntityMapper<WorkingHoursDto, WorkingHours> {

    /**
     * Full overwrite of one day: unlike partialUpdate, a null break clears the saved break.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "barber", ignore = true)
    void overwrite(@MappingTarget WorkingHours hours, WorkingHoursDto dto);
}
