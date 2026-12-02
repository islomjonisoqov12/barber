package uz.barber.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import uz.barber.domain.RebookSuggestion;
import uz.barber.service.dto.RebookSuggestionDto;

@Mapper(componentModel = "spring")
public interface RebookSuggestionMapper {

    @Mapping(target = "clientName", source = "client.firstName")
    @Mapping(target = "barberName", source = "barber.displayName")
    @Mapping(target = "serviceName", source = "service.name")
    RebookSuggestionDto toDto(RebookSuggestion suggestion);
}
