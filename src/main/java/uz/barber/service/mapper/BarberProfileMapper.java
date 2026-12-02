package uz.barber.service.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import uz.barber.domain.BarberProfile;
import uz.barber.service.dto.BarberProfileDto;
import uz.barber.service.dto.BarberProfileSaveDto;
import uz.barber.service.dto.BarberShortDto;

@Mapper(componentModel = "spring")
public interface BarberProfileMapper extends EntityMapper<BarberProfileDto, BarberProfile> {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(@MappingTarget BarberProfile profile, BarberProfileSaveDto dto);

    // BarberShortDto uses @SuperBuilder, which MapStruct cannot drive; setters are used instead
    @BeanMapping(builder = @Builder(disableBuilder = true))
    BarberShortDto toShortDto(BarberProfile profile);
}
