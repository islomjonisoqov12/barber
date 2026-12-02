package uz.barber.service.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import uz.barber.domain.Review;
import uz.barber.domain.enumeration.Role;
import uz.barber.service.dto.ReviewDto;
import uz.barber.service.dto.ReviewSaveDto;

@Mapper(componentModel = "spring", uses = UserMapper.class, imports = Role.class)
public interface ReviewMapper extends EntityMapper<ReviewDto, Review> {

    @Override
    @Mapping(target = "replyId", source = "reply.id")
    @Mapping(target = "byBarber", expression = "java(review.getAuthor().getRole() == Role.BARBER)")
    @Mapping(target = "replyCount", ignore = true)
    ReviewDto toDto(Review review);

    @Override
    @Mapping(target = "author", ignore = true)
    Review toEntity(ReviewDto dto);

    @Override
    @Mapping(target = "author", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(@MappingTarget Review review, ReviewDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(@MappingTarget Review review, ReviewSaveDto dto);
}
