package uz.barber.service.mapper;

import org.mapstruct.Mapper;
import uz.barber.domain.PortfolioPhoto;
import uz.barber.service.dto.PortfolioPhotoDto;

@Mapper(componentModel = "spring")
public interface PortfolioPhotoMapper extends EntityMapper<PortfolioPhotoDto, PortfolioPhoto> {
}
