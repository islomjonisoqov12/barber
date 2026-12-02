package uz.barber.service.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import uz.barber.domain.BarberService;
import uz.barber.service.dto.BarberServiceDto;
import uz.barber.service.dto.BarberServiceSaveDto;

@Mapper(componentModel = "spring")
public interface BarberServiceMapper extends EntityMapper<BarberServiceDto, BarberService> {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(@MappingTarget BarberService service, BarberServiceSaveDto dto);
}
